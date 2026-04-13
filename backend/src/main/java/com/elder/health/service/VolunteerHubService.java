package com.elder.health.service;

import com.elder.health.dto.hub.HubOverviewDTO;
import com.elder.health.dto.hub.HubOverviewQuery;
import com.elder.health.entity.SysUser;
import com.elder.health.entity.TaskComplaint;
import com.elder.health.entity.VolunteerServiceLog;
import com.elder.health.entity.VolunteerTask;
import com.elder.health.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VolunteerHubService {

    private final SysUserMapper userMapper;
    private final VolunteerServiceLogMapper serviceLogMapper;
    private final VolunteerTaskMapper taskMapper;
    private final TaskComplaintMapper complaintMapper;
    private final VolunteerAssessmentMapper assessmentMapper;

    public HubOverviewDTO getHubOverview(HubOverviewQuery query) {
        HubOverviewDTO overview = new HubOverviewDTO();
        
        // 总志愿者数
        overview.setTotalVolunteers(countVolunteers(query.getCommunityId(), query.getVolunteerId()));
        
        // 活跃志愿者数（时间范围内有服务记录）
        overview.setActiveVolunteers(countActiveVolunteers(query));
        
        // 总服务时长（小时）
        overview.setTotalServiceHours(calculateTotalServiceHours(query));
        
        // 总服务次数
        overview.setTotalServiceCount(countTotalServiceCount(query));
        
        // 平均满意度（暂未实现评价功能，返回0）
        overview.setAvgSatisfaction(0.0);
        
        // 完成率
        overview.setCompletionRate(calculateCompletionRate(query));
        
        // 待考核数
        overview.setPendingAssessmentCount(countPendingAssessments(query));
        
        // 未处理投诉数
        overview.setOpenComplaintCount(countOpenComplaints(query));
        
        return overview;
    }

    private Long countVolunteers(Long communityId, Long volunteerId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "volunteer")
                .eq(communityId != null, SysUser::getCommunityId, communityId);
        
        if (volunteerId != null) {
            wrapper.eq(SysUser::getId, volunteerId);
        }
        
        return userMapper.selectCount(wrapper);
    }

    private Long countActiveVolunteers(HubOverviewQuery query) {
        LambdaQueryWrapper<VolunteerServiceLog> wrapper = new LambdaQueryWrapper<VolunteerServiceLog>();
        
        if (query.getVolunteerId() != null) {
            wrapper.eq(VolunteerServiceLog::getVolunteerId, query.getVolunteerId());
        }
        
        if (query.getStart() != null && query.getEnd() != null) {
            wrapper.ge(VolunteerServiceLog::getCreatedAt, query.getStart())
                   .le(VolunteerServiceLog::getCreatedAt, query.getEnd());
        }
        
        return serviceLogMapper.selectCount(wrapper);
    }

    private Double calculateTotalServiceHours(HubOverviewQuery query) {
        LambdaQueryWrapper<VolunteerServiceLog> wrapper = new LambdaQueryWrapper<VolunteerServiceLog>();
        
        if (query.getVolunteerId() != null) {
            wrapper.eq(VolunteerServiceLog::getVolunteerId, query.getVolunteerId());
        }
        
        if (query.getStart() != null && query.getEnd() != null) {
            wrapper.ge(VolunteerServiceLog::getCreatedAt, query.getStart())
                   .le(VolunteerServiceLog::getCreatedAt, query.getEnd());
        }
        
        Long totalMinutes = serviceLogMapper.selectList(wrapper).stream()
                .mapToLong(VolunteerServiceLog::getDurationMinutes)
                .sum();
        
        return totalMinutes / 60.0;
    }

    private Long countTotalServiceCount(HubOverviewQuery query) {
        LambdaQueryWrapper<VolunteerServiceLog> wrapper = new LambdaQueryWrapper<VolunteerServiceLog>();
        
        if (query.getVolunteerId() != null) {
            wrapper.eq(VolunteerServiceLog::getVolunteerId, query.getVolunteerId());
        }
        
        if (query.getStart() != null && query.getEnd() != null) {
            wrapper.ge(VolunteerServiceLog::getCreatedAt, query.getStart())
                   .le(VolunteerServiceLog::getCreatedAt, query.getEnd());
        }
        
        return serviceLogMapper.selectCount(wrapper);
    }

    private Double calculateCompletionRate(HubOverviewQuery query) {
        LambdaQueryWrapper<VolunteerTask> wrapper = new LambdaQueryWrapper<VolunteerTask>();
        
        if (query.getVolunteerId() != null) {
            wrapper.eq(VolunteerTask::getAssignedVolunteerId, query.getVolunteerId());
        }
        
        if (query.getStart() != null && query.getEnd() != null) {
            wrapper.ge(VolunteerTask::getCreatedAt, query.getStart())
                   .le(VolunteerTask::getCreatedAt, query.getEnd());
        }
        
        // 计算完成任务数
        Long completedCount = taskMapper.selectCount(wrapper.eq(VolunteerTask::getStatus, "COMPLETED"));
        
        // 计算总任务数（完成 + 取消 + 超时）
        Long totalCount = taskMapper.selectCount(wrapper.in(VolunteerTask::getStatus, "COMPLETED", "CANCELLED", "TIMEOUT"));
        
        return totalCount > 0 ? (double) completedCount / totalCount : 0.0;
    }

    private Long countPendingAssessments(HubOverviewQuery query) {
        // 查询已归档周期内未打分的志愿者数
        return assessmentMapper.selectCount(new LambdaQueryWrapper<>());
    }

    private Long countOpenComplaints(HubOverviewQuery query) {
        LambdaQueryWrapper<TaskComplaint> wrapper = new LambdaQueryWrapper<TaskComplaint>()
                .eq(TaskComplaint::getStatus, "PENDING");
        
        if (query.getVolunteerId() != null) {
            wrapper.eq(TaskComplaint::getVolunteerId, query.getVolunteerId());
        }
        
        return complaintMapper.selectCount(wrapper);
    }
}