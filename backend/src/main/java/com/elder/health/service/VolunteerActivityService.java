package com.elder.health.service;

import com.elder.health.dto.activity.ParticipantDTO;
import com.elder.health.entity.ActivityParticipant;
import com.elder.health.entity.CommunityActivity;
import com.elder.health.entity.SysUser;
import com.elder.health.mapper.ActivityParticipantMapper;
import com.elder.health.mapper.CommunityActivityMapper;
import com.elder.health.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VolunteerActivityService {

    private final CommunityActivityMapper activityMapper;
    private final ActivityParticipantMapper participantMapper;
    private final SysUserMapper userMapper;
    private final CommunityActivityService communityActivityService;

    public List<CommunityActivity> myAssignedActivities(Long volunteerId) {
        // 验证志愿者用户是否存在
        SysUser volunteer = userMapper.selectById(volunteerId);
        if (volunteer == null || !"volunteer".equals(volunteer.getRole())) {
            throw new IllegalArgumentException("志愿者用户不存在或角色不正确");
        }

        // 查询所有已发布的活动（这里简化处理，实际应该查询分配给该志愿者的活动）
        // 实际实现中应该有一个志愿者活动分配表
        return activityMapper.selectList(new LambdaQueryWrapper<CommunityActivity>()
                .eq(CommunityActivity::getStatus, "PUBLISHED")
                .orderByDesc(CommunityActivity::getStartTime));
    }

    @Transactional
    public void assistCheckIn(Long activityId, Long participantId, Long volunteerId) {
        // 验证志愿者用户是否存在
        SysUser volunteer = userMapper.selectById(volunteerId);
        if (volunteer == null || !"volunteer".equals(volunteer.getRole())) {
            throw new IllegalArgumentException("志愿者用户不存在或角色不正确");
        }

        // 验证活动是否存在
        CommunityActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }

        // 验证参与者是否存在
        ActivityParticipant participant = participantMapper.selectById(participantId);
        if (participant == null) {
            throw new IllegalArgumentException("参与者不存在");
        }

        // 验证参与者是否属于该活动
        if (!activityId.equals(participant.getActivityId())) {
            throw new IllegalArgumentException("参与者不属于该活动");
        }

        // 使用社区活动服务的手动签到功能
        communityActivityService.manualCheckIn(activityId, participantId, volunteerId);
    }

    public void reportActivityIncident(Long activityId, Map<String, Object> payload, Long volunteerId) {
        // 验证志愿者用户是否存在
        SysUser volunteer = userMapper.selectById(volunteerId);
        if (volunteer == null || !"volunteer".equals(volunteer.getRole())) {
            throw new IllegalArgumentException("志愿者用户不存在或角色不正确");
        }

        // 验证活动是否存在
        CommunityActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }

        // 这里应该记录异常上报日志
        // 实际实现中应该有一个异常上报表
        
        // 示例：记录异常类型、描述、位置等信息
        String incidentType = (String) payload.get("incidentType");
        String description = (String) payload.get("description");
        String location = (String) payload.get("location");
        
        // 这里可以发送通知给社区管理员
        // 实际实现中应该集成通知服务
    }
}