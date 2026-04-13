package com.elder.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elder.health.entity.SysUser;
import com.elder.health.mapper.SysUserMapper;
import com.elder.health.service.AuthService;
import com.elder.health.service.ForumService;
import com.elder.health.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final SysUserMapper userMapper;
    private final AuthService authService;
    private final ForumService forumService;

    @GetMapping("/users")
    public R<?> listUsers(@RequestParam(required = false) String role,
                          @RequestParam(required = false) String keyword) {
        var wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(role != null, SysUser::getRole, role)
                .and(keyword != null, w -> w.like(SysUser::getName, keyword).or().like(SysUser::getPhone, keyword))
                .orderByDesc(SysUser::getCreatedAt);
        return R.ok(userMapper.selectList(wrapper));
    }

    @PutMapping("/users/{id}/freeze")
    public R<?> freezeUser(@PathVariable Long id) {
        SysUser u = userMapper.selectById(id);
        if (u == null) return R.fail("用户不存在");
        u.setStatus(u.getStatus() == 1 ? 0 : 1);
        userMapper.updateById(u);
        return R.ok(u.getStatus() == 1 ? "已解冻" : "已冻结");
    }

    @PutMapping("/users/{id}/verify")
    public R<?> verifyUser(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        SysUser u = userMapper.selectById(id);
        if (u == null) return R.fail("用户不存在");
        u.setVerified(body.getOrDefault("verified", 1));
        userMapper.updateById(u);
        return R.ok();
    }

    @PutMapping("/forum/posts/{id}/moderate")
    public R<?> moderatePost(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        return forumService.moderatePost(id, body.getOrDefault("status", 1));
    }

    @GetMapping("/forum/reports")
    public R<?> listForumReports() {
        return forumService.listReports();
    }

    @PutMapping("/forum/reports/{id}")
    public R<?> reviewForumReport(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long reviewerId = body.get("reviewerId") == null ? null : Long.valueOf(String.valueOf(body.get("reviewerId")));
        String status = String.valueOf(body.getOrDefault("status", "processed"));
        String remark = String.valueOf(body.getOrDefault("reviewerRemark", ""));
        return forumService.reviewReport(id, reviewerId, status, remark);
    }

    @GetMapping("/verify-requests")
    public R<?> listVerifyRequests(@RequestParam(required = false) String status) {
        return authService.listVerifyRequests(status);
    }

    @PutMapping("/verify-requests/{id}")
    public R<?> reviewVerifyRequest(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long reviewerId = body.get("reviewerId") == null ? null : Long.valueOf(String.valueOf(body.get("reviewerId")));
        String status = String.valueOf(body.getOrDefault("status", "approved"));
        String remark = String.valueOf(body.getOrDefault("remark", ""));
        return authService.reviewVerifyRequest(id, reviewerId, status, remark);
    }

    @GetMapping("/audit/login")
    public R<?> listLoginAudits(@RequestParam(required = false) Long userId,
                                @RequestParam(required = false) Integer success,
                                @RequestParam(defaultValue = "1") Integer pageNo,
                                @RequestParam(defaultValue = "20") Integer pageSize,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return authService.listLoginAudits(userId, success, pageNo, pageSize, startTime, endTime);
    }

    @GetMapping("/audit/profile-changes")
    public R<?> listProfileChangeLogs(@RequestParam(required = false) Long userId,
                                      @RequestParam(required = false) String changeType,
                                      @RequestParam(defaultValue = "1") Integer pageNo,
                                      @RequestParam(defaultValue = "20") Integer pageSize,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return authService.listProfileChangeLogs(userId, changeType, pageNo, pageSize, startTime, endTime);
    }

    @GetMapping("/audit/password-changes")
    public R<?> listPasswordChangeLogs(@RequestParam(required = false) Long userId,
                                       @RequestParam(required = false) Integer success,
                                       @RequestParam(defaultValue = "1") Integer pageNo,
                                       @RequestParam(defaultValue = "20") Integer pageSize,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return authService.listPasswordChangeLogs(userId, success, pageNo, pageSize, startTime, endTime);
    }

    @GetMapping("/audit/avatar-history")
    public R<?> listAvatarHistory(@RequestParam(required = false) Long userId,
                                  @RequestParam(defaultValue = "1") Integer pageNo,
                                  @RequestParam(defaultValue = "20") Integer pageSize,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return authService.listAvatarHistory(userId, pageNo, pageSize, startTime, endTime);
    }

    @GetMapping("/audit/summary")
    public R<?> auditSummary(@RequestParam(required = false) Long userId,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return authService.auditSummary(userId, startTime, endTime);
    }
}
