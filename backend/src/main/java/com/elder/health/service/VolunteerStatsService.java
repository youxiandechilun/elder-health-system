package com.elder.health.service;

import com.elder.health.dto.common.PageResult;
import com.elder.health.dto.stats.*;
import com.elder.health.entity.SysUser;
import com.elder.health.entity.VolunteerServiceLog;
import com.elder.health.entity.VolunteerTask;
import com.elder.health.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VolunteerStatsService {

    private final VolunteerServiceLogMapper serviceLogMapper;
    private final VolunteerTaskMapper taskMapper;
    private final SysUserMapper userMapper;

    public TimeSummaryDTO getTimeSummary(TimeSummaryQuery query) {
        TimeSummaryDTO summary = new TimeSummaryDTO();
        
        LambdaQueryWrapper<VolunteerServiceLog> wrapper = createTimeQueryWrapper(query);
        
        List<VolunteerServiceLog> logs = serviceLogMapper.selectList(wrapper);
        
        // 计算总分钟数和总次数
        long totalMinutes = logs.stream()
                .mapToLong(VolunteerServiceLog::getDurationMinutes)
                .sum();
        
        long totalCount = logs.size();
        double totalHours = totalMinutes / 60.0;
        double avgMinutes = totalCount > 0 ? (double) totalMinutes / totalCount : 0;
        
        // 计算参与志愿者数
        long volunteerCount = logs.stream()
                .map(VolunteerServiceLog::getVolunteerId)
                .distinct()
                .count();
        
        summary.setTotalHours(totalHours);
        summary.setTotalMinutes(totalMinutes);
        summary.setTotalCount(totalCount);
        summary.setAvgMinutes(avgMinutes);
        summary.setVolunteerCount(volunteerCount);
        
        return summary;
    }

    public TimeTrendDTO getTimeTrend(TimeTrendQuery query) {
        TimeTrendDTO trend = new TimeTrendDTO();
        List<TimeTrendDTO.TrendPoint> points = new ArrayList<>();
        
        LambdaQueryWrapper<VolunteerServiceLog> wrapper = createTimeQueryWrapper(query);
        List<VolunteerServiceLog> logs = serviceLogMapper.selectList(wrapper);
        
        // 根据粒度聚合数据
        if ("day".equals(query.getGranularity())) {
            // 按天聚合
            logs.stream()
                    .collect(java.util.stream.Collectors.groupingBy(log -> 
                        log.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                    .forEach((date, dayLogs) -> {
                        long minutes = dayLogs.stream()
                                .mapToLong(VolunteerServiceLog::getDurationMinutes)
                                .sum();
                        TimeTrendDTO.TrendPoint point = new TimeTrendDTO.TrendPoint();
                        point.setDate(date);
                        point.setMinutes(minutes);
                        point.setHours(minutes / 60.0);
                        points.add(point);
                    });
        } else if ("week".equals(query.getGranularity())) {
            // 按周聚合
            logs.stream()
                    .collect(java.util.stream.Collectors.groupingBy(log -> {
                        LocalDateTime date = log.getCreatedAt();
                        int week = date.getDayOfYear() / 7 + 1;
                        return date.getYear() + "-W" + week;
                    }))
                    .forEach((week, weekLogs) -> {
                        long minutes = weekLogs.stream()
                                .mapToLong(VolunteerServiceLog::getDurationMinutes)
                                .sum();
                        TimeTrendDTO.TrendPoint point = new TimeTrendDTO.TrendPoint();
                        point.setDate(week);
                        point.setMinutes(minutes);
                        point.setHours(minutes / 60.0);
                        points.add(point);
                    });
        } else if ("month".equals(query.getGranularity())) {
            // 按月聚合
            logs.stream()
                    .collect(java.util.stream.Collectors.groupingBy(log -> 
                        log.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM"))))
                    .forEach((month, monthLogs) -> {
                        long minutes = monthLogs.stream()
                                .mapToLong(VolunteerServiceLog::getDurationMinutes)
                                .sum();
                        TimeTrendDTO.TrendPoint point = new TimeTrendDTO.TrendPoint();
                        point.setDate(month);
                        point.setMinutes(minutes);
                        point.setHours(minutes / 60.0);
                        points.add(point);
                    });
        }
        
        trend.setPoints(points);
        return trend;
    }

    public PageResult<TimeDetailDTO> listTimeDetails(TimeDetailQuery query) {
        Page<VolunteerServiceLog> page = new Page<>(query.getPageNo(), query.getPageSize());
        
        LambdaQueryWrapper<VolunteerServiceLog> wrapper = createTimeQueryWrapper(query);
        
        IPage<VolunteerServiceLog> result = serviceLogMapper.selectPage(page, wrapper);
        
        PageResult<TimeDetailDTO> pageResult = new PageResult<>();
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNo(query.getPageNo());
        pageResult.setPageSize(query.getPageSize());
        pageResult.setPages(result.getPages());
        
        pageResult.setRecords(result.getRecords().stream().map(log -> {
            TimeDetailDTO detail = new TimeDetailDTO();
            detail.setId(log.getId());
            
            // 获取志愿者名称
            SysUser volunteer = userMapper.selectById(log.getVolunteerId());
            detail.setVolunteerName(volunteer != null ? volunteer.getName() : "未知");
            
            // 获取任务信息
            VolunteerTask task = taskMapper.selectById(log.getTaskId());
            if (task != null) {
                detail.setTaskTitle(task.getTitle());
                detail.setServiceType(task.getCategory());
                
                // 获取长者名称
                SysUser elder = userMapper.selectById(task.getElderId());
                detail.setElderName(elder != null ? elder.getName() : "未知");
            }
            
            detail.setDurationMinutes(log.getDurationMinutes());
            detail.setCompletedAt(log.getCreatedAt());
            
            return detail;
        }).toList());
        
        return pageResult;
    }

    public FileTokenDTO exportTimeReport(TimeExportQuery query) {
        // TODO: 实现导出功能
        FileTokenDTO token = new FileTokenDTO();
        token.setToken("temp-token");
        token.setFileName("service-time-report.csv");
        token.setFileSize(1024L);
        token.setDownloadUrl("/api/export/download?token=temp-token");
        return token;
    }

    private LambdaQueryWrapper<VolunteerServiceLog> createTimeQueryWrapper(Object query) {
        LambdaQueryWrapper<VolunteerServiceLog> wrapper = new LambdaQueryWrapper<>();
        
        if (query instanceof TimeSummaryQuery) {
            TimeSummaryQuery q = (TimeSummaryQuery) query;
            if (q.getVolunteerId() != null) {
                wrapper.eq(VolunteerServiceLog::getVolunteerId, q.getVolunteerId());
            }
            if (q.getStart() != null && q.getEnd() != null) {
                wrapper.ge(VolunteerServiceLog::getCreatedAt, q.getStart())
                       .le(VolunteerServiceLog::getCreatedAt, q.getEnd());
            }
        } else if (query instanceof TimeTrendQuery) {
            TimeTrendQuery q = (TimeTrendQuery) query;
            if (q.getVolunteerId() != null) {
                wrapper.eq(VolunteerServiceLog::getVolunteerId, q.getVolunteerId());
            }
            if (q.getStart() != null && q.getEnd() != null) {
                wrapper.ge(VolunteerServiceLog::getCreatedAt, q.getStart())
                       .le(VolunteerServiceLog::getCreatedAt, q.getEnd());
            }
        } else if (query instanceof TimeDetailQuery) {
            TimeDetailQuery q = (TimeDetailQuery) query;
            if (q.getVolunteerId() != null) {
                wrapper.eq(VolunteerServiceLog::getVolunteerId, q.getVolunteerId());
            }
            if (q.getStart() != null && q.getEnd() != null) {
                wrapper.ge(VolunteerServiceLog::getCreatedAt, q.getStart())
                       .le(VolunteerServiceLog::getCreatedAt, q.getEnd());
            }
        }
        
        return wrapper;
    }
}