package com.elder.health.service;

import com.elder.health.dto.common.PageResult;
import com.elder.health.dto.volunteer.VolunteerListQuery;
import com.elder.health.dto.volunteer.VolunteerListItemDTO;
import com.elder.health.dto.volunteer.VolunteerProfileDTO;
import com.elder.health.entity.SysLog;
import com.elder.health.entity.SysUser;
import com.elder.health.entity.VolunteerProfile;
import com.elder.health.entity.VolunteerServiceLog;
import com.elder.health.entity.VolunteerTask;
import com.elder.health.entity.VolunteerTaskGrabLog;
import com.elder.health.mapper.SysUserMapper;
import com.elder.health.mapper.SysLogMapper;
import com.elder.health.mapper.VolunteerProfileMapper;
import com.elder.health.mapper.VolunteerServiceLogMapper;
import com.elder.health.mapper.VolunteerTaskMapper;
import com.elder.health.mapper.VolunteerTaskGrabLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VolunteerAdminService {

    private final SysUserMapper userMapper;
    private final VolunteerProfileMapper volunteerProfileMapper;
    private final VolunteerServiceLogMapper serviceLogMapper;
    private final VolunteerTaskMapper taskMapper;
    private final VolunteerTaskGrabLogMapper volunteerTaskGrabLogMapper;
    private final SysLogMapper sysLogMapper;

    public PageResult<VolunteerListItemDTO> listVolunteers(VolunteerListQuery query) {
        Page<SysUser> page = new Page<>(query.getPageNo(), query.getPageSize());
        
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "volunteer");
        
        // 关键字搜索（姓名/电话）
        if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
            wrapper.and(w -> w.like(SysUser::getName, query.getKeyword())
                    .or().like(SysUser::getPhone, query.getKeyword()));
        }
        
        // 状态过滤
        if (query.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, Integer.parseInt(query.getStatus()));
        }
        
        // 审核状态过滤（使用verified字段）
        if (query.getReviewStatus() != null) {
            wrapper.eq(SysUser::getVerified, Integer.parseInt(query.getReviewStatus()));
        }
        
        IPage<SysUser> result = userMapper.selectPage(page, wrapper);
        
        PageResult<VolunteerListItemDTO> pageResult = new PageResult<>();
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNo(query.getPageNo());
        pageResult.setPageSize(query.getPageSize());
        pageResult.setPages(result.getPages());
        
        pageResult.setRecords(result.getRecords().stream().map(user -> {
            VolunteerListItemDTO item = new VolunteerListItemDTO();
            item.setId(user.getId());
            item.setName(user.getName());
            item.setPhone(user.getPhone());
            item.setAvatar(user.getAvatar());
            item.setStatus(String.valueOf(user.getStatus()));
            item.setReviewStatus(String.valueOf(user.getVerified()));
            
            // 查询服务时长和任务数
            Long serviceHours = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                    .eq(VolunteerServiceLog::getVolunteerId, user.getId()))
                    .stream()
                    .mapToLong(log -> log.getDurationMinutes() / 60)
                    .sum();
            item.setTotalServiceHours(serviceHours);
            
            Long completedTasks = taskMapper.selectCount(new LambdaQueryWrapper<VolunteerTask>()
                    .eq(VolunteerTask::getAssignedVolunteerId, user.getId())
                    .eq(VolunteerTask::getStatus, "COMPLETED"));
            item.setCompletedTasks(completedTasks != null ? completedTasks.intValue() : 0);

            VolunteerProfile volunteerProfile = volunteerProfileMapper.selectOne(new LambdaQueryWrapper<VolunteerProfile>()
                    .eq(VolunteerProfile::getUserId, user.getId())
                    .last("LIMIT 1"));
            if (volunteerProfile != null) {
                item.setAvgRating(volunteerProfile.getRating() == null ? null : volunteerProfile.getRating().doubleValue());
                item.setStatus(volunteerProfile.getStatus());
            }
            
            return item;
        }).toList());
        
        return pageResult;
    }

    public VolunteerProfileDTO getVolunteerProfile(Long volunteerId) {
        SysUser user = userMapper.selectById(volunteerId);
        if (user == null || !"volunteer".equals(user.getRole())) {
            return null;
        }
        
        VolunteerProfileDTO profile = new VolunteerProfileDTO();
        profile.setId(user.getId());
        profile.setName(user.getName());
        profile.setPhone(user.getPhone());
        profile.setAvatar(user.getAvatar());
        profile.setStatus(String.valueOf(user.getStatus()));
        profile.setReviewStatus(String.valueOf(user.getVerified()));
        profile.setIdCard(user.getIdCard());
        profile.setJoinedAt(user.getCreatedAt());
        
        // 查询服务时长和任务数
        Long serviceHours = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                .eq(VolunteerServiceLog::getVolunteerId, volunteerId))
                .stream()
                .mapToLong(log -> log.getDurationMinutes() / 60)
                .sum();
        profile.setTotalServiceHours(serviceHours);
        
        Long completedTasks = taskMapper.selectCount(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getAssignedVolunteerId, volunteerId)
                .eq(VolunteerTask::getStatus, "COMPLETED"));
        profile.setCompletedTasks(completedTasks != null ? completedTasks.intValue() : 0);

        VolunteerProfile volunteerProfile = volunteerProfileMapper.selectOne(new LambdaQueryWrapper<VolunteerProfile>()
                .eq(VolunteerProfile::getUserId, volunteerId)
                .last("LIMIT 1"));
        if (volunteerProfile != null) {
            profile.setAvgRating(volunteerProfile.getRating() == null ? null : volunteerProfile.getRating().doubleValue());
            profile.setStatus(volunteerProfile.getStatus());
        }
        
        return profile;
    }

    public void updateVolunteerStatus(Long volunteerId, String status, String reason, Long operatorId) {
        SysUser user = userMapper.selectById(volunteerId);
        if (user == null || !"volunteer".equals(user.getRole())) {
            throw new IllegalArgumentException("志愿者不存在");
        }
        
        user.setStatus(Integer.parseInt(status));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        
        SysLog log = new SysLog();
        log.setUserId(operatorId);
        log.setUserName(userMapper.selectById(operatorId) == null ? null : userMapper.selectById(operatorId).getName());
        log.setAction("updateVolunteerStatus:" + volunteerId + ":" + status + (reason == null ? "" : ":" + reason));
        log.setLogType("系统");
        sysLogMapper.insert(log);

        VolunteerProfile volunteerProfile = volunteerProfileMapper.selectOne(new LambdaQueryWrapper<VolunteerProfile>()
                .eq(VolunteerProfile::getUserId, volunteerId)
                .last("LIMIT 1"));
        if (volunteerProfile != null) {
            volunteerProfile.setStatus("1".equals(status) ? "在岗" : "离线");
            volunteerProfileMapper.updateById(volunteerProfile);
        }
    }

    public VolunteerProfile updateVolunteerProfile(Long volunteerId, VolunteerProfile body) {
        SysUser user = userMapper.selectById(volunteerId);
        if (user == null || !"volunteer".equals(user.getRole())) {
            throw new IllegalArgumentException("志愿者不存在");
        }

        VolunteerProfile profile = volunteerProfileMapper.selectOne(new LambdaQueryWrapper<VolunteerProfile>()
                .eq(VolunteerProfile::getUserId, volunteerId)
                .last("LIMIT 1"));
        if (profile == null) {
            profile = new VolunteerProfile();
            profile.setUserId(volunteerId);
        }

        if (body.getTotalHours() != null) profile.setTotalHours(body.getTotalHours());
        if (body.getTotalTasks() != null) profile.setTotalTasks(body.getTotalTasks());
        if (body.getRating() != null) profile.setRating(body.getRating());
        if (body.getPoints() != null) profile.setPoints(body.getPoints());
        if (body.getStatus() != null) profile.setStatus(body.getStatus());

        if (profile.getId() == null) {
            volunteerProfileMapper.insert(profile);
        } else {
            volunteerProfileMapper.updateById(profile);
        }
        return profile;
    }

    public List<VolunteerTaskGrabLog> listGrabLogs(Long volunteerId, Long taskId) {
        return volunteerTaskGrabLogMapper.selectList(new LambdaQueryWrapper<VolunteerTaskGrabLog>()
                .eq(volunteerId != null, VolunteerTaskGrabLog::getVolunteerId, volunteerId)
                .eq(taskId != null, VolunteerTaskGrabLog::getTaskId, taskId)
                .orderByDesc(VolunteerTaskGrabLog::getGrabTime)
                .last("LIMIT 200"));
    }

    public List<Map<String, Object>> grabFailReasonStats(Long volunteerId, Long taskId) {
        Map<String, Long> counter = new LinkedHashMap<>();
        List<VolunteerTaskGrabLog> logs = volunteerTaskGrabLogMapper.selectList(new LambdaQueryWrapper<VolunteerTaskGrabLog>()
                .eq(volunteerId != null, VolunteerTaskGrabLog::getVolunteerId, volunteerId)
                .eq(taskId != null, VolunteerTaskGrabLog::getTaskId, taskId)
                .eq(VolunteerTaskGrabLog::getStatus, "failed")
                .orderByDesc(VolunteerTaskGrabLog::getGrabTime)
                .last("LIMIT 500"));
        for (VolunteerTaskGrabLog log : logs) {
            String reason = log.getReason() == null || log.getReason().isBlank() ? "未提供原因" : log.getReason();
            counter.put(reason, counter.getOrDefault(reason, 0L) + 1);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Long> entry : counter.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("reason", entry.getKey());
            item.put("count", entry.getValue());
            result.add(item);
        }
        return result;
    }
}