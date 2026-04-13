package com.elder.health.service;

import com.elder.health.dto.activity.ActivityDTO;
import com.elder.health.dto.activity.ActivityQuery;
import com.elder.health.dto.activity.ParticipantDTO;
import com.elder.health.entity.ActivityParticipant;
import com.elder.health.entity.CommunityActivity;
import com.elder.health.entity.ElderFamilyBinding;
import com.elder.health.entity.SysUser;
import com.elder.health.mapper.ActivityParticipantMapper;
import com.elder.health.mapper.CommunityActivityMapper;
import com.elder.health.mapper.ElderFamilyBindingMapper;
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
public class FamilyActivityService {

    private final CommunityActivityMapper activityMapper;
    private final ActivityParticipantMapper participantMapper;
    private final ElderFamilyBindingMapper elderFamilyBindingMapper;
    private final SysUserMapper userMapper;

    public IPage<ActivityDTO> listElderActivities(Long familyId, Long elderId, ActivityQuery query) {
        // 验证亲属与长者的绑定关系
        validateFamilyElderBinding(familyId, elderId);
        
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
    public void signupForElder(Long activityId, Long familyId, Long elderId) {
        // 验证亲属与长者的绑定关系
        validateFamilyElderBinding(familyId, elderId);
        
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
        participant.setFamilyId(familyId);
        participant.setRegisterSource("family");
        participant.setAttendanceStatus("REGISTERED");
        participant.setContactPhoneElder(elder.getPhone());
        
        SysUser family = userMapper.selectById(familyId);
        participant.setContactPhoneFamily(family.getPhone());
        
        participant.setCreatedAt(LocalDateTime.now());
        participant.setUpdatedAt(LocalDateTime.now());
        
        participantMapper.insert(participant);
    }

    @Transactional
    public void cancelForElder(Long activityId, Long familyId, Long elderId) {
        // 验证亲属与长者的绑定关系
        validateFamilyElderBinding(familyId, elderId);
        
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

    public ParticipantDTO getElderAttendance(Long familyId, Long elderId, Long activityId) {
        // 验证亲属与长者的绑定关系
        validateFamilyElderBinding(familyId, elderId);
        
        ActivityParticipant participant = participantMapper.selectOne(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getElderId, elderId));
        
        if (participant == null) {
            throw new IllegalArgumentException("未报名该活动");
        }
        
        ParticipantDTO dto = new ParticipantDTO();
        dto.setId(participant.getId());
        dto.setActivityId(participant.getActivityId());
        dto.setElderId(participant.getElderId());
        
        SysUser elder = userMapper.selectById(participant.getElderId());
        if (elder != null) {
            dto.setElderName(elder.getName());
            dto.setElderPhone(elder.getPhone());
        }
        
        dto.setFamilyId(participant.getFamilyId());
        if (participant.getFamilyId() != null) {
            SysUser family = userMapper.selectById(participant.getFamilyId());
            if (family != null) {
                dto.setFamilyName(family.getName());
                dto.setFamilyPhone(family.getPhone());
            }
        }
        
        dto.setRegisterSource(participant.getRegisterSource());
        dto.setAttendanceStatus(participant.getAttendanceStatus());
        dto.setCheckinTime(participant.getCheckinTime());
        dto.setLastContactResult(participant.getLastContactResult());
        dto.setLastContactAt(participant.getLastContactAt());
        dto.setRegisteredAt(participant.getCreatedAt());
        
        return dto;
    }

    private void validateFamilyElderBinding(Long familyId, Long elderId) {
        // 检查亲属用户是否存在且角色为family
        SysUser family = userMapper.selectById(familyId);
        if (family == null || !"family".equals(family.getRole())) {
            throw new IllegalArgumentException("亲属用户不存在或角色不正确");
        }
        
        // 检查长者用户是否存在且角色为elder
        SysUser elder = userMapper.selectById(elderId);
        if (elder == null || !"elder".equals(elder.getRole())) {
            throw new IllegalArgumentException("长者用户不存在或角色不正确");
        }

        ElderFamilyBinding binding = elderFamilyBindingMapper.selectOne(new LambdaQueryWrapper<ElderFamilyBinding>()
                .eq(ElderFamilyBinding::getFamilyId, familyId)
                .eq(ElderFamilyBinding::getElderId, elderId)
                .last("LIMIT 1"));
        if (binding == null) {
            throw new IllegalArgumentException("亲属与长者不存在绑定关系");
        }
    }
}