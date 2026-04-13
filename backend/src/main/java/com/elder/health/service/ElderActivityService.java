package com.elder.health.service;

import com.elder.health.dto.activity.ActivityDTO;
import com.elder.health.dto.activity.ActivityQuery;
import com.elder.health.dto.activity.ParticipantDTO;
import com.elder.health.entity.ActivityParticipant;
import com.elder.health.entity.CommunityActivity;
import com.elder.health.entity.SysUser;
import com.elder.health.mapper.ActivityParticipantMapper;
import com.elder.health.mapper.CommunityActivityMapper;
import com.elder.health.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ElderActivityService {

    private final CommunityActivityMapper activityMapper;
    private final ActivityParticipantMapper participantMapper;
    private final SysUserMapper userMapper;

    public IPage<ActivityDTO> listAvailableActivities(Long elderId, ActivityQuery query) {
        Page<CommunityActivity> page = new Page<>(query.getPageNo(), query.getPageSize());
        LambdaQueryWrapper<CommunityActivity> wrapper = new LambdaQueryWrapper<>();
        
        // 只显示已发布的活动
        wrapper.eq(CommunityActivity::getStatus, "PUBLISHED");
        
        if (query.getCategory() != null) {
            wrapper.eq(CommunityActivity::getCategory, query.getCategory());
        }
        if (query.getStartTime() != null) {
            wrapper.ge(CommunityActivity::getStartTime, query.getStartTime());
        }
        if (query.getEndTime() != null) {
            wrapper.le(CommunityActivity::getEndTime, query.getEndTime());
        }
        
        wrapper.orderByDesc(CommunityActivity::getStartTime);
        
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

    @Transactional
    public void signup(Long activityId, Long elderId) {
        CommunityActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }
        
        if (!"PUBLISHED".equals(activity.getStatus())) {
            throw new IllegalArgumentException("活动未发布");
        }
        
        // 检查是否已报名
        ActivityParticipant existing = participantMapper.selectOne(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getElderId, elderId));
        
        if (existing != null) {
            throw new IllegalArgumentException("已经报名过该活动");
        }
        
        // 检查名额是否已满
        Long registeredCount = participantMapper.selectCount(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getAttendanceStatus, "REGISTERED"));
        
        if (registeredCount >= activity.getCapacity().longValue()) {
            throw new IllegalArgumentException("活动名额已满");
        }
        
        SysUser elder = userMapper.selectById(elderId);
        
        ActivityParticipant participant = new ActivityParticipant();
        participant.setActivityId(activityId);
        participant.setElderId(elderId);
        participant.setRegisterSource("elder");
        participant.setAttendanceStatus("REGISTERED");
        participant.setContactPhoneElder(elder.getPhone());
        participant.setCreatedAt(LocalDateTime.now());
        participant.setUpdatedAt(LocalDateTime.now());
        
        participantMapper.insert(participant);
    }

    @Transactional
    public void cancelSignup(Long activityId, Long elderId, String reason) {
        ActivityParticipant participant = participantMapper.selectOne(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getElderId, elderId));
        
        if (participant == null) {
            throw new IllegalArgumentException("未报名该活动");
        }
        
        if (!"REGISTERED".equals(participant.getAttendanceStatus())) {
            throw new IllegalArgumentException("活动已开始或已结束，无法取消");
        }
        
        participant.setAttendanceStatus("CANCELLED");
        participant.setUpdatedAt(LocalDateTime.now());
        participantMapper.updateById(participant);
    }

    public List<ParticipantDTO> myActivityRecords(Long elderId, String range) {
        LambdaQueryWrapper<ActivityParticipant> wrapper = new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getElderId, elderId);
        
        // 根据时间范围筛选
        if ("week".equals(range)) {
            LocalDateTime weekAgo = LocalDateTime.now().minusWeeks(1);
            wrapper.ge(ActivityParticipant::getCreatedAt, weekAgo);
        } else if ("month".equals(range)) {
            LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);
            wrapper.ge(ActivityParticipant::getCreatedAt, monthAgo);
        }
        
        wrapper.orderByDesc(ActivityParticipant::getCreatedAt);
        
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
    public void submitCheckInToken(Long activityId, Long elderId, String token) {
        // 这里简化实现，实际应该验证token的有效性
        ActivityParticipant participant = participantMapper.selectOne(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getElderId, elderId));
        
        if (participant == null) {
            throw new IllegalArgumentException("未报名该活动");
        }
        
        if (!"REGISTERED".equals(participant.getAttendanceStatus())) {
            throw new IllegalArgumentException("状态不正确，无法签到");
        }
        
        CommunityActivity activity = activityMapper.selectById(activityId);
        LocalDateTime now = LocalDateTime.now();
        boolean isLate = now.isAfter(activity.getStartTime().plusMinutes(activity.getLateThresholdMinutes()));
        
        participant.setAttendanceStatus(isLate ? "LATE" : "CHECKED_IN");
        participant.setCheckinTime(now);
        participant.setUpdatedAt(now);
        participantMapper.updateById(participant);
    }
}