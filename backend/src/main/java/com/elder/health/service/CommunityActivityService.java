package com.elder.health.service;

import com.elder.health.dto.activity.*;
import com.elder.health.entity.*;
import com.elder.health.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommunityActivityService {

    private final CommunityActivityMapper activityMapper;
    private final ActivityParticipantMapper participantMapper;
    private final ActivityContactLogMapper contactLogMapper;
    private final ActivityCheckinLogMapper checkinLogMapper;
    private final SysUserMapper userMapper;

    @Transactional
    public Long createActivity(CreateActivityCmd cmd) {
        CommunityActivity activity = new CommunityActivity();
        activity.setTitle(cmd.getTitle());
        activity.setCategory(cmd.getCategory());
        activity.setContent(cmd.getContent());
        activity.setStartTime(cmd.getStartTime());
        activity.setEndTime(cmd.getEndTime());
        activity.setLocation(cmd.getLocation());
        activity.setCommunityId(cmd.getCommunityId());
        activity.setCapacity(cmd.getCapacity());
        activity.setLateThresholdMinutes(cmd.getLateThresholdMinutes());
        activity.setStatus("DRAFT");
        activity.setCreatedBy(cmd.getCreatedBy());
        activity.setCreatedAt(LocalDateTime.now());
        activity.setUpdatedAt(LocalDateTime.now());
        activityMapper.insert(activity);
        return activity.getId();
    }

    @Transactional
    public void publishActivity(Long activityId, Long operatorId) {
        CommunityActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }
        activity.setStatus("PUBLISHED");
        activity.setUpdatedAt(LocalDateTime.now());
        activityMapper.updateById(activity);
    }

    @Transactional
    public void cancelActivity(Long activityId, String reason, Long operatorId) {
        CommunityActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }
        activity.setStatus("CANCELLED");
        activity.setUpdatedAt(LocalDateTime.now());
        activityMapper.updateById(activity);
    }

    public IPage<ActivityDTO> listActivities(ActivityQuery query) {
        Page<CommunityActivity> page = new Page<>(query.getPageNo(), query.getPageSize());
        LambdaQueryWrapper<CommunityActivity> wrapper = new LambdaQueryWrapper<>();
        
        if (query.getCategory() != null) {
            wrapper.eq(CommunityActivity::getCategory, query.getCategory());
        }
        if (query.getStatus() != null) {
            wrapper.eq(CommunityActivity::getStatus, query.getStatus());
        }
        if (query.getStartTime() != null) {
            wrapper.ge(CommunityActivity::getStartTime, query.getStartTime());
        }
        if (query.getEndTime() != null) {
            wrapper.le(CommunityActivity::getEndTime, query.getEndTime());
        }
        if (query.getCommunityId() != null) {
            wrapper.eq(CommunityActivity::getCommunityId, query.getCommunityId());
        }
        
        wrapper.orderByDesc(CommunityActivity::getCreatedAt);
        
        IPage<CommunityActivity> result = activityMapper.selectPage(page, wrapper);
        
        return result.convert(activity -> {
            ActivityDTO dto = new ActivityDTO();
            dto.setId(activity.getId());
            dto.setTitle(activity.getTitle());
            dto.setCategory(activity.getCategory());
            dto.setContent(activity.getContent());
            dto.setStartTime(activity.getStartTime());
            dto.setEndTime(activity.getEndTime());
            dto.setLocation(activity.getLocation());
            dto.setCommunityId(activity.getCommunityId());
            dto.setCapacity(activity.getCapacity());
            dto.setStatus(activity.getStatus());
            dto.setCreatedAt(activity.getCreatedAt());
            
            // 查询已报名人数
            Long registeredCount = participantMapper.selectCount(new LambdaQueryWrapper<ActivityParticipant>()
                    .eq(ActivityParticipant::getActivityId, activity.getId())
                    .eq(ActivityParticipant::getAttendanceStatus, "REGISTERED"));
            dto.setRegisteredCount(registeredCount.intValue());
            
            return dto;
        });
    }

    public List<ParticipantDTO> listParticipants(Long activityId, AttendanceFilter filter) {
        LambdaQueryWrapper<ActivityParticipant> wrapper = new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId);
        
        if (filter != null && filter != AttendanceFilter.ALL) {
            wrapper.eq(ActivityParticipant::getAttendanceStatus, filter.name());
        }
        
        List<ActivityParticipant> participants = participantMapper.selectList(wrapper);
        
        return participants.stream().map(p -> {
            ParticipantDTO dto = new ParticipantDTO();
            dto.setId(p.getId());
            dto.setActivityId(p.getActivityId());
            dto.setElderId(p.getElderId());
            
            SysUser elder = userMapper.selectById(p.getElderId());
            if (elder != null) {
                dto.setElderName(elder.getName());
                dto.setElderPhone(elder.getPhone());
            }
            
            dto.setFamilyId(p.getFamilyId());
            if (p.getFamilyId() != null) {
                SysUser family = userMapper.selectById(p.getFamilyId());
                if (family != null) {
                    dto.setFamilyName(family.getName());
                    dto.setFamilyPhone(family.getPhone());
                }
            }
            
            dto.setRegisterSource(p.getRegisterSource());
            dto.setAttendanceStatus(p.getAttendanceStatus());
            dto.setCheckinTime(p.getCheckinTime());
            dto.setLastContactResult(p.getLastContactResult());
            dto.setLastContactAt(p.getLastContactAt());
            dto.setRegisteredAt(p.getCreatedAt());
            
            return dto;
        }).toList();
    }

    @Transactional
    public void refreshAttendanceStatus(Long activityId) {
        CommunityActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // 更新迟到状态
        participantMapper.update(null, new LambdaUpdateWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getAttendanceStatus, "CHECKED_IN")
                .gt(ActivityParticipant::getCheckinTime, activity.getStartTime().plusMinutes(activity.getLateThresholdMinutes()))
                .set(ActivityParticipant::getAttendanceStatus, "LATE"));
        
        // 更新未到状态（活动开始一段时间后仍未签到）
        participantMapper.update(null, new LambdaUpdateWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getAttendanceStatus, "REGISTERED")
                .lt(ActivityParticipant::getCreatedAt, now.minusMinutes(30)) // 活动开始30分钟后未签到
                .set(ActivityParticipant::getAttendanceStatus, "ABSENT"));
    }

    public AttendanceSummaryDTO getAttendanceSummary(Long activityId) {
        AttendanceSummaryDTO summary = new AttendanceSummaryDTO();
        
        Long totalRegistered = participantMapper.selectCount(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getAttendanceStatus, "REGISTERED"));
        summary.setTotalRegistered(totalRegistered.intValue());
        
        Long checkedIn = participantMapper.selectCount(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getAttendanceStatus, "CHECKED_IN"));
        summary.setCheckedIn(checkedIn.intValue());
        
        Long late = participantMapper.selectCount(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getAttendanceStatus, "LATE"));
        summary.setLate(late.intValue());
        
        Long absent = participantMapper.selectCount(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getAttendanceStatus, "ABSENT"));
        summary.setAbsent(absent.intValue());
        
        double attendanceRate = totalRegistered > 0 ? (checkedIn + late) * 100.0 / totalRegistered : 0;
        summary.setAttendanceRate(attendanceRate);
        
        return summary;
    }

    @Transactional
    public void checkInByQRCode(CheckInCmd cmd) {
        CommunityActivity activity = activityMapper.selectById(cmd.getActivityId());
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }
        
        ActivityParticipant participant = participantMapper.selectById(cmd.getParticipantId());
        if (participant == null) {
            throw new IllegalArgumentException("参与者不存在");
        }
        
        if (!"REGISTERED".equals(participant.getAttendanceStatus())) {
            throw new IllegalArgumentException("参与者状态不正确");
        }
        
        LocalDateTime now = LocalDateTime.now();
        boolean isLate = now.isAfter(activity.getStartTime().plusMinutes(activity.getLateThresholdMinutes()));
        
        // 更新参与状态
        participant.setAttendanceStatus(isLate ? "LATE" : "CHECKED_IN");
        participant.setCheckinTime(now);
        participant.setUpdatedAt(now);
        participantMapper.updateById(participant);
        
        // 记录签到日志
        ActivityCheckinLog checkinLog = new ActivityCheckinLog();
        checkinLog.setActivityId(cmd.getActivityId());
        checkinLog.setParticipantId(cmd.getParticipantId());
        checkinLog.setCheckinMethod(cmd.getCheckinMethod());
        checkinLog.setCheckinTime(now);
        checkinLog.setIsLate(isLate ? 1 : 0);
        checkinLog.setOperatorId(cmd.getOperatorId());
        checkinLog.setCreatedAt(now);
        checkinLogMapper.insert(checkinLog);
    }

    @Transactional
    public void manualCheckIn(Long activityId, Long participantId, Long operatorId) {
        CheckInCmd cmd = new CheckInCmd();
        cmd.setActivityId(activityId);
        cmd.setParticipantId(participantId);
        cmd.setCheckinMethod("manual");
        cmd.setOperatorId(operatorId);
        checkInByQRCode(cmd);
    }

    @Transactional
    public void batchCheckIn(BatchCheckInCmd cmd) {
        for (Long participantId : cmd.getParticipantIds()) {
            CheckInCmd checkInCmd = new CheckInCmd();
            checkInCmd.setActivityId(cmd.getActivityId());
            checkInCmd.setParticipantId(participantId);
            checkInCmd.setCheckinMethod(cmd.getCheckinMethod());
            checkInCmd.setOperatorId(cmd.getOperatorId());
            checkInByQRCode(checkInCmd);
        }
    }

    public List<ParticipantDTO> listNoShowParticipants(Long activityId) {
        return listParticipants(activityId, AttendanceFilter.ABSENT);
    }

    @Transactional
    public void recordContactResult(ContactResultCmd cmd) {
        ActivityContactLog log = new ActivityContactLog();
        log.setActivityId(cmd.getActivityId());
        log.setParticipantId(cmd.getParticipantId());
        log.setContactTarget(cmd.getContactTarget());
        log.setPhone(cmd.getPhone());
        log.setContactType(cmd.getContactType());
        log.setResult(cmd.getResult());
        log.setRemark(cmd.getRemark());
        log.setOperatorId(cmd.getOperatorId());
        log.setCreatedAt(LocalDateTime.now());
        contactLogMapper.insert(log);
        
        // 更新参与者的最近联系信息
        participantMapper.update(null, new LambdaUpdateWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getId, cmd.getParticipantId())
                .set(ActivityParticipant::getLastContactResult, cmd.getResult())
                .set(ActivityParticipant::getLastContactAt, LocalDateTime.now()));
    }

    @Transactional
    public void escalateNoShowToFamily(Long participantId) {
        ActivityParticipant participant = participantMapper.selectById(participantId);
        if (participant == null) {
            throw new IllegalArgumentException("参与者不存在");
        }
        
        if (participant.getFamilyId() == null) {
            throw new IllegalArgumentException("没有绑定亲属");
        }
        
        // 创建联系任务
        ContactResultCmd cmd = new ContactResultCmd();
        cmd.setActivityId(participant.getActivityId());
        cmd.setParticipantId(participantId);
        cmd.setContactTarget("family");
        cmd.setPhone(participant.getContactPhoneFamily());
        cmd.setContactType("call");
        cmd.setOperatorId(participant.getFamilyId());
        recordContactResult(cmd);
    }
}