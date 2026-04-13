package com.elder.health.controller;

import com.elder.health.entity.*;
import com.elder.health.service.CommunityService;
import com.elder.health.service.CommunityActivityService;
import com.elder.health.service.ElderActivityService;
import com.elder.health.service.FamilyActivityService;
import com.elder.health.service.VolunteerActivityService;
import com.elder.health.dto.activity.*;
import com.elder.health.util.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService communityService;
    private final CommunityActivityService communityActivityService;
    private final ElderActivityService elderActivityService;
    private final FamilyActivityService familyActivityService;
    private final VolunteerActivityService volunteerActivityService;

    // ──── 通知 ────
    @GetMapping("/notices")
    public R<?> notices() { return communityService.listNotices(); }

    @PostMapping("/community/notices")
    public R<?> createNotice(HttpServletRequest req, @RequestBody CommunityNotice notice) {
        notice.setPublisherId((Long) req.getAttribute("userId"));
        return communityService.createNotice(notice);
    }

    @PutMapping("/notices/{id}/read")
    public R<?> markNoticeRead(HttpServletRequest req, @PathVariable Long id) {
        return communityService.markNoticeRead(id, (Long) req.getAttribute("userId"));
    }

    @GetMapping("/notices/read-ids")
    public R<?> listReadNoticeIds(HttpServletRequest req) {
        return communityService.listReadNoticeIds((Long) req.getAttribute("userId"));
    }

    // ──── 活动管理 ────
    @PostMapping("/community/activities")
    public R<?> createActivity(HttpServletRequest req, @RequestBody CreateActivityCmd cmd) {
        cmd.setCreatedBy((Long) req.getAttribute("userId"));
        Long activityId = communityActivityService.createActivity(cmd);
        return R.ok(activityId);
    }

    @PutMapping("/community/activities/{id}/publish")
    public R<?> publishActivity(HttpServletRequest req, @PathVariable Long id) {
        communityActivityService.publishActivity(id, (Long) req.getAttribute("userId"));
        return R.ok("活动发布成功");
    }

    @PutMapping("/community/activities/{id}/cancel")
    public R<?> cancelActivity(HttpServletRequest req, @PathVariable Long id, @RequestParam String reason) {
        communityActivityService.cancelActivity(id, reason, (Long) req.getAttribute("userId"));
        return R.ok("活动取消成功");
    }

    @GetMapping("/community/activities")
    public R<?> listActivities(ActivityQuery query) {
        if (query.getPageNo() == null) query.setPageNo(1);
        if (query.getPageSize() == null) query.setPageSize(10);
        return R.ok(communityActivityService.listActivities(query));
    }

    @GetMapping("/community/activities/{id}/participants")
    public R<?> listParticipants(@PathVariable Long id, @RequestParam(required = false) String status) {
        AttendanceFilter filter = status != null ? AttendanceFilter.valueOf(status) : AttendanceFilter.ALL;
        return R.ok(communityActivityService.listParticipants(id, filter));
    }

    @PostMapping("/community/activities/{id}/checkin")
    public R<?> checkIn(HttpServletRequest req, @PathVariable Long id, @RequestBody CheckInCmd cmd) {
        cmd.setActivityId(id);
        cmd.setOperatorId((Long) req.getAttribute("userId"));
        communityActivityService.checkInByQRCode(cmd);
        return R.ok("签到成功");
    }

    @PostMapping("/community/activities/{id}/checkin/batch")
    public R<?> batchCheckIn(HttpServletRequest req, @PathVariable Long id, @RequestBody BatchCheckInCmd cmd) {
        cmd.setActivityId(id);
        cmd.setOperatorId((Long) req.getAttribute("userId"));
        communityActivityService.batchCheckIn(cmd);
        return R.ok("批量签到成功");
    }

    @GetMapping("/community/activities/{id}/attendance-summary")
    public R<?> getAttendanceSummary(@PathVariable Long id) {
        return R.ok(communityActivityService.getAttendanceSummary(id));
    }

    @GetMapping("/community/activities/{id}/no-show")
    public R<?> listNoShowParticipants(@PathVariable Long id) {
        return R.ok(communityActivityService.listNoShowParticipants(id));
    }

    @PostMapping("/community/activities/contacts/result")
    public R<?> recordContactResult(HttpServletRequest req, @RequestBody ContactResultCmd cmd) {
        cmd.setOperatorId((Long) req.getAttribute("userId"));
        communityActivityService.recordContactResult(cmd);
        return R.ok("联系记录已保存");
    }

    @PutMapping("/community/activities/{id}/refresh-attendance")
    public R<?> refreshAttendanceStatus(@PathVariable Long id) {
        communityActivityService.refreshAttendanceStatus(id);
        return R.ok("出勤状态已更新");
    }

    // ──── 长者活动 ────
    @GetMapping("/elder/activities")
    public R<?> listElderActivities(HttpServletRequest req, ActivityQuery query) {
        if (query.getPageNo() == null) query.setPageNo(1);
        if (query.getPageSize() == null) query.setPageSize(10);
        return R.ok(elderActivityService.listAvailableActivities((Long) req.getAttribute("userId"), query));
    }

    @PostMapping("/elder/activities/{id}/signup")
    public R<?> elderSignup(HttpServletRequest req, @PathVariable Long id) {
        elderActivityService.signup(id, (Long) req.getAttribute("userId"));
        return R.ok("报名成功");
    }

    @PutMapping("/elder/activities/{id}/cancel-signup")
    public R<?> elderCancelSignup(HttpServletRequest req, @PathVariable Long id, @RequestParam String reason) {
        elderActivityService.cancelSignup(id, (Long) req.getAttribute("userId"), reason);
        return R.ok("取消报名成功");
    }

    @GetMapping("/elder/activities/my-records")
    public R<?> myActivityRecords(HttpServletRequest req, @RequestParam(required = false) String range) {
        return R.ok(elderActivityService.myActivityRecords((Long) req.getAttribute("userId"), range));
    }

    @PostMapping("/elder/activities/{id}/checkin")
    public R<?> elderCheckIn(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, String> body) {
        String token = body.get("token");
        elderActivityService.submitCheckInToken(id, (Long) req.getAttribute("userId"), token);
        return R.ok("签到成功");
    }

    // ──── 亲属活动 ────
    @GetMapping("/family/elders/{elderId}/activities")
    public R<?> listElderActivitiesForFamily(HttpServletRequest req, @PathVariable Long elderId, ActivityQuery query) {
        if (query.getPageNo() == null) query.setPageNo(1);
        if (query.getPageSize() == null) query.setPageSize(10);
        return R.ok(familyActivityService.listElderActivities((Long) req.getAttribute("userId"), elderId, query));
    }

    @PostMapping("/family/elders/{elderId}/activities/{id}/signup")
    public R<?> signupForElder(HttpServletRequest req, @PathVariable Long elderId, @PathVariable Long id) {
        familyActivityService.signupForElder(id, (Long) req.getAttribute("userId"), elderId);
        return R.ok("代报名成功");
    }

    @PutMapping("/family/elders/{elderId}/activities/{id}/cancel")
    public R<?> cancelForElder(HttpServletRequest req, @PathVariable Long elderId, @PathVariable Long id) {
        familyActivityService.cancelForElder(id, (Long) req.getAttribute("userId"), elderId);
        return R.ok("取消报名成功");
    }

    @GetMapping("/family/elders/{elderId}/activities/{id}/attendance")
    public R<?> getElderAttendance(HttpServletRequest req, @PathVariable Long elderId, @PathVariable Long id) {
        return R.ok(familyActivityService.getElderAttendance((Long) req.getAttribute("userId"), elderId, id));
    }

    // ──── 志愿者活动 ────
    @GetMapping("/volunteer/activities/assigned")
    public R<?> getAssignedActivities(HttpServletRequest req) {
        return R.ok(volunteerActivityService.myAssignedActivities((Long) req.getAttribute("userId")));
    }

    @PostMapping("/volunteer/activities/{id}/assist-checkin")
    public R<?> assistCheckIn(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, Long> body) {
        volunteerActivityService.assistCheckIn(id, body.get("participantId"), (Long) req.getAttribute("userId"));
        return R.ok("辅助签到成功");
    }

    @PostMapping("/volunteer/activities/{id}/incidents")
    public R<?> reportIncident(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, Object> body) {
        volunteerActivityService.reportActivityIncident(id, body, (Long) req.getAttribute("userId"));
        return R.ok("异常上报成功");
    }

    // ──── 便民服务 ────
    @PostMapping("/appointments")
    public R<?> createAppointment(HttpServletRequest req, @RequestBody ServiceAppointment appt) {
        Long userId = (Long) req.getAttribute("userId");
        appt.setUserId(userId);
        if (appt.getElderId() == null) appt.setElderId(userId);
        return communityService.createAppointment(appt);
    }

    @GetMapping("/appointments")
    public R<?> appointments(HttpServletRequest req) {
        return communityService.listAppointments((Long) req.getAttribute("userId"));
    }

    @DeleteMapping("/appointments/{id}")
    public R<?> cancelAppointment(@PathVariable Long id) {
        return communityService.cancelAppointment(id);
    }

    @PutMapping("/appointments/{id}/rate")
    public R<?> rateAppointment(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return communityService.rateAppointment(id, (int) body.get("rating"), (String) body.get("review"));
    }

    // ──── 医生咨询 ────
    @PostMapping("/consults")
    public R<?> createConsult(HttpServletRequest req, @RequestBody DoctorConsult consult) {
        consult.setUserId((Long) req.getAttribute("userId"));
        return communityService.createConsult(consult);
    }

    @GetMapping("/consults")
    public R<?> consults(HttpServletRequest req) {
        return communityService.listConsults((Long) req.getAttribute("userId"));
    }

    @PutMapping("/community/consults/{id}/reply")
    public R<?> replyConsult(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, String> body) {
        return communityService.replyConsult(id, (Long) req.getAttribute("userId"), body.get("reply"));
    }

    // ──── 病历 ────
    @GetMapping("/records")
    public R<?> records(HttpServletRequest req, @RequestParam(required = false) Long elderId) {
        Long userId = elderId != null ? elderId : (Long) req.getAttribute("userId");
        return communityService.listRecords(userId);
    }

    @PostMapping("/records")
    public R<?> addRecord(HttpServletRequest req, @RequestBody MedicalRecord record) {
        if (record.getUserId() == null) record.setUserId((Long) req.getAttribute("userId"));
        return communityService.addRecord(record);
    }

    @PostMapping("/records/upload")
    public R<?> uploadRecord(HttpServletRequest req,
                             @RequestParam("file") MultipartFile file,
                             @RequestParam(required = false) String title,
                             @RequestParam(required = false) String recordType,
                             @RequestParam(required = false) String note,
                             @RequestParam(required = false) String reviewDate) {
        return communityService.uploadRecordImage((Long) req.getAttribute("userId"), file, title, recordType, note, reviewDate);
    }

    // ──── 志愿者任务 ────
    @GetMapping("/volunteer/tasks")
    public R<?> tasks(HttpServletRequest req, @RequestParam(required = false) String status) {
        return communityService.listTasks((Long) req.getAttribute("userId"), status, null, null);
    }

    @GetMapping("/community/tasks")
    public R<?> allTasks(HttpServletRequest req, @RequestParam(required = false) String status) {
        String userRole = (String) req.getAttribute("userRole");
        Long userId = (Long) req.getAttribute("userId");
        
        // 社区角色可以查看所有任务，其他角色只能查看自己发布的任务
        if ("community".equals(userRole)) {
            return communityService.listTasks(null, status, null, null);
        } else {
            return communityService.listTasks(null, status, userId, userRole);
        }
    }

    @PostMapping("/api/tasks")
    public R<?> createTask(HttpServletRequest req, @RequestBody VolunteerTask task) {
        task.setPublisherId((Long) req.getAttribute("userId"));
        task.setPublisherRole((String) req.getAttribute("userRole"));
        return communityService.createTask(task);
    }

    @PostMapping("/api/tasks/batch")
    public R<?> batchCreateTasks(HttpServletRequest req, @RequestBody List<VolunteerTask> tasks) {
        String userRole = (String) req.getAttribute("userRole");
        Long userId = (Long) req.getAttribute("userId");
        tasks.forEach(task -> {
            task.setPublisherId(userId);
            task.setPublisherRole(userRole);
        });
        return communityService.batchCreateTasks(tasks);
    }

    @PutMapping("/api/tasks/{id}/publish")
    public R<?> publishTask(@PathVariable Long id) {
        return communityService.publishTask(id);
    }

    @PostMapping("/api/tasks/{id}/grab")
    public R<?> grabTask(HttpServletRequest req, @PathVariable Long id) {
        return communityService.grabTask(id, (Long) req.getAttribute("userId"));
    }

    @PutMapping("/api/tasks/{id}/assign")
    public R<?> assignTask(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, Long> body) {
        return communityService.assignTask(id, body.get("volunteerId"), (Long) req.getAttribute("userId"));
    }

    @PutMapping("/api/tasks/{id}/checkin")
    public R<?> checkInTask(HttpServletRequest req, @PathVariable Long id) {
        return communityService.checkInTask(id, (Long) req.getAttribute("userId"));
    }

    @PutMapping("/api/tasks/{id}/complete")
    public R<?> completeTask(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, String> body) {
        return communityService.completeTask(id, (Long) req.getAttribute("userId"), body.get("evidence"));
    }

    @PutMapping("/api/tasks/{id}/confirm")
    public R<?> confirmTaskCompletion(HttpServletRequest req, @PathVariable Long id) {
        return communityService.confirmTaskCompletion(id, (Long) req.getAttribute("userId"));
    }

    @PutMapping("/api/tasks/{id}/cancel")
    public R<?> cancelTask(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, String> body) {
        return communityService.cancelTask(id, body.get("reason"), (Long) req.getAttribute("userId"));
    }

    @PostMapping("/api/tasks/{id}/raise-reward")
    public R<?> raiseReward(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long userId = (Long) req.getAttribute("userId");
        String userRole = (String) req.getAttribute("userRole");
        BigDecimal newAmount = new BigDecimal(body.get("newAmount").toString());
        String reason = (String) body.get("reason");
        return communityService.increaseCommission(id, newAmount, userId, userRole, reason);
    }

    // ──── 长者管理 & 统计 ────
    @GetMapping("/community/elders")
    public R<?> elders() { return communityService.listElders(); }
    
    // ──── 志愿者时长统计 ────
    @GetMapping("/api/statistics/time")
    public R<?> getStatistics(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestParam(required = false) Long volunteerId,
            @RequestParam(required = false) String serviceType) {
        LocalDateTime startTime = start != null ? LocalDateTime.parse(start) : null;
        LocalDateTime endTime = end != null ? LocalDateTime.parse(end) : null;
        return communityService.getStatistics(startTime, endTime, volunteerId, serviceType);
    }
    
    @GetMapping("/api/volunteer/statistics")
    public R<?> getVolunteerStatistics(@RequestParam Long volunteerId) {
        return communityService.getVolunteerStatistics(volunteerId);
    }
    
    @GetMapping("/api/statistics/trend")
    public R<?> getTrendStatistics(
            @RequestParam String type,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end) {
        LocalDateTime startTime = start != null ? LocalDateTime.parse(start) : null;
        LocalDateTime endTime = end != null ? LocalDateTime.parse(end) : null;
        return communityService.getTrendStatistics(type, startTime, endTime);
    }
    
    @GetMapping("/api/volunteer/monthly-stats/{volunteerId}")
    public R<?> getVolunteerMonthlyStats(@PathVariable Long volunteerId) {
        return communityService.getVolunteerMonthlyStats(volunteerId);
    }

    @GetMapping("/community/stats")
    public R<?> stats() { return communityService.dashboardStats(); }

    @GetMapping("/admin/stats")
    public R<?> adminStats() { return communityService.dashboardStats(); }

    // ──── 社区管理 ────
    @GetMapping("/community/list")
    public R<?> listCommunities() { return communityService.listCommunities(); }

    @PostMapping("/community")
    public R<?> createCommunity(@RequestBody Community community) {
        return communityService.createCommunity(community);
    }

    // ──── 投诉管理 ────
    @PostMapping("/api/complaints")
    public R<?> createComplaint(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long elderId = (Long) req.getAttribute("userId");
        return communityService.createComplaint(
            elderId,
            (Long) body.get("taskId"),
            (String) body.get("complaintType"),
            (String) body.get("content"),
            (String) body.get("proofUrl")
        );
    }

    @GetMapping("/api/complaints")
    public R<?> listComplaints(@RequestParam(required = false) String status) {
        return communityService.listComplaints(status);
    }

    @GetMapping("/api/complaints/{id}")
    public R<?> getComplaintDetail(@PathVariable Long id) {
        return communityService.getComplaintDetail(id);
    }

    @PutMapping("/api/complaints/{id}/handle")
    public R<?> handleComplaint(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long handledBy = (Long) req.getAttribute("userId");
        return communityService.handleComplaint(id, (String) body.get("result"), (String) body.get("handleOpinion"), handledBy);
    }

    @PostMapping("/api/complaints/{id}/appeal")
    public R<?> volunteerAppeal(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, Object> body) {
        return communityService.volunteerAppeal(id, (String) body.get("appealContent"), (String) body.get("appealProof"));
    }

    // ──── 地址访问管理 ────
    @PostMapping("/api/address/token")
    public R<?> createAddressToken(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long viewerId = (Long) req.getAttribute("userId");
        String viewerRole = (String) req.getAttribute("userRole");
        return communityService.createAddressToken(
            (Long) body.get("elderId"),
            viewerId,
            viewerRole,
            (String) body.get("accessReason"),
            (Integer) body.getOrDefault("durationMinutes", 10)
        );
    }

    @PostMapping("/api/address/verify")
    public R<?> verifyAddressToken(@RequestBody Map<String, Object> body) {
        return communityService.verifyAddressToken((String) body.get("token"));
    }

    @PutMapping("/api/address/token/{id}/revoke")
    public R<?> revokeAddressToken(HttpServletRequest req, @PathVariable Long id) {
        return communityService.revokeAddressToken(id, (Long) req.getAttribute("userId"));
    }

    @GetMapping("/api/address/tokens")
    public R<?> listActiveAddressTokens(@RequestParam(required = false) Long elderId,
                                        @RequestParam(required = false) Long viewerId) {
        return communityService.listActiveAddressTokens(elderId, viewerId);
    }

    @GetMapping("/api/address/logs")
    public R<?> listAddressAccessLogs(@RequestParam(required = false) Long elderId,
                                      @RequestParam(required = false) Long viewerId) {
        return communityService.listAddressAccessLogs(elderId, viewerId);
    }

    @GetMapping("/api/address/stats")
    public R<?> addressAccessStats(@RequestParam(required = false) Long elderId,
                                   @RequestParam(required = false) Long viewerId) {
        return communityService.addressAccessStats(elderId, viewerId);
    }

    @GetMapping("/api/address/{elderId}")
    public R<?> getUserAddressWithPrivacy(HttpServletRequest req, @PathVariable Long elderId) {
        Long viewerId = (Long) req.getAttribute("userId");
        String viewerRole = (String) req.getAttribute("userRole");
        return communityService.getUserAddressWithPrivacy(elderId, viewerId, viewerRole);
    }

    // ──── 志愿者服务统计 ────
    @GetMapping("/community/volunteer/stats/{volunteerId}")
    public R<?> getVolunteerStats(@PathVariable Long volunteerId) {
        return communityService.getVolunteerMonthlyStats(volunteerId);
    }

    @GetMapping("/community/monthly-stats")
    public R<?> getMonthlyStats() { return communityService.getMonthlyServiceStats(); }

    // ──── 绩效考核管理 ────
    @PostMapping("/community/assessments/periods")
    public R<?> createAssessmentPeriod(@RequestBody VolunteerAssessmentPeriod period) {
        return communityService.createAssessmentPeriod(period);
    }

    @GetMapping("/community/assessments/periods")
    public R<?> listAssessmentPeriods() {
        return communityService.listAssessmentPeriods();
    }

    @GetMapping("/community/assessments/periods/{id}")
    public R<?> getAssessmentPeriod(@PathVariable Long id) {
        return communityService.getAssessmentPeriod(id);
    }

    @PutMapping("/community/assessments/periods/{id}")
    public R<?> updateAssessmentPeriod(@PathVariable Long id, @RequestBody VolunteerAssessmentPeriod period) {
        return communityService.updateAssessmentPeriod(id, period);
    }

    @PostMapping("/community/assessments")
    public R<?> submitVolunteerScore(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long graderId = (Long) req.getAttribute("userId");
        return communityService.submitVolunteerScore(
            (Long) body.get("volunteerId"),
            (Long) body.get("periodId"),
            (Map<String, Object>) body.get("dimensions"),
            (String) body.get("remark"),
            graderId
        );
    }

    @GetMapping("/community/assessments")
    public R<?> getVolunteerAssessment(@RequestParam Long volunteerId, @RequestParam Long periodId) {
        return communityService.getVolunteerAssessment(volunteerId, periodId);
    }

    @GetMapping("/community/assessments/list")
    public R<?> listVolunteerAssessments(@RequestParam(required = false) Long periodId) {
        return communityService.listVolunteerAssessments(periodId);
    }

    @PutMapping("/community/assessments/{id}/archive")
    public R<?> archiveAssessment(@PathVariable Long id) {
        return communityService.archiveAssessment(id);
    }


}
