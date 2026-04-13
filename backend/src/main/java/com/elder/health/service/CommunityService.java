package com.elder.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elder.health.entity.*;
import com.elder.health.mapper.*;
import com.elder.health.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommunityService {

    private final CommunityNoticeMapper noticeMapper;
    private final CommunityActivityMapper activityMapper;
    private final ServiceAppointmentMapper appointmentMapper;
    private final DoctorConsultMapper consultMapper;
    private final VolunteerTaskMapper taskMapper;
    private final SysUserMapper userMapper;
    private final MedicalRecordMapper recordMapper;
    private final CommunityMapper communityMapper;
    private final TaskComplaintMapper complaintMapper;
    private final AddressAccessTokenMapper addressTokenMapper;
    private final AddressAccessLogMapper addressLogMapper;
    private final VolunteerServiceLogMapper serviceLogMapper;
    private final TaskGrabAttemptMapper taskGrabAttemptMapper;
    private final VolunteerTaskGrabLogMapper volunteerTaskGrabLogMapper;
    private final TaskTimelineMapper taskTimelineMapper;
    private final VolunteerTimeLedgerMapper timeLedgerMapper;
    private final TaskPriceAdjustmentHistoryMapper priceAdjustmentMapper;
    private final VolunteerAssessmentPeriodMapper assessmentPeriodMapper;
    private final VolunteerAssessmentMapper assessmentMapper;
    private final ActivityParticipantMapper participantMapper;
    private final ElderFamilyBindingMapper elderFamilyBindingMapper;
    private final NoticeReadMapper noticeReadMapper;

    // ──── 通知 ────
    public R<?> listNotices() {
        return R.ok(noticeMapper.selectList(new LambdaQueryWrapper<CommunityNotice>()
                .eq(CommunityNotice::getStatus, 1)
                .orderByDesc(CommunityNotice::getCreatedAt)));
    }

    public R<?> createNotice(CommunityNotice notice) {
        notice.setStatus(1);
        noticeMapper.insert(notice);
        return R.ok(notice);
    }

    @Transactional
    public R<?> markNoticeRead(Long noticeId, Long userId) {
        CommunityNotice notice = noticeMapper.selectById(noticeId);
        if (notice == null || !Objects.equals(notice.getStatus(), 1)) {
            return R.fail("通知不存在");
        }

        NoticeRead existed = noticeReadMapper.selectOne(new LambdaQueryWrapper<NoticeRead>()
                .eq(NoticeRead::getNoticeId, noticeId)
                .eq(NoticeRead::getUserId, userId)
                .last("LIMIT 1"));
        if (existed != null) {
            return R.ok("已读");
        }

        NoticeRead noticeRead = new NoticeRead();
        noticeRead.setNoticeId(noticeId);
        noticeRead.setUserId(userId);
        noticeReadMapper.insert(noticeRead);
        return R.ok();
    }

    public R<?> listReadNoticeIds(Long userId) {
        List<NoticeRead> reads = noticeReadMapper.selectList(new LambdaQueryWrapper<NoticeRead>()
                .eq(NoticeRead::getUserId, userId));
        return R.ok(reads.stream().map(NoticeRead::getNoticeId).collect(Collectors.toList()));
    }

    // ──── 活动 ────
    public R<?> listActivities(String type) {
        var wrapper = new LambdaQueryWrapper<CommunityActivity>()
                .eq(type != null && !"全部".equals(type), CommunityActivity::getCategory, type)
                .orderByDesc(CommunityActivity::getCreatedAt);
        return R.ok(activityMapper.selectList(wrapper));
    }

    public R<?> getActivity(Long id) {
        return R.ok(activityMapper.selectById(id));
    }

    @Transactional
    public R<?> signupActivity(Long activityId, Long userId) {
        CommunityActivity act = activityMapper.selectById(activityId);
        if (act == null) return R.fail("活动不存在");
        
        // 查询已报名人数
        Long enrolledCount = participantMapper.selectCount(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getAttendanceStatus, "REGISTERED"));
        
        if (enrolledCount >= act.getCapacity().longValue()) return R.fail("名额已满");
        
        // 创建报名记录
        ActivityParticipant participant = new ActivityParticipant();
        participant.setActivityId(activityId);
        participant.setElderId(userId);
        participant.setRegisterSource("elder");
        participant.setAttendanceStatus("REGISTERED");
        participant.setCreatedAt(LocalDateTime.now());
        participant.setUpdatedAt(LocalDateTime.now());
        
        participantMapper.insert(participant);
        return R.ok("报名成功");
    }

    @Transactional
    public R<?> cancelSignup(Long activityId, Long userId) {
        CommunityActivity act = activityMapper.selectById(activityId);
        if (act == null) return R.fail("活动不存在");
        
        // 查询报名记录
        ActivityParticipant participant = participantMapper.selectOne(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getElderId, userId)
                .eq(ActivityParticipant::getAttendanceStatus, "REGISTERED"));
        
        if (participant == null) return R.fail("未报名该活动");
        
        // 更新状态为取消
        participant.setAttendanceStatus("CANCELLED");
        participant.setUpdatedAt(LocalDateTime.now());
        participantMapper.updateById(participant);
        
        return R.ok("已取消报名");
    }

    // ──── 便民服务预约 ────
    public R<?> createAppointment(ServiceAppointment appt) {
        appt.setStatus("待服务");
        appointmentMapper.insert(appt);
        return R.ok(appt);
    }

    public R<?> listAppointments(Long userId) {
        return R.ok(appointmentMapper.selectList(new LambdaQueryWrapper<ServiceAppointment>()
                .and(w -> w.eq(ServiceAppointment::getUserId, userId)
                        .or().eq(ServiceAppointment::getElderId, userId))
                .orderByDesc(ServiceAppointment::getCreatedAt)));
    }

    public R<?> cancelAppointment(Long id) {
        ServiceAppointment appt = appointmentMapper.selectById(id);
        if (appt == null) return R.fail("预约不存在");
        appt.setStatus("已取消");
        appointmentMapper.updateById(appt);
        return R.ok();
    }

    public R<?> rateAppointment(Long id, int rating, String review) {
        ServiceAppointment appt = appointmentMapper.selectById(id);
        if (appt == null) return R.fail("预约不存在");
        appt.setRating(rating);
        appt.setReview(review);
        appointmentMapper.updateById(appt);
        return R.ok();
    }

    // ──── 医生咨询 ────
    public R<?> createConsult(DoctorConsult consult) {
        consult.setReplied(0);
        consultMapper.insert(consult);
        return R.ok(consult);
    }

    public R<?> listConsults(Long userId) {
        return R.ok(consultMapper.selectList(new LambdaQueryWrapper<DoctorConsult>()
                .eq(DoctorConsult::getUserId, userId)
                .orderByDesc(DoctorConsult::getCreatedAt)));
    }

    public R<?> replyConsult(Long id, Long doctorId, String reply) {
        DoctorConsult c = consultMapper.selectById(id);
        if (c == null) return R.fail("咨询不存在");
        c.setDoctorId(doctorId);
        c.setReply(reply);
        c.setReplied(1);
        c.setRepliedAt(LocalDateTime.now());
        consultMapper.updateById(c);
        return R.ok();
    }

    // ──── 病历 ────
    public R<?> listRecords(Long userId) {
        return R.ok(recordMapper.selectList(new LambdaQueryWrapper<MedicalRecord>()
                .eq(MedicalRecord::getUserId, userId)
                .orderByDesc(MedicalRecord::getRecordDate)));
    }

    public R<?> addRecord(MedicalRecord record) {
        recordMapper.insert(record);
        return R.ok(record);
    }

    public R<?> uploadRecordImage(Long userId, MultipartFile file, String title, String recordType, String note, String reviewDate) {
        if (file == null || file.isEmpty()) return R.fail(400, "请上传病历图片");
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) return R.fail(400, "仅支持图片格式");
        String ext = ".jpg";
        String n = file.getOriginalFilename();
        if (n != null && n.contains(".")) ext = n.substring(n.lastIndexOf('.'));
        String fileName = "record_" + userId + "_" + System.currentTimeMillis() + ext;
        Path dir = Path.of("uploads", "records", String.valueOf(userId));
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(fileName);
            file.transferTo(target.toFile());
            MedicalRecord mr = new MedicalRecord();
            mr.setUserId(userId);
            mr.setTitle(title == null || title.isBlank() ? "病历上传" : title);
            mr.setRecordType(recordType == null || recordType.isBlank() ? "其他" : recordType);
            mr.setRecordDate(java.time.LocalDate.now());
            mr.setNote(note);
            mr.setImageUrl("/api/uploads/records/" + userId + "/" + fileName);
            if (reviewDate != null && !reviewDate.isBlank()) mr.setReviewDate(java.time.LocalDate.parse(reviewDate));
            recordMapper.insert(mr);
            return R.ok(mr);
        } catch (IOException e) {
            return R.fail(500, "病历上传失败");
        }
    }

    // ──── 志愿者任务 ────
    public R<?> listTasks(Long volunteerId, String status, Long publisherId, String publisherRole) {
        var wrapper = new LambdaQueryWrapper<VolunteerTask>()
                .eq(volunteerId != null, VolunteerTask::getAssignedVolunteerId, volunteerId)
                .eq(status != null, VolunteerTask::getStatus, status)
                .eq(publisherId != null, VolunteerTask::getPublisherId, publisherId)
                .eq(publisherRole != null, VolunteerTask::getPublisherRole, publisherRole)
                .orderByDesc(VolunteerTask::getCreatedAt);
        var tasks = taskMapper.selectList(wrapper);
        for (var t : tasks) {
            SysUser elder = userMapper.selectById(t.getElderId());
            if (elder != null) t.setElderName(elder.getName());
            if (t.getAssignedVolunteerId() != null) {
                SysUser vol = userMapper.selectById(t.getAssignedVolunteerId());
                if (vol != null) t.setVolunteerName(vol.getName());
            }
            SysUser publisher = userMapper.selectById(t.getPublisherId());
            if (publisher != null) t.setPublisherName(publisher.getName());
        }
        return R.ok(tasks);
    }

    @Transactional
    public R<?> createTask(VolunteerTask task) {
        // 校验必填字段
        if (task.getDetail() == null || task.getDetail().trim().isEmpty()) {
            return R.fail("具体事项不能为空");
        }
        if (task.getCategory() == null || task.getCategory().trim().isEmpty()) {
            return R.fail("任务大类不能为空");
        }
        if ("PAID".equals(task.getCompensationType()) && (task.getCommissionAmount() == null || task.getCommissionAmount().compareTo(BigDecimal.ZERO) <= 0)) {
            return R.fail("有偿任务必须设置佣金金额");
        }
        if ("FREE".equals(task.getCompensationType())) {
            task.setCommissionAmount(BigDecimal.ZERO);
        }
        
        // 验证服务对象
        SysUser elder = userMapper.selectById(task.getElderId());
        if (elder == null || !"elder".equals(elder.getRole())) {
            return R.fail("服务对象不存在或不是长者");
        }
        
        // 角色权限验证
        if ("elder".equals(task.getPublisherRole())) {
            // 长者只能给自己发任务
            if (!task.getPublisherId().equals(task.getElderId())) {
                return R.fail("长者只能给自己发布任务");
            }
            
            // 检查任务数量限制：长者最多发布5条未完成任务
            Long elderTaskCount = taskMapper.selectCount(new LambdaQueryWrapper<VolunteerTask>()
                    .eq(VolunteerTask::getPublisherId, task.getPublisherId())
                    .notIn(VolunteerTask::getStatus, Arrays.asList("COMPLETED", "CANCELLED", "TIMEOUT_CLOSED")));
            if (elderTaskCount >= 5) {
                return R.fail("您当前已有5条未完成任务，请先完成或取消已有任务");
            }
        } else if ("family".equals(task.getPublisherRole())) {
            // 亲属只能给绑定的长者发任务
            // 验证亲属与老人的绑定关系
            Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getId, task.getPublisherId())
                    .eq(SysUser::getRole, "family"));
            if (count == null || count == 0) {
                return R.fail("发布人不是亲属角色");
            }
            
            // 验证绑定关系
            Long bindingCount = elderFamilyBindingMapper.selectCount(new LambdaQueryWrapper<ElderFamilyBinding>()
                    .eq(ElderFamilyBinding::getFamilyId, task.getPublisherId())
                    .eq(ElderFamilyBinding::getElderId, task.getElderId()));
            if (bindingCount == null || bindingCount == 0) {
                return R.fail("亲属只能给已绑定的长者发布任务");
            }
            
            // 检查任务数量限制：亲属最多发布5条未完成任务
            Long familyTaskCount = taskMapper.selectCount(new LambdaQueryWrapper<VolunteerTask>()
                    .eq(VolunteerTask::getPublisherId, task.getPublisherId())
                    .notIn(VolunteerTask::getStatus, Arrays.asList("COMPLETED", "CANCELLED", "TIMEOUT_CLOSED")));
            if (familyTaskCount >= 5) {
                return R.fail("您当前已有5条未完成任务，请先完成或取消已有任务");
            }
        } else if ("community".equals(task.getPublisherRole())) {
            // 社区可以给辖区内长者发任务
            // 可以添加社区辖区验证逻辑
        } else if ("volunteer".equals(task.getPublisherRole())) {
            return R.fail("志愿者不能发布任务");
        }
        
        // 设置默认值
        if (task.getStatus() == null) {
            task.setStatus("DRAFT");
        }
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        
        // 生成任务ID并保存
        taskMapper.insert(task);
        
        // 记录时间线
        createTaskTimeline(task.getId(), "TASK_CREATED", task.getPublisherId(), task.getPublisherRole(), "DRAFT", "DRAFT", "任务创建");
        
        return R.ok(task);
    }

    @Transactional
    public R<?> batchCreateTasks(List<VolunteerTask> tasks) {
        // 验证批量创建权限：只有社区角色可以批量创建任务
        if (tasks.isEmpty()) {
            return R.fail("任务列表不能为空");
        }
        
        String publisherRole = tasks.get(0).getPublisherRole();
        if (!"community".equals(publisherRole)) {
            return R.fail("只有社区角色可以批量创建任务");
        }
        
        for (VolunteerTask task : tasks) {
            // 应用相同的校验逻辑
            if (task.getDetail() == null || task.getDetail().trim().isEmpty()) {
                return R.fail("具体事项不能为空");
            }
            if (task.getCategory() == null || task.getCategory().trim().isEmpty()) {
                return R.fail("任务大类不能为空");
            }
            
            // 验证服务对象
            SysUser elder = userMapper.selectById(task.getElderId());
            if (elder == null || !"elder".equals(elder.getRole())) {
                return R.fail("服务对象不存在或不是长者");
            }
            
            // 设置默认值
            task.setStatus("DRAFT");
            task.setCreatedAt(LocalDateTime.now());
            task.setUpdatedAt(LocalDateTime.now());
            
            taskMapper.insert(task);
            
            // 记录时间线
            createTaskTimeline(task.getId(), "TASK_CREATED", task.getPublisherId(), task.getPublisherRole(), "DRAFT", "DRAFT", "批量任务创建");
        }
        return R.ok("批量任务创建成功");
    }

    @Transactional
    public R<?> publishTask(Long taskId) {
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        if (!"DRAFT".equals(task.getStatus())) {
            return R.fail("任务状态不允许发布");
        }
        
        String oldStatus = task.getStatus();
        task.setStatus("PUBLISHED");
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        
        createTaskTimeline(taskId, "TASK_PUBLISHED", task.getPublisherId(), task.getPublisherRole(), oldStatus, "PUBLISHED", "任务发布");
        return R.ok("任务发布成功");
    }

    @Transactional
    public R<?> grabTask(Long taskId, Long volunteerId) {
        // 使用乐观锁实现并发控制
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) {
            createTaskGrabAttempt(taskId, volunteerId, "FAILED", "任务不存在");
            return R.fail("任务不存在");
        }
        
        if (!"PUBLISHED".equals(task.getStatus())) {
            createTaskGrabAttempt(taskId, volunteerId, "FAILED", "任务状态不允许抢单");
            return R.fail("任务状态不允许抢单");
        }
        
        if (!"OPEN_GRAB".equals(task.getDispatchMode())) {
            createTaskGrabAttempt(taskId, volunteerId, "FAILED", "此任务为指派模式，不能抢单");
            return R.fail("此任务为指派模式，不能抢单");
        }
        
        // 检查抢单截止时间
        if (task.getGrabDeadline() != null && LocalDateTime.now().isAfter(task.getGrabDeadline())) {
            createTaskGrabAttempt(taskId, volunteerId, "FAILED", "抢单已截止");
            return R.fail("抢单已截止");
        }
        
        // 尝试更新任务状态
        String oldStatus = task.getStatus();
        task.setAssignedVolunteerId(volunteerId);
        task.setStatus("GRABBED");
        task.setUpdatedAt(LocalDateTime.now());
        
        int result = taskMapper.updateById(task);
        
        if (result == 0) {
            createTaskGrabAttempt(taskId, volunteerId, "FAILED", "任务已被其他志愿者抢取");
            return R.fail("抢单失败，任务已被其他志愿者抢取");
        }
        
        createTaskGrabAttempt(taskId, volunteerId, "SUCCESS", null);
        createTaskTimeline(taskId, "TASK_GRABBED", volunteerId, "volunteer", oldStatus, "GRABBED", "志愿者抢单");
        return R.ok("抢单成功");
    }

    @Transactional
    public R<?> assignTask(Long taskId, Long volunteerId, Long communityOperatorId) {
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        
        if (!"PUBLISHED".equals(task.getStatus())) {
            return R.fail("任务状态不允许指派");
        }
        
        if (!"ASSIGN".equals(task.getDispatchMode())) {
            return R.fail("此任务为抢单模式，不能指派");
        }
        
        String oldStatus = task.getStatus();
        task.setAssignedVolunteerId(volunteerId);
        task.setStatus("GRABBED");
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        
        createTaskTimeline(taskId, "TASK_ASSIGNED", communityOperatorId, "community", oldStatus, "GRABBED", "社区指派任务");
        return R.ok("任务指派成功");
    }

    @Transactional
    public R<?> checkInTask(Long taskId, Long volunteerId) {
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        if (!volunteerId.equals(task.getAssignedVolunteerId())) {
            return R.fail("无权操作此任务");
        }
        if (!"GRABBED".equals(task.getStatus())) {
            return R.fail("任务状态不允许签到");
        }
        
        String oldStatus = task.getStatus();
        task.setCheckinAt(LocalDateTime.now());
        task.setStatus("IN_PROGRESS");
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        
        createTaskTimeline(taskId, "CHECKED_IN", volunteerId, "volunteer", oldStatus, "IN_PROGRESS", "志愿者签到");
        return R.ok("签到成功");
    }

    @Transactional
    public R<?> completeTask(Long taskId, Long volunteerId, String evidence) {
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        if (!volunteerId.equals(task.getAssignedVolunteerId())) {
            return R.fail("无权操作此任务");
        }
        if (!"IN_PROGRESS".equals(task.getStatus())) {
            return R.fail("任务状态不允许完成");
        }
        
        String oldStatus = task.getStatus();
        task.setStatus("PENDING_CONFIRM");
        task.setFinishAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        
        createTaskTimeline(taskId, "SUBMITTED_COMPLETION", volunteerId, "volunteer", oldStatus, "PENDING_CONFIRM", "志愿者提交完成");
        return R.ok("任务完成提交成功，等待确认");
    }

    @Transactional
    public R<?> confirmTaskCompletion(Long taskId, Long elderId) {
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        if (!elderId.equals(task.getElderId())) {
            return R.fail("无权操作此任务");
        }
        if (!"PENDING_CONFIRM".equals(task.getStatus())) {
            return R.fail("任务状态不允许确认");
        }
        
        String oldStatus = task.getStatus();
        task.setStatus("COMPLETED");
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        
        createTaskTimeline(taskId, "CONFIRMED_COMPLETION", elderId, "elder", oldStatus, "COMPLETED", "老人确认完成");
        
        // 结算志愿时长（无偿任务）
        if ("FREE".equals(task.getCompensationType())) {
            accrueVolunteerHours(taskId);
        }
        
        // 结算佣金（有偿任务）
        if ("PAID".equals(task.getCompensationType())) {
            settleCommission(taskId);
        }
        
        return R.ok("任务确认完成");
    }

    @Transactional
    public R<?> cancelTask(Long taskId, String reason, Long operatorId) {
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        
        // 验证权限
        boolean hasPermission = false;
        if ("community".equals(task.getPublisherRole())) {
            hasPermission = true; // 社区可以取消任何任务
        } else {
            hasPermission = operatorId.equals(task.getPublisherId()) || operatorId.equals(task.getElderId());
        }
        
        if (!hasPermission) {
            return R.fail("无权取消此任务");
        }
        
        // 检查状态
        if ("GRABBED".equals(task.getStatus()) || "IN_PROGRESS".equals(task.getStatus())) {
            return R.fail("任务已被接单，无法取消");
        }
        
        String oldStatus = task.getStatus();
        task.setStatus("CANCELLED");
        task.setCancelReason(reason);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        
        createTaskTimeline(taskId, "TASK_CANCELLED", operatorId, userMapper.selectById(operatorId).getRole(), oldStatus, "CANCELLED", reason);
        return R.ok("任务已取消");
    }

    @Transactional
    public R<?> increaseCommission(Long taskId, BigDecimal newAmount, Long operatorId, String operatorRole, String reason) {
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        
        // 验证权限：只有发布人或授权用户可以加价
        boolean hasPermission = false;
        if ("community".equals(task.getPublisherRole())) {
            hasPermission = "community".equals(operatorRole);
        } else {
            hasPermission = operatorId.equals(task.getPublisherId()) || operatorId.equals(task.getElderId());
        }
        
        if (!hasPermission) {
            return R.fail("无权对此任务进行加价");
        }
        
        // 检查任务状态：只有待接单状态可以加价
        if (!"PUBLISHED".equals(task.getStatus())) {
            return R.fail("只有待接单状态的任务可以加价");
        }
        
        // 检查金额：必须大于当前金额
        if (newAmount.compareTo(task.getCommissionAmount()) <= 0) {
            return R.fail("新加价金额必须大于当前金额");
        }
        
        // 检查是否为有偿任务
        if ("FREE".equals(task.getCompensationType())) {
            return R.fail("无偿任务不能加价");
        }
        
        // 记录旧金额
        BigDecimal oldAmount = task.getCommissionAmount();
        BigDecimal adjustmentDelta = newAmount.subtract(oldAmount);
        
        // 更新任务金额
        task.setCommissionAmount(newAmount);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        
        // 记录加价历史
        TaskPriceAdjustmentHistory history = new TaskPriceAdjustmentHistory();
        history.setTaskId(taskId);
        history.setOldAmount(oldAmount);
        history.setNewAmount(newAmount);
        history.setAdjustmentDelta(adjustmentDelta);
        history.setOperatorId(operatorId);
        history.setOperatorRole(operatorRole);
        history.setAdjustmentTime(LocalDateTime.now());
        history.setReason(reason);
        priceAdjustmentMapper.insert(history);
        
        // 记录时间线
        createTaskTimeline(taskId, "COMMISSION_INCREASED", operatorId, operatorRole, task.getStatus(), task.getStatus(), 
            "加价：" + oldAmount + " → " + newAmount + (reason != null ? "，原因：" + reason : ""));
        
        return R.ok("任务加价成功");
    }

    @Transactional
    public R<?> accrueVolunteerHours(Long taskId) {
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        if (!"COMPLETED".equals(task.getStatus())) {
            return R.fail("任务未完成，无法结算时长");
        }
        
        // 计算服务时长
        int durationMinutes = 0;
        if (task.getCheckinAt() != null && task.getFinishAt() != null) {
            durationMinutes = (int) java.time.Duration.between(task.getCheckinAt(), task.getFinishAt()).toMinutes();
        }
        
        // 如果没有签到和完成时间，使用预计时长
        if (durationMinutes <= 0 && task.getExpectedDurationMinutes() != null) {
            durationMinutes = task.getExpectedDurationMinutes();
        }
        
        if (durationMinutes <= 0) {
            return R.fail("无法计算服务时长");
        }
        
        // 创建志愿时长流水
        VolunteerTimeLedger ledger = new VolunteerTimeLedger();
        ledger.setVolunteerId(task.getAssignedVolunteerId());
        ledger.setTaskId(taskId);
        ledger.setMinutes(durationMinutes);
        ledger.setMonthKey(task.getFinishAt().toLocalDate().toString().substring(0, 7));
        ledger.setTaskCategory(task.getCategory());
        ledger.setCreatedAt(LocalDateTime.now());
        
        timeLedgerMapper.insert(ledger);
        
        return R.ok("志愿时长结算成功");
    }

    @Transactional
    public R<?> settleCommission(Long taskId) {
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        if (!"COMPLETED".equals(task.getStatus())) {
            return R.fail("任务未完成，无法结算佣金");
        }
        if (!"PAID".equals(task.getCompensationType())) {
            return R.fail("此任务为无偿任务，无需结算佣金");
        }
        
        // 创建结算单逻辑
        // TODO: 实现结算单创建
        
        return R.ok("佣金结算成功");
    }

    // ──── 超时监管 ────
    @Transactional
    public R<?> scanTimeoutTasks() {
        LocalDateTime now = LocalDateTime.now();
        
        // 查找超过最晚完成时间且未完成的任务
        List<VolunteerTask> timeoutTasks = taskMapper.selectList(new LambdaQueryWrapper<VolunteerTask>()
                .lt(VolunteerTask::getLatestFinishAt, now)
                .notIn(VolunteerTask::getStatus, Arrays.asList("COMPLETED", "CANCELLED", "TIMEOUT_CLOSED")));
        
        int closedCount = 0;
        for (VolunteerTask task : timeoutTasks) {
            String oldStatus = task.getStatus();
            task.setStatus("TIMEOUT_CLOSED");
            task.setCancelReason("任务超时未完成");
            task.setUpdatedAt(now);
            taskMapper.updateById(task);
            
            createTaskTimeline(task.getId(), "TASK_TIMEOUT", null, "system", oldStatus, "TIMEOUT_CLOSED", "任务超时自动关闭");
            closedCount++;
        }
        
        // 查找超过抢单截止时间且未被抢单的任务
        List<VolunteerTask> expiredGrabTasks = taskMapper.selectList(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getStatus, "PUBLISHED")
                .eq(VolunteerTask::getDispatchMode, "OPEN_GRAB")
                .lt(VolunteerTask::getGrabDeadline, now));
        
        int expiredCount = 0;
        for (VolunteerTask task : expiredGrabTasks) {
            String oldStatus = task.getStatus();
            task.setStatus("CANCELLED");
            task.setCancelReason("抢单超时无人接单");
            task.setUpdatedAt(now);
            taskMapper.updateById(task);
            
            createTaskTimeline(task.getId(), "GRAB_EXPIRED", null, "system", oldStatus, "CANCELLED", "抢单超时自动关闭");
            expiredCount++;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("timeoutClosed", closedCount);
        result.put("grabExpired", expiredCount);
        return R.ok(result);
    }

    // ──── 辅助方法 ────
    private void createTaskTimeline(Long taskId, String eventType, Long operatorId, String operatorRole, String statusBefore, String statusAfter, String remark) {
        TaskTimeline timeline = new TaskTimeline();
        timeline.setTaskId(taskId);
        timeline.setEventType(eventType);
        timeline.setOperatorId(operatorId);
        timeline.setOperatorRole(operatorRole);
        timeline.setEventTime(LocalDateTime.now());
        timeline.setStatusBefore(statusBefore);
        timeline.setStatusAfter(statusAfter);
        timeline.setRemark(remark);
        timeline.setCreatedAt(LocalDateTime.now());
        
        taskTimelineMapper.insert(timeline);
    }

    private void createTaskGrabAttempt(Long taskId, Long volunteerId, String result, String reason) {
        TaskGrabAttempt attempt = new TaskGrabAttempt();
        attempt.setTaskId(taskId);
        attempt.setVolunteerId(volunteerId);
        attempt.setGrabTime(LocalDateTime.now());
        attempt.setResult(result);
        attempt.setReason(reason);
        attempt.setCreatedAt(LocalDateTime.now());
        
        taskGrabAttemptMapper.insert(attempt);

        VolunteerTaskGrabLog grabLog = new VolunteerTaskGrabLog();
        grabLog.setTaskId(taskId);
        grabLog.setVolunteerId(volunteerId);
        grabLog.setGrabTime(attempt.getGrabTime());
        grabLog.setStatus(result);
        grabLog.setReason(reason);
        volunteerTaskGrabLogMapper.insert(grabLog);
    }

    // ──── 长者管理 ────
    public R<?> listElders() {
        return R.ok(userMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "elder")
                .eq(SysUser::getStatus, 1)));
    }

    // ──── 数据统计 ────
    public R<?> dashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("elderCount", userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, "elder")));
        stats.put("familyCount", userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, "family")));
        stats.put("volunteerCount", userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, "volunteer")));
        stats.put("communityCount", userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, "community")));
        stats.put("todayAlerts", 0); // simplified
        stats.put("todayServices", 0);
        return R.ok(stats);
    }

    // ──── 社区管理 ────
    public R<?> listCommunities() {
        return R.ok(communityMapper.selectList(null));
    }

    public R<?> createCommunity(Community community) {
        communityMapper.insert(community);
        return R.ok(community);
    }

    // ──── 投诉管理 ────
    @Transactional
    public R<?> createComplaint(Long elderId, Long taskId, String complaintType, String content, String proofUrl) {
        // 验证任务是否存在且已完成
        VolunteerTask task = taskMapper.selectById(taskId);
        if (task == null) return R.fail("任务不存在");
        if (!"COMPLETED".equals(task.getStatus())) {
            return R.fail("只能对已完成的任务发起投诉");
        }
        if (!elderId.equals(task.getElderId())) {
            return R.fail("无权对此任务发起投诉");
        }
        
        TaskComplaint complaint = new TaskComplaint();
        complaint.setTaskId(taskId);
        complaint.setElderId(elderId);
        complaint.setVolunteerId(task.getAssignedVolunteerId());
        complaint.setComplaintType(complaintType);
        complaint.setContent(content);
        complaint.setProof(proofUrl);
        complaint.setStatus("pending");
        complaint.setCreatedAt(LocalDateTime.now());
        
        complaintMapper.insert(complaint);
        return R.ok("投诉发起成功");
    }

    public R<?> listComplaints(String status) {
        LambdaQueryWrapper<TaskComplaint> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(TaskComplaint::getStatus, status);
        }
        wrapper.orderByDesc(TaskComplaint::getCreatedAt);
        
        List<TaskComplaint> complaints = complaintMapper.selectList(wrapper);
        // 补充投诉相关信息
        for (TaskComplaint complaint : complaints) {
            // 获取任务信息
            VolunteerTask task = taskMapper.selectById(complaint.getTaskId());
            if (task != null) {
                complaint.setTaskTitle(task.getTitle());
            }
            // 获取老人信息
            SysUser elder = userMapper.selectById(complaint.getElderId());
            if (elder != null) {
                complaint.setElderName(elder.getName());
            }
            // 获取志愿者信息
            SysUser volunteer = userMapper.selectById(complaint.getVolunteerId());
            if (volunteer != null) {
                complaint.setVolunteerName(volunteer.getName());
            }
            // 获取处理人信息
            if (complaint.getHandledBy() != null) {
                SysUser handler = userMapper.selectById(complaint.getHandledBy());
                if (handler != null) {
                    complaint.setHandlerName(handler.getName());
                }
            }
        }
        
        return R.ok(complaints);
    }

    public R<?> getComplaintDetail(Long complaintId) {
        TaskComplaint complaint = complaintMapper.selectById(complaintId);
        if (complaint == null) return R.fail("投诉不存在");
        
        // 补充详细信息
        VolunteerTask task = taskMapper.selectById(complaint.getTaskId());
        if (task != null) {
            complaint.setTaskTitle(task.getTitle());
            complaint.setServiceAddress(task.getServiceAddress());
            complaint.setServiceStartTime(task.getServiceStartTime());
        }
        
        SysUser elder = userMapper.selectById(complaint.getElderId());
        if (elder != null) {
            complaint.setElderName(elder.getName());
            complaint.setElderPhone(elder.getPhone());
        }
        
        SysUser volunteer = userMapper.selectById(complaint.getVolunteerId());
        if (volunteer != null) {
            complaint.setVolunteerName(volunteer.getName());
            complaint.setVolunteerPhone(volunteer.getPhone());
        }
        
        return R.ok(complaint);
    }

    @Transactional
    public R<?> handleComplaint(Long complaintId, String result, String handleOpinion, Long handledBy) {
        TaskComplaint complaint = complaintMapper.selectById(complaintId);
        if (complaint == null) return R.fail("投诉不存在");
        
        complaint.setStatus("resolved");
        complaint.setResult(result);
        complaint.setHandleOpinion(handleOpinion);
        complaint.setHandledBy(handledBy);
        complaint.setHandledAt(LocalDateTime.now());
        
        complaintMapper.updateById(complaint);
        
        // 如果投诉成立，处理志愿者评分和派单权重
        if ("established".equals(result)) {
            handleVolunteerPenalty(complaint.getVolunteerId(), complaint.getComplaintType());
        }
        
        return R.ok("投诉处理完成");
    }

    @Transactional
    public R<?> volunteerAppeal(Long complaintId, String appealContent, String appealProof) {
        TaskComplaint complaint = complaintMapper.selectById(complaintId);
        if (complaint == null) return R.fail("投诉不存在");
        if (!"resolved".equals(complaint.getStatus())) {
            return R.fail("只能对已处理的投诉进行申诉");
        }
        
        // 这里可以记录申诉信息，简化处理
        // 实际项目中可能需要创建专门的申诉表
        
        return R.ok("申诉提交成功，等待社区复核");
    }

    private void handleVolunteerPenalty(Long volunteerId, String complaintType) {
        // 获取志愿者信息
        SysUser volunteer = userMapper.selectById(volunteerId);
        if (volunteer == null) return;
        
        // 根据投诉类型进行处罚
        switch (complaintType) {
            case "态度差":
                // 评分 -1，派单权重 -10%
                break;
            case "迟到":
                // 需要检查迟到时间来决定处罚程度
                break;
            case "未完成":
                // 评分 -2，派单权重 -20%
                break;
            case "违规":
                // 评分 -3，暂停派单权限7天
                break;
        }
        
        // 实际项目中需要更新志愿者的评分和派单权重
    }

    // ──── 地址访问管理 ────
    @Transactional
    public R<?> createAddressToken(Long elderId, Long viewerId, String viewerRole, String accessReason, Integer durationMinutes) {
        // 验证老人是否存在
        SysUser elder = userMapper.selectById(elderId);
        if (elder == null) return R.fail("老人不存在");
        
        // 创建访问令牌
        String token = UUID.randomUUID().toString();
        AddressAccessToken accessToken = new AddressAccessToken();
        accessToken.setElderId(elderId);
        accessToken.setViewerId(viewerId);
        accessToken.setViewerRole(viewerRole);
        accessToken.setToken(token);
        accessToken.setAccessReason(accessReason);
        accessToken.setValidDuration(durationMinutes);
        accessToken.setCreatedAt(LocalDateTime.now());
        accessToken.setExpiresAt(LocalDateTime.now().plusMinutes(durationMinutes));
        
        addressTokenMapper.insert(accessToken);
        
        // 记录访问日志
        AddressAccessLog log = new AddressAccessLog();
        log.setTokenId(accessToken.getId());
        log.setElderId(elderId);
        log.setViewerId(viewerId);
        log.setViewerRole(viewerRole);
        log.setViewTime(LocalDateTime.now());
        log.setViewResult("success");
        log.setExpireTime(accessToken.getExpiresAt());
        log.setCreatedAt(LocalDateTime.now());
        addressLogMapper.insert(log);
        
        return R.ok(accessToken);
    }

    public R<?> verifyAddressToken(String token) {
        AddressAccessToken accessToken = addressTokenMapper.selectOne(new LambdaQueryWrapper<AddressAccessToken>()
                .eq(AddressAccessToken::getToken, token));
        
        if (accessToken == null) {
            return R.fail("访问令牌不存在");
        }
        
        if (LocalDateTime.now().isAfter(accessToken.getExpiresAt())) {
            return R.fail("访问令牌已过期");
        }
        
        return R.ok(accessToken);
    }

    @Transactional
    public R<?> revokeAddressToken(Long tokenId, Long operatorId) {
        AddressAccessToken accessToken = addressTokenMapper.selectById(tokenId);
        if (accessToken == null) return R.fail("访问令牌不存在");
        accessToken.setExpiresAt(LocalDateTime.now());
        addressTokenMapper.updateById(accessToken);

        AddressAccessLog log = new AddressAccessLog();
        log.setTokenId(tokenId);
        log.setElderId(accessToken.getElderId());
        log.setViewerId(operatorId);
        log.setViewerRole("operator");
        log.setViewTime(LocalDateTime.now());
        log.setViewResult("revoked");
        log.setExpireTime(accessToken.getExpiresAt());
        log.setCreatedAt(LocalDateTime.now());
        addressLogMapper.insert(log);
        return R.ok();
    }

    public R<?> listActiveAddressTokens(Long elderId, Long viewerId) {
        return R.ok(addressTokenMapper.selectList(new LambdaQueryWrapper<AddressAccessToken>()
                .eq(elderId != null, AddressAccessToken::getElderId, elderId)
                .eq(viewerId != null, AddressAccessToken::getViewerId, viewerId)
                .gt(AddressAccessToken::getExpiresAt, LocalDateTime.now())
                .orderByDesc(AddressAccessToken::getCreatedAt)
                .last("LIMIT 200")));
    }

    public R<?> listAddressAccessLogs(Long elderId, Long viewerId) {
        LambdaQueryWrapper<AddressAccessLog> wrapper = new LambdaQueryWrapper<>();
        if (elderId != null) {
            wrapper.eq(AddressAccessLog::getElderId, elderId);
        }
        if (viewerId != null) {
            wrapper.eq(AddressAccessLog::getViewerId, viewerId);
        }
        wrapper.orderByDesc(AddressAccessLog::getCreatedAt);

        List<AddressAccessLog> logs = addressLogMapper.selectList(wrapper);
        for (AddressAccessLog log : logs) {
            SysUser viewer = userMapper.selectById(log.getViewerId());
            if (viewer != null) {
                log.setViewerName(viewer.getName());
            }
            SysUser elder = userMapper.selectById(log.getElderId());
            if (elder != null) {
                log.setElderName(elder.getName());
            }
        }

        return R.ok(logs);
    }

    public R<?> addressAccessStats(Long elderId, Long viewerId) {
        long activeTokenCount = addressTokenMapper.selectCount(new LambdaQueryWrapper<AddressAccessToken>()
                .eq(elderId != null, AddressAccessToken::getElderId, elderId)
                .eq(viewerId != null, AddressAccessToken::getViewerId, viewerId)
                .gt(AddressAccessToken::getExpiresAt, LocalDateTime.now()));
        long totalTokenCount = addressTokenMapper.selectCount(new LambdaQueryWrapper<AddressAccessToken>()
                .eq(elderId != null, AddressAccessToken::getElderId, elderId)
                .eq(viewerId != null, AddressAccessToken::getViewerId, viewerId));
        long totalLogCount = addressLogMapper.selectCount(new LambdaQueryWrapper<AddressAccessLog>()
                .eq(elderId != null, AddressAccessLog::getElderId, elderId)
                .eq(viewerId != null, AddressAccessLog::getViewerId, viewerId));
        long revokedCount = addressLogMapper.selectCount(new LambdaQueryWrapper<AddressAccessLog>()
                .eq(elderId != null, AddressAccessLog::getElderId, elderId)
                .eq(viewerId != null, AddressAccessLog::getViewerId, viewerId)
                .eq(AddressAccessLog::getViewResult, "revoked"));
        Map<String, Object> result = new HashMap<>();
        result.put("activeTokenCount", activeTokenCount);
        result.put("totalTokenCount", totalTokenCount);
        result.put("totalLogCount", totalLogCount);
        result.put("revokedCount", revokedCount);
        return R.ok(result);
    }

    public R<?> getUserAddressWithPrivacy(Long elderId, Long viewerId, String viewerRole) {
        SysUser elder = userMapper.selectById(elderId);
        if (elder == null) return R.fail("老人不存在");
        
        Map<String, Object> result = new HashMap<>();
        
        // 检查是否有权限查看完整地址
        boolean canViewFullAddress = false;
        
        // 检查是否有有效的访问令牌
        AddressAccessToken validToken = addressTokenMapper.selectOne(new LambdaQueryWrapper<AddressAccessToken>()
                .eq(AddressAccessToken::getElderId, elderId)
                .eq(AddressAccessToken::getViewerId, viewerId)
                .gt(AddressAccessToken::getExpiresAt, LocalDateTime.now()));
        
        if (validToken != null) {
            canViewFullAddress = true;
        }
        
        if (canViewFullAddress) {
            // 返回完整地址
            result.put("fullAddress", elder.getCommunityName() + elder.getBuilding() + elder.getUnit() + elder.getRoom());
            result.put("building", elder.getBuilding());
            result.put("unit", elder.getUnit());
            result.put("room", elder.getRoom());
            result.put("canViewFull", true);
            result.put("expireTime", validToken.getExpiresAt());
        } else {
            // 返回脱敏地址
            result.put("maskedAddress", elder.getCommunityName() + (elder.getBuilding() != null ? elder.getBuilding() : ""));
            result.put("building", elder.getBuilding());
            result.put("unit", "****");
            result.put("room", "****");
            result.put("canViewFull", false);
        }
        
        return R.ok(result);
    }

    // ──── 志愿者服务日志 ────
    public R<?> createServiceLog(Long volunteerId, Long taskId, LocalDateTime startTime, LocalDateTime endTime) {
        VolunteerServiceLog log = new VolunteerServiceLog();
        log.setVolunteerId(volunteerId);
        log.setTaskId(taskId);
        log.setStartTime(startTime);
        log.setEndTime(endTime);
        log.setDurationMinutes((int) (java.time.Duration.between(startTime, endTime).toMinutes()));
        serviceLogMapper.insert(log);
        return R.ok();
    }

    public R<?> getVolunteerMonthlyStats(Long volunteerId) {
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        List<VolunteerServiceLog> logs = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                .eq(VolunteerServiceLog::getVolunteerId, volunteerId)
                .ge(VolunteerServiceLog::getCreatedAt, startOfMonth));
        
        int totalMinutes = logs.stream().mapToInt(VolunteerServiceLog::getDurationMinutes).sum();
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalHours", totalMinutes / 60.0);
        stats.put("totalMinutes", totalMinutes);
        
        return R.ok(stats);
    }

    public R<?> getStatistics(LocalDateTime start, LocalDateTime end, Long volunteerId, String serviceType) {
        LambdaQueryWrapper<VolunteerServiceLog> wrapper = new LambdaQueryWrapper<>();
        if (start != null) wrapper.ge(VolunteerServiceLog::getCreatedAt, start);
        if (end != null) wrapper.le(VolunteerServiceLog::getCreatedAt, end);
        if (volunteerId != null) wrapper.eq(VolunteerServiceLog::getVolunteerId, volunteerId);
        
        List<VolunteerServiceLog> logs = serviceLogMapper.selectList(wrapper);
        
        // 计算总时长和总次数
        int totalMinutes = logs.stream().mapToInt(VolunteerServiceLog::getDurationMinutes).sum();
        int totalCount = logs.size();
        
        // 获取参与的志愿者人数
        Set<Long> volunteerIds = logs.stream().map(VolunteerServiceLog::getVolunteerId).collect(Collectors.toSet());
        int volunteerCount = volunteerIds.size();
        
        // 计算平均时长
        double avgMinutes = totalCount > 0 ? (double) totalMinutes / totalCount : 0;
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalHours", totalMinutes / 60.0);
        result.put("totalMinutes", totalMinutes);
        result.put("totalCount", totalCount);
        result.put("volunteerCount", volunteerCount);
        result.put("avgMinutes", avgMinutes);
        result.put("logs", logs);
        
        return R.ok(result);
    }

    public R<?> getVolunteerStatistics(Long volunteerId) {
        // 近30天统计
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<VolunteerServiceLog> recentLogs = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                .eq(VolunteerServiceLog::getVolunteerId, volunteerId)
                .ge(VolunteerServiceLog::getCreatedAt, thirtyDaysAgo));
        
        // 本月统计
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        List<VolunteerServiceLog> monthLogs = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                .eq(VolunteerServiceLog::getVolunteerId, volunteerId)
                .ge(VolunteerServiceLog::getCreatedAt, startOfMonth));
        
        int recentMinutes = recentLogs.stream().mapToInt(VolunteerServiceLog::getDurationMinutes).sum();
        int monthMinutes = monthLogs.stream().mapToInt(VolunteerServiceLog::getDurationMinutes).sum();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("recent30DaysHours", recentMinutes / 60.0);
        stats.put("monthHours", monthMinutes / 60.0);
        stats.put("recentLogs", recentLogs);
        stats.put("monthLogs", monthLogs);
        
        return R.ok(stats);
    }

    public R<?> getTrendStatistics(String type, LocalDateTime start, LocalDateTime end) {
        List<VolunteerServiceLog> logs = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                .ge(start != null, VolunteerServiceLog::getCreatedAt, start)
                .le(end != null, VolunteerServiceLog::getCreatedAt, end));
        
        Map<String, Object> result = new HashMap<>();
        
        if ("day".equals(type)) {
            // 日趋势
            Map<String, Integer> dailyStats = new TreeMap<>();
            for (VolunteerServiceLog log : logs) {
                String dateKey = log.getCreatedAt().toLocalDate().toString();
                dailyStats.put(dateKey, dailyStats.getOrDefault(dateKey, 0) + log.getDurationMinutes());
            }
            result.put("dates", dailyStats.keySet());
            result.put("minutes", dailyStats.values());
        } else if ("week".equals(type)) {
            // 周趋势
            Map<String, Integer> weeklyStats = new TreeMap<>();
            for (VolunteerServiceLog log : logs) {
                LocalDate date = log.getCreatedAt().toLocalDate();
                String weekKey = date.getYear() + "-W" + (date.getDayOfYear() / 7 + 1);
                weeklyStats.put(weekKey, weeklyStats.getOrDefault(weekKey, 0) + log.getDurationMinutes());
            }
            result.put("weeks", weeklyStats.keySet());
            result.put("minutes", weeklyStats.values());
        } else if ("month".equals(type)) {
            // 月趋势
            Map<String, Integer> monthlyStats = new TreeMap<>();
            for (VolunteerServiceLog log : logs) {
                String monthKey = log.getCreatedAt().toLocalDate().toString().substring(0, 7);
                monthlyStats.put(monthKey, monthlyStats.getOrDefault(monthKey, 0) + log.getDurationMinutes());
            }
            result.put("months", monthlyStats.keySet());
            result.put("minutes", monthlyStats.values());
        }
        
        return R.ok(result);
    }

    public R<?> getMonthlyServiceStats() {
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        List<VolunteerServiceLog> logs = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                .ge(VolunteerServiceLog::getCreatedAt, startOfMonth));
        
        int totalMinutes = logs.stream().mapToInt(VolunteerServiceLog::getDurationMinutes).sum();
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalHours", totalMinutes / 60.0);
        stats.put("totalMinutes", totalMinutes);
        stats.put("totalTasks", logs.size());
        return R.ok(stats);
    }

    // ──── 绩效考核管理 ────
    @Transactional
    public R<?> createAssessmentPeriod(VolunteerAssessmentPeriod period) {
        // 验证周期编码唯一性
        VolunteerAssessmentPeriod existing = assessmentPeriodMapper.selectOne(
            new LambdaQueryWrapper<VolunteerAssessmentPeriod>()
                .eq(VolunteerAssessmentPeriod::getPeriodCode, period.getPeriodCode())
        );
        if (existing != null) {
            return R.fail("考核周期编码已存在");
        }
        
        period.setCreatedAt(LocalDateTime.now());
        period.setUpdatedAt(LocalDateTime.now());
        assessmentPeriodMapper.insert(period);
        return R.ok(period);
    }

    public R<?> listAssessmentPeriods() {
        List<VolunteerAssessmentPeriod> periods = assessmentPeriodMapper.selectList(
            new LambdaQueryWrapper<VolunteerAssessmentPeriod>()
                .orderByDesc(VolunteerAssessmentPeriod::getCreatedAt)
        );
        return R.ok(periods);
    }

    public R<?> getAssessmentPeriod(Long id) {
        VolunteerAssessmentPeriod period = assessmentPeriodMapper.selectById(id);
        if (period == null) {
            return R.fail("考核周期不存在");
        }
        return R.ok(period);
    }

    @Transactional
    public R<?> updateAssessmentPeriod(Long id, VolunteerAssessmentPeriod updatedPeriod) {
        VolunteerAssessmentPeriod period = assessmentPeriodMapper.selectById(id);
        if (period == null) {
            return R.fail("考核周期不存在");
        }
        
        // 如果要修改周期编码，需要验证唯一性
        if (!period.getPeriodCode().equals(updatedPeriod.getPeriodCode())) {
            VolunteerAssessmentPeriod existing = assessmentPeriodMapper.selectOne(
                new LambdaQueryWrapper<VolunteerAssessmentPeriod>()
                    .eq(VolunteerAssessmentPeriod::getPeriodCode, updatedPeriod.getPeriodCode())
                    .ne(VolunteerAssessmentPeriod::getId, id)
            );
            if (existing != null) {
                return R.fail("考核周期编码已存在");
            }
        }
        
        updatedPeriod.setId(id);
        updatedPeriod.setUpdatedAt(LocalDateTime.now());
        assessmentPeriodMapper.updateById(updatedPeriod);
        return R.ok(updatedPeriod);
    }

    @Transactional
    public R<?> submitVolunteerScore(Long volunteerId, Long periodId, Map<String, Object> dimensions, String remark, Long graderId) {
        // 验证志愿者是否存在
        SysUser volunteer = userMapper.selectById(volunteerId);
        if (volunteer == null || !"volunteer".equals(volunteer.getRole())) {
            return R.fail("志愿者不存在");
        }
        
        // 验证考核周期是否存在
        VolunteerAssessmentPeriod period = assessmentPeriodMapper.selectById(periodId);
        if (period == null) {
            return R.fail("考核周期不存在");
        }
        
        // 计算总分
        int scoreTotal = dimensions.entrySet().stream()
            .mapToInt(entry -> {
                Object value = entry.getValue();
                return value instanceof Number ? ((Number) value).intValue() : 0;
            })
            .sum();
        
        // 检查是否已存在评分记录
        VolunteerAssessment existing = assessmentMapper.selectOne(
            new LambdaQueryWrapper<VolunteerAssessment>()
                .eq(VolunteerAssessment::getVolunteerId, volunteerId)
                .eq(VolunteerAssessment::getPeriodId, periodId)
        );
        
        VolunteerAssessment assessment;
        if (existing != null) {
            // 更新现有记录
            assessment = existing;
            assessment.setScoreTotal(scoreTotal);
            assessment.setDimensionsJson(dimensions.toString());
            assessment.setGraderId(graderId);
            assessment.setRemark(remark);
            assessment.setUpdatedAt(LocalDateTime.now());
            assessmentMapper.updateById(assessment);
        } else {
            // 创建新记录
            assessment = new VolunteerAssessment();
            assessment.setVolunteerId(volunteerId);
            assessment.setPeriodId(periodId);
            assessment.setScoreTotal(scoreTotal);
            assessment.setDimensionsJson(dimensions.toString());
            assessment.setGraderId(graderId);
            assessment.setRemark(remark);
            assessment.setCreatedAt(LocalDateTime.now());
            assessment.setUpdatedAt(LocalDateTime.now());
            assessmentMapper.insert(assessment);
        }
        
        return R.ok(assessment);
    }

    public R<?> getVolunteerAssessment(Long volunteerId, Long periodId) {
        VolunteerAssessment assessment = assessmentMapper.selectOne(
            new LambdaQueryWrapper<VolunteerAssessment>()
                .eq(VolunteerAssessment::getVolunteerId, volunteerId)
                .eq(VolunteerAssessment::getPeriodId, periodId)
        );
        if (assessment == null) {
            return R.fail("考核记录不存在");
        }
        return R.ok(assessment);
    }

    public R<?> listVolunteerAssessments(Long periodId) {
        List<VolunteerAssessment> assessments = assessmentMapper.selectList(
            new LambdaQueryWrapper<VolunteerAssessment>()
                .eq(periodId != null, VolunteerAssessment::getPeriodId, periodId)
                .orderByDesc(VolunteerAssessment::getCreatedAt)
        );
        
        // 补充志愿者信息
        for (VolunteerAssessment assessment : assessments) {
            SysUser volunteer = userMapper.selectById(assessment.getVolunteerId());
            if (volunteer != null) {
                Map<String, Object> volunteerInfo = new HashMap<>();
                volunteerInfo.put("id", volunteer.getId());
                volunteerInfo.put("name", volunteer.getName());
                volunteerInfo.put("phone", volunteer.getPhone());
                assessment.setVolunteerInfo(volunteerInfo);
            }
            
            // 补充评分人信息
            if (assessment.getGraderId() != null) {
                SysUser grader = userMapper.selectById(assessment.getGraderId());
                if (grader != null) {
                    Map<String, Object> graderInfo = new HashMap<>();
                    graderInfo.put("id", grader.getId());
                    graderInfo.put("name", grader.getName());
                    assessment.setGraderInfo(graderInfo);
                }
            }
            
            // 补充考核周期信息
            VolunteerAssessmentPeriod period = assessmentPeriodMapper.selectById(assessment.getPeriodId());
            if (period != null) {
                Map<String, Object> periodInfo = new HashMap<>();
                periodInfo.put("id", period.getId());
                periodInfo.put("periodName", period.getPeriodName());
                periodInfo.put("periodCode", period.getPeriodCode());
                assessment.setPeriodInfo(periodInfo);
            }
        }
        
        return R.ok(assessments);
    }

    @Transactional
    public R<?> archiveAssessment(Long assessmentId) {
        VolunteerAssessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            return R.fail("考核记录不存在");
        }
        
        assessment.setArchivedAt(LocalDateTime.now());
        assessment.setUpdatedAt(LocalDateTime.now());
        assessmentMapper.updateById(assessment);
        return R.ok("考核记录已归档");
    }

    public R<?> getLeaderboard(String metric, LocalDateTime start, LocalDateTime end) {
        List<Map<String, Object>> leaderboard = new ArrayList<>();
        
        if ("hours".equals(metric)) {
            // 按服务时长排名
            List<VolunteerServiceLog> logs = serviceLogMapper.selectList(
                new LambdaQueryWrapper<VolunteerServiceLog>()
                    .ge(start != null, VolunteerServiceLog::getCreatedAt, start)
                    .le(end != null, VolunteerServiceLog::getCreatedAt, end)
            );
            
            Map<Long, Integer> volunteerHours = new HashMap<>();
            for (VolunteerServiceLog log : logs) {
                volunteerHours.put(log.getVolunteerId(), 
                    volunteerHours.getOrDefault(log.getVolunteerId(), 0) + log.getDurationMinutes());
            }
            
            // 转换为小时并排序
            volunteerHours.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .forEach(entry -> {
                    SysUser volunteer = userMapper.selectById(entry.getKey());
                    if (volunteer != null) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("volunteerId", volunteer.getId());
                        item.put("volunteerName", volunteer.getName());
                        item.put("hours", entry.getValue() / 60.0);
                        item.put("minutes", entry.getValue());
                        leaderboard.add(item);
                    }
                });
        } else if ("completed_tasks".equals(metric)) {
            // 按完成任务数排名
            List<VolunteerTask> completedTasks = taskMapper.selectList(
                new LambdaQueryWrapper<VolunteerTask>()
                    .eq(VolunteerTask::getStatus, "COMPLETED")
                    .ge(start != null, VolunteerTask::getFinishAt, start)
                    .le(end != null, VolunteerTask::getFinishAt, end)
            );
            
            Map<Long, Integer> taskCounts = new HashMap<>();
            for (VolunteerTask task : completedTasks) {
                if (task.getAssignedVolunteerId() != null) {
                    taskCounts.put(task.getAssignedVolunteerId(), 
                        taskCounts.getOrDefault(task.getAssignedVolunteerId(), 0) + 1);
                }
            }
            
            // 排序
            taskCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .forEach(entry -> {
                    SysUser volunteer = userMapper.selectById(entry.getKey());
                    if (volunteer != null) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("volunteerId", volunteer.getId());
                        item.put("volunteerName", volunteer.getName());
                        item.put("completedTasks", entry.getValue());
                        leaderboard.add(item);
                    }
                });
        } else if ("avg_rating".equals(metric)) {
            // 按平均评分排名（需要有评分表支持）
            // 这里简化处理，返回空列表
            return R.ok(leaderboard);
        }
        
        return R.ok(leaderboard);
    }
}
