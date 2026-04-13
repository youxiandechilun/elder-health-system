package com.elder.health.service;

import com.elder.health.dto.data.*;
import com.elder.health.entity.SysUser;
import com.elder.health.entity.VolunteerServiceLog;
import com.elder.health.entity.VolunteerTask;
import com.elder.health.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VolunteerDataService {

    private final VolunteerTaskMapper taskMapper;
    private final VolunteerServiceLogMapper serviceLogMapper;
    private final SysUserMapper userMapper;

    public ServiceStatsDTO getServiceStats(ServiceStatsQuery query) {
        ServiceStatsDTO stats = new ServiceStatsDTO();
        
        // 设置时间范围
        LocalDateTime start = getStartDateTime(query);
        LocalDateTime end = getEndDateTime(query);
        
        // 查询任务总数
        long taskCount = taskMapper.selectCount(new LambdaQueryWrapper<VolunteerTask>()
                .ge(start != null, VolunteerTask::getCreatedAt, start)
                .le(end != null, VolunteerTask::getCreatedAt, end));
        stats.setTaskCount(taskCount);
        
        // 查询有偿任务数
        long paidTaskCount = taskMapper.selectCount(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getCompensationType, "PAID")
                .ge(start != null, VolunteerTask::getCreatedAt, start)
                .le(end != null, VolunteerTask::getCreatedAt, end));
        stats.setPaidTaskCount(paidTaskCount);
        
        // 查询无偿任务数
        long freeTaskCount = taskMapper.selectCount(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getCompensationType, "FREE")
                .ge(start != null, VolunteerTask::getCreatedAt, start)
                .le(end != null, VolunteerTask::getCreatedAt, end));
        stats.setFreeTaskCount(freeTaskCount);
        
        // 查询服务时长
        List<VolunteerServiceLog> logs = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                .ge(start != null, VolunteerServiceLog::getCreatedAt, start)
                .le(end != null, VolunteerServiceLog::getCreatedAt, end));
        long totalMinutes = logs.stream()
                .mapToLong(VolunteerServiceLog::getDurationMinutes)
                .sum();
        stats.setServiceHours(totalMinutes / 60.0);
        
        // 查询参与服务的志愿者数
        long volunteerCount = logs.stream()
                .map(VolunteerServiceLog::getVolunteerId)
                .distinct()
                .count();
        stats.setVolunteerCount(volunteerCount);
        
        // 查询服务的长者数
        long elderCount = logs.stream()
                .map(log -> taskMapper.selectById(log.getTaskId()))
                .filter(task -> task != null)
                .map(VolunteerTask::getElderId)
                .distinct()
                .count();
        stats.setElderCount(elderCount);
        
        return stats;
    }

    public List<TypeRatioDTO> getServiceTypeDistribution(ServiceStatsQuery query) {
        List<TypeRatioDTO> distribution = new ArrayList<>();
        
        // 设置时间范围
        LocalDateTime start = getStartDateTime(query);
        LocalDateTime end = getEndDateTime(query);
        
        // 查询已完成任务的服务类型分布
        List<VolunteerTask> completedTasks = taskMapper.selectList(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getStatus, "COMPLETED")
                .ge(start != null, VolunteerTask::getFinishAt, start)
                .le(end != null, VolunteerTask::getFinishAt, end));
        
        // 按服务类型分组统计
        Map<String, Long> typeCounts = completedTasks.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        VolunteerTask::getCategory,
                        java.util.stream.Collectors.counting()
                ));
        
        long total = typeCounts.values().stream().mapToLong(Long::longValue).sum();
        
        // 转换为DTO
        typeCounts.forEach((type, count) -> {
            TypeRatioDTO ratio = new TypeRatioDTO();
            ratio.setType(type != null ? type : "未分类");
            ratio.setCount(count);
            ratio.setPercentage(total > 0 ? (double) count / total * 100 : 0);
            distribution.add(ratio);
        });
        
        return distribution;
    }

    public TrendDTO getDailyServiceTrend(ServiceStatsQuery query) {
        TrendDTO trend = new TrendDTO();
        List<TrendDTO.TrendPoint> points = new ArrayList<>();
        
        // 设置时间范围
        LocalDateTime start = getStartDateTime(query);
        LocalDateTime end = getEndDateTime(query);
        
        // 查询每日服务量
        List<VolunteerTask> completedTasks = taskMapper.selectList(new LambdaQueryWrapper<VolunteerTask>()
                .eq(VolunteerTask::getStatus, "COMPLETED")
                .ge(start != null, VolunteerTask::getFinishAt, start)
                .le(end != null, VolunteerTask::getFinishAt, end));
        
        // 按日期分组统计
        Map<String, Long> dailyCounts = completedTasks.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        task -> task.getFinishAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        java.util.stream.Collectors.counting()
                ));
        
        // 转换为趋势点
        dailyCounts.forEach((date, count) -> {
            TrendDTO.TrendPoint point = new TrendDTO.TrendPoint();
            point.setDate(date);
            point.setValue(count);
            points.add(point);
        });
        
        trend.setPoints(points);
        return trend;
    }

    private LocalDateTime getStartDateTime(ServiceStatsQuery query) {
        if (query.getStart() != null) {
            return query.getStart();
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        if ("today".equals(query.getPreset())) {
            return now.toLocalDate().atStartOfDay();
        } else if ("week".equals(query.getPreset())) {
            return now.minusDays(7).toLocalDate().atStartOfDay();
        } else if ("month".equals(query.getPreset())) {
            return now.minusMonths(1).toLocalDate().atStartOfDay();
        }
        
        return null;
    }

    private LocalDateTime getEndDateTime(ServiceStatsQuery query) {
        if (query.getEnd() != null) {
            return query.getEnd();
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        if ("today".equals(query.getPreset())) {
            return now.toLocalDate().atTime(23, 59, 59);
        }
        
        return now;
    }
}