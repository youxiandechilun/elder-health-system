package com.elder.health.service;

import com.elder.health.dto.LoginDTO;
import com.elder.health.dto.RegisterDTO;
import com.elder.health.dto.common.PageResult;
import com.elder.health.entity.UserAvatarHistory;
import com.elder.health.entity.UserLoginAudit;
import com.elder.health.entity.UserPasswordChangeLog;
import com.elder.health.entity.UserProfileChangeLog;
import com.elder.health.entity.UserVerifyRequest;
import com.elder.health.entity.SysUser;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.elder.health.mapper.SysUserMapper;
import com.elder.health.mapper.UserAvatarHistoryMapper;
import com.elder.health.mapper.UserLoginAuditMapper;
import com.elder.health.mapper.UserPasswordChangeLogMapper;
import com.elder.health.mapper.UserProfileChangeLogMapper;
import com.elder.health.mapper.UserVerifyRequestMapper;
import com.elder.health.security.JwtUtil;
import com.elder.health.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserLoginAuditMapper userLoginAuditMapper;
    private final UserProfileChangeLogMapper userProfileChangeLogMapper;
    private final UserPasswordChangeLogMapper userPasswordChangeLogMapper;
    private final UserAvatarHistoryMapper userAvatarHistoryMapper;
    private final UserVerifyRequestMapper userVerifyRequestMapper;
    private static final AtomicLong SEQ = new AtomicLong(100);

    public R<?> login(LoginDTO dto) {
        SysUser user;
        try {
            user = userMapper.findByUsername(dto.getUsername());
        } catch (Exception ex) {
            user = loadUserByUsernameJdbc(dto.getUsername());
        }
        boolean passwordOk = user != null && passwordEncoder.matches(dto.getPassword(), user.getPassword());
        if (user == null || !passwordOk) {
            recordLoginAudit(user, dto.getUsername(), false, "账号或密码错误");
            return R.fail(401, "账号或密码错误");
        }
        if (user.getStatus() != 1) {
            recordLoginAudit(user, dto.getUsername(), false, "账号已被冻结");
            return R.fail(403, "账号已被冻结");
        }
        if (dto.getRole() != null && !user.getRole().equals(dto.getRole())) {
            recordLoginAudit(user, dto.getUsername(), false, "角色不匹配");
            return R.fail(403, "角色不匹配，请选择正确的登录端口");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitize(user));
        recordLoginAudit(user, dto.getUsername(), true, null);
        return R.ok(result);
    }

    public R<?> register(RegisterDTO dto) {
        if (userMapper.findByUsername(dto.getPhone()) != null) {
            return R.fail("该手机号已注册");
        }
        SysUser user = new SysUser();
        user.setUid(generateStableUid(dto.getRole()));
        user.setUsername(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole());
        user.setStatus(1);
        user.setVerified(0);
        
        if ("elder".equals(dto.getRole())) {
            user.setGender(dto.getGender());
            if (dto.getDob() != null) {
                user.setDob(java.time.LocalDate.parse(dto.getDob()));
            }
            user.setCommunityId(dto.getCommunityId());
            user.setCommunityName(dto.getCommunityName());
            user.setBuilding(dto.getBuilding());
            user.setUnit(dto.getUnit());
            user.setRoom(dto.getRoom());
            user.setEmergencyContact(dto.getEmergencyContact());
            user.setEmergencyPhone(dto.getEmergencyPhone());
        }
        
        userMapper.insert(user);
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitize(user));
        return R.ok(result);
    }

    public R<?> getProfile(Long userId) {
        SysUser user = userMapper.selectById(userId);
        return user == null ? R.fail("用户不存在") : R.ok(sanitize(user));
    }

    public R<?> updateProfile(Long userId, SysUser updates) {
        if (userId == null) return R.fail(401, "未登录或登录已过期");
        SysUser user = userMapper.selectById(userId);
        if (user == null) return R.fail("用户不存在");
        Map<String, Object> before = sanitize(user);
        boolean passwordChanged = updates.getPassword() != null && !updates.getPassword().isBlank();
        if (updates.getName() != null) user.setName(updates.getName());
        if (updates.getGender() != null) user.setGender(updates.getGender());
        if (updates.getDob() != null) {
            if (updates.getDob().isAfter(LocalDate.now())) {
                return R.fail(400, "出生日期不能晚于今天");
            }
            user.setDob(updates.getDob());
        }
        if (updates.getHeight() != null) user.setHeight(updates.getHeight());
        if (updates.getWeight() != null) user.setWeight(updates.getWeight());
        if (updates.getAvatar() != null) user.setAvatar(updates.getAvatar());
        if (updates.getBackgroundColor() != null) user.setBackgroundColor(updates.getBackgroundColor());
        if (updates.getLifeStatus() != null) user.setLifeStatus(updates.getLifeStatus());
        if (updates.getStatusNote() != null) user.setStatusNote(updates.getStatusNote());
        if (updates.getPhone() != null && !updates.getPhone().isBlank() && !updates.getPhone().equals(user.getPhone())) {
            user.setPhone(updates.getPhone());
            user.setUsername(updates.getPhone());
        }
        if (updates.getPassword() != null && !updates.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(updates.getPassword()));
        }
        try {
            userMapper.updateById(user);
            recordProfileChange(userId, userId, passwordChanged ? "password" : "profile", before, sanitize(user), "用户更新资料");
            if (passwordChanged) {
                recordPasswordChange(userId, userId, "self", true, null);
            }
            return R.ok(sanitize(user));
        } catch (DuplicateKeyException e) {
            if (passwordChanged) {
                recordPasswordChange(userId, userId, "self", false, "手机号已被占用");
            }
            return R.fail(409, "手机号已被占用");
        }
    }

    public R<?> submitVerifyRequest(Long userId, Map<String, Object> body) {
        if (userId == null) return R.fail(401, "未登录或登录已过期");
        SysUser user = userMapper.selectById(userId);
        if (user == null) return R.fail("用户不存在");

        UserVerifyRequest existing = userVerifyRequestMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserVerifyRequest>()
                .eq(UserVerifyRequest::getUserId, userId)
                .eq(UserVerifyRequest::getStatus, "pending")
                .last("LIMIT 1"));
        if (existing != null) return R.fail(400, "已有待审核申请");

        UserVerifyRequest request = new UserVerifyRequest();
        request.setUserId(userId);
        request.setRealName(String.valueOf(body.getOrDefault("realName", user.getRealName())));
        request.setIdCard(String.valueOf(body.getOrDefault("idCard", user.getIdCard())));
        request.setStatus("pending");
        userVerifyRequestMapper.insert(request);
        return R.ok(request);
    }

    public R<?> myVerifyRequests(Long userId) {
        return R.ok(userVerifyRequestMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserVerifyRequest>()
                .eq(UserVerifyRequest::getUserId, userId)
                .orderByDesc(UserVerifyRequest::getSubmittedAt)));
    }

    public R<?> listVerifyRequests(String status) {
        return R.ok(userVerifyRequestMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserVerifyRequest>()
                .eq(status != null && !status.isBlank(), UserVerifyRequest::getStatus, status)
                .orderByDesc(UserVerifyRequest::getSubmittedAt)));
    }

    public R<?> reviewVerifyRequest(Long requestId, Long reviewerId, String status, String remark) {
        UserVerifyRequest request = userVerifyRequestMapper.selectById(requestId);
        if (request == null) return R.fail("认证申请不存在");
        request.setStatus(status);
        request.setReviewerId(reviewerId);
        request.setReviewerRemark(remark);
        request.setReviewedAt(LocalDateTime.now());
        userVerifyRequestMapper.updateById(request);

        if ("approved".equalsIgnoreCase(status)) {
            SysUser user = userMapper.selectById(request.getUserId());
            if (user != null) {
                user.setVerified(1);
                if (request.getRealName() != null) user.setRealName(request.getRealName());
                if (request.getIdCard() != null) user.setIdCard(request.getIdCard());
                userMapper.updateById(user);
            }
        }
        return R.ok(request);
    }

    public R<?> listLoginAudits(Long userId, Integer success, Integer pageNo, Integer pageSize, LocalDateTime startTime, LocalDateTime endTime) {
        Page<UserLoginAudit> page = new Page<>(pageNo == null ? 1 : pageNo, pageSize == null ? 20 : pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserLoginAudit>()
                .eq(userId != null, UserLoginAudit::getUserId, userId)
                .eq(success != null, UserLoginAudit::getSuccess, success)
                .ge(startTime != null, UserLoginAudit::getCreatedAt, startTime)
                .le(endTime != null, UserLoginAudit::getCreatedAt, endTime)
                .orderByDesc(UserLoginAudit::getCreatedAt);
        var result = userLoginAuditMapper.selectPage(page, wrapper);
        PageResult<UserLoginAudit> pageResult = new PageResult<>();
        pageResult.setRecords(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNo((int) result.getCurrent());
        pageResult.setPageSize((int) result.getSize());
        pageResult.setPages(result.getPages());
        return R.ok(pageResult);
    }

    public R<?> auditSummary(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        Long loginSuccess = userLoginAuditMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserLoginAudit>()
                .eq(userId != null, UserLoginAudit::getUserId, userId)
                .eq(UserLoginAudit::getSuccess, 1)
                .ge(startTime != null, UserLoginAudit::getCreatedAt, startTime)
                .le(endTime != null, UserLoginAudit::getCreatedAt, endTime));
        Long loginFail = userLoginAuditMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserLoginAudit>()
                .eq(userId != null, UserLoginAudit::getUserId, userId)
                .eq(UserLoginAudit::getSuccess, 0)
                .ge(startTime != null, UserLoginAudit::getCreatedAt, startTime)
                .le(endTime != null, UserLoginAudit::getCreatedAt, endTime));
        Long profileChanges = userProfileChangeLogMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserProfileChangeLog>()
                .eq(userId != null, UserProfileChangeLog::getUserId, userId)
                .ge(startTime != null, UserProfileChangeLog::getCreatedAt, startTime)
                .le(endTime != null, UserProfileChangeLog::getCreatedAt, endTime));
        Long passwordChanges = userPasswordChangeLogMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserPasswordChangeLog>()
                .eq(userId != null, UserPasswordChangeLog::getUserId, userId)
                .ge(startTime != null, UserPasswordChangeLog::getCreatedAt, startTime)
                .le(endTime != null, UserPasswordChangeLog::getCreatedAt, endTime));
        Long avatarChanges = userAvatarHistoryMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserAvatarHistory>()
                .eq(userId != null, UserAvatarHistory::getUserId, userId)
                .ge(startTime != null, UserAvatarHistory::getCreatedAt, startTime)
                .le(endTime != null, UserAvatarHistory::getCreatedAt, endTime));
        Map<String, Object> result = new HashMap<>();
        result.put("loginSuccess", loginSuccess == null ? 0 : loginSuccess);
        result.put("loginFail", loginFail == null ? 0 : loginFail);
        result.put("profileChanges", profileChanges == null ? 0 : profileChanges);
        result.put("passwordChanges", passwordChanges == null ? 0 : passwordChanges);
        result.put("avatarChanges", avatarChanges == null ? 0 : avatarChanges);
        return R.ok(result);
    }

    public R<?> listProfileChangeLogs(Long userId, String changeType, Integer pageNo, Integer pageSize, LocalDateTime startTime, LocalDateTime endTime) {
        Page<UserProfileChangeLog> page = new Page<>(pageNo == null ? 1 : pageNo, pageSize == null ? 20 : pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserProfileChangeLog>()
                .eq(userId != null, UserProfileChangeLog::getUserId, userId)
                .eq(changeType != null && !changeType.isBlank(), UserProfileChangeLog::getChangeType, changeType)
                .ge(startTime != null, UserProfileChangeLog::getCreatedAt, startTime)
                .le(endTime != null, UserProfileChangeLog::getCreatedAt, endTime)
                .orderByDesc(UserProfileChangeLog::getCreatedAt);
        var result = userProfileChangeLogMapper.selectPage(page, wrapper);
        PageResult<UserProfileChangeLog> pageResult = new PageResult<>();
        pageResult.setRecords(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNo((int) result.getCurrent());
        pageResult.setPageSize((int) result.getSize());
        pageResult.setPages(result.getPages());
        return R.ok(pageResult);
    }

    public R<?> listPasswordChangeLogs(Long userId, Integer success, Integer pageNo, Integer pageSize, LocalDateTime startTime, LocalDateTime endTime) {
        Page<UserPasswordChangeLog> page = new Page<>(pageNo == null ? 1 : pageNo, pageSize == null ? 20 : pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserPasswordChangeLog>()
                .eq(userId != null, UserPasswordChangeLog::getUserId, userId)
                .eq(success != null, UserPasswordChangeLog::getSuccess, success)
                .ge(startTime != null, UserPasswordChangeLog::getCreatedAt, startTime)
                .le(endTime != null, UserPasswordChangeLog::getCreatedAt, endTime)
                .orderByDesc(UserPasswordChangeLog::getCreatedAt);
        var result = userPasswordChangeLogMapper.selectPage(page, wrapper);
        PageResult<UserPasswordChangeLog> pageResult = new PageResult<>();
        pageResult.setRecords(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNo((int) result.getCurrent());
        pageResult.setPageSize((int) result.getSize());
        pageResult.setPages(result.getPages());
        return R.ok(pageResult);
    }

    public R<?> listAvatarHistory(Long userId, Integer pageNo, Integer pageSize, LocalDateTime startTime, LocalDateTime endTime) {
        Page<UserAvatarHistory> page = new Page<>(pageNo == null ? 1 : pageNo, pageSize == null ? 20 : pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserAvatarHistory>()
                .eq(userId != null, UserAvatarHistory::getUserId, userId)
                .ge(startTime != null, UserAvatarHistory::getCreatedAt, startTime)
                .le(endTime != null, UserAvatarHistory::getCreatedAt, endTime)
                .orderByDesc(UserAvatarHistory::getCreatedAt);
        var result = userAvatarHistoryMapper.selectPage(page, wrapper);
        PageResult<UserAvatarHistory> pageResult = new PageResult<>();
        pageResult.setRecords(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNo((int) result.getCurrent());
        pageResult.setPageSize((int) result.getSize());
        pageResult.setPages(result.getPages());
        return R.ok(pageResult);
    }

    public R<?> uploadAvatar(Long userId, MultipartFile file) {
        if (userId == null) return R.fail(401, "未登录或登录已过期");
        if (file == null || file.isEmpty()) return R.fail(400, "请先选择头像文件");
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return R.fail(400, "仅支持图片文件");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) return R.fail(404, "用户不存在");
        String ext = guessExt(file.getOriginalFilename(), contentType);
        String fileName = "avatar_" + userId + "_" + System.currentTimeMillis() + ext;
        Path dir = Path.of("uploads", "avatars", String.valueOf(userId));
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(fileName);
            file.transferTo(target.toFile());
            String oldAvatar = user.getAvatar();
            user.setAvatar("/api/uploads/avatars/" + userId + "/" + fileName);
            userMapper.updateById(user);
            UserAvatarHistory history = new UserAvatarHistory();
            history.setUserId(userId);
            history.setOldAvatar(oldAvatar);
            history.setNewAvatar(user.getAvatar());
            history.setOperatorId(userId);
            userAvatarHistoryMapper.insert(history);
            return R.ok(sanitize(user));
        } catch (IOException e) {
            return R.fail(500, "头像上传失败");
        }
    }

    private Map<String, Object> sanitize(SysUser u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("uid", u.getUid());
        m.put("name", u.getName());
        m.put("avatar", u.getAvatar());
        m.put("gender", u.getGender());
        m.put("dob", u.getDob());
        m.put("phone", u.getPhone());
        m.put("height", u.getHeight());
        m.put("weight", u.getWeight());
        m.put("backgroundColor", u.getBackgroundColor());
        m.put("lifeStatus", u.getLifeStatus());
        m.put("statusNote", u.getStatusNote());
        m.put("role", u.getRole());
        m.put("verified", u.getVerified());
        m.put("createdAt", u.getCreatedAt());
        m.put("updatedAt", u.getUpdatedAt());
        return m;
    }

    private void debugLog(String runId, String hypothesisId, String location, String message, Map<String, Object> data) {
        // no-op
    }

    private String mapToJson(Map<String, Object> data) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> e : data.entrySet()) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append("\"").append(jsonEscape(e.getKey())).append("\":").append(valueToJson(e.getValue()));
        }
        sb.append("}");
        return sb.toString();
    }

    private String valueToJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        return "\"" + jsonEscape(String.valueOf(value)) + "\"";
    }

    private String jsonEscape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private Map<String, Object> debugData(Object... kvs) {
        Map<String, Object> m = new HashMap<>();
        if (kvs == null) {
            return m;
        }
        for (int i = 0; i + 1 < kvs.length; i += 2) {
            m.put(String.valueOf(kvs[i]), kvs[i + 1]);
        }
        return m;
    }

    private SysUser loadUserByUsernameJdbc(String username) {
        String sql = "SELECT id, uid, username, password, name, avatar, gender, dob, phone, height, weight, background_color, role, verified, status, created_at, updated_at " +
                "FROM sys_user WHERE username = ? LIMIT 1";
        List<SysUser> rows = jdbcTemplate.query(sql, (rs, rowNum) -> {
            SysUser u = new SysUser();
            u.setId(rs.getLong("id"));
            u.setUid(rs.getString("uid"));
            u.setUsername(rs.getString("username"));
            u.setPassword(rs.getString("password"));
            u.setName(rs.getString("name"));
            u.setAvatar(rs.getString("avatar"));
            u.setGender(rs.getString("gender"));
            java.sql.Date dob = rs.getDate("dob");
            if (dob != null) {
                u.setDob(dob.toLocalDate());
            }
            u.setPhone(rs.getString("phone"));
            u.setHeight(rs.getBigDecimal("height"));
            u.setWeight(rs.getBigDecimal("weight"));
            u.setBackgroundColor(rs.getString("background_color"));
            u.setRole(rs.getString("role"));
            int verified = rs.getInt("verified");
            u.setVerified(rs.wasNull() ? null : verified);
            int status = rs.getInt("status");
            u.setStatus(rs.wasNull() ? null : status);
            java.sql.Timestamp created = rs.getTimestamp("created_at");
            if (created != null) {
                u.setCreatedAt(created.toLocalDateTime());
            }
            java.sql.Timestamp updated = rs.getTimestamp("updated_at");
            if (updated != null) {
                u.setUpdatedAt(updated.toLocalDateTime());
            }
            return u;
        }, username);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private boolean isPasswordValid(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null || storedPassword.isBlank()) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, storedPassword);
    }

    private void recordLoginAudit(SysUser user, String username, boolean success, String failReason) {
        UserLoginAudit audit = new UserLoginAudit();
        audit.setUserId(user == null ? null : user.getId());
        audit.setUsername(username);
        audit.setSuccess(success ? 1 : 0);
        audit.setFailReason(failReason);
        audit.setRole(user == null ? null : user.getRole());
        userLoginAuditMapper.insert(audit);
    }

    private void recordProfileChange(Long userId, Long operatorId, String changeType, Map<String, Object> before, Map<String, Object> after, String remark) {
        UserProfileChangeLog log = new UserProfileChangeLog();
        log.setUserId(userId);
        log.setOperatorId(operatorId);
        log.setChangeType(changeType);
        log.setBeforeJson(String.valueOf(before));
        log.setAfterJson(String.valueOf(after));
        log.setRemark(remark);
        userProfileChangeLogMapper.insert(log);
    }

    private void recordPasswordChange(Long userId, Long operatorId, String channel, boolean success, String failReason) {
        UserPasswordChangeLog log = new UserPasswordChangeLog();
        log.setUserId(userId);
        log.setOperatorId(operatorId);
        log.setChannel(channel);
        log.setSuccess(success ? 1 : 0);
        log.setFailReason(failReason);
        userPasswordChangeLogMapper.insert(log);
    }

    private String generateStableUid(String role) {
        String prefix = switch (role) {
            case "elder" -> "E";
            case "family" -> "F";
            case "community" -> "C";
            case "volunteer" -> "V";
            case "admin" -> "A";
            default -> "U";
        };
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        for (int i = 0; i < 30; i++) {
            String candidate = prefix + dateStr + String.format("%04d", ThreadLocalRandom.current().nextInt(1000, 10000));
            if (userMapper.findByUid(candidate) == null) {
                return candidate;
            }
        }
        return prefix + dateStr + String.format("%03d", SEQ.incrementAndGet());
    }

    private String guessExt(String originalName, String contentType) {
        if (originalName != null && originalName.contains(".")) {
            String ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
            if (ext.length() <= 8) return ext;
        }
        if ("image/png".equalsIgnoreCase(contentType)) return ".png";
        if ("image/webp".equalsIgnoreCase(contentType)) return ".webp";
        if ("image/gif".equalsIgnoreCase(contentType)) return ".gif";
        return ".jpg";
    }
}
