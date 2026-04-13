package com.elder.health.service;

import com.elder.health.dto.assessment.*;
import com.elder.health.entity.VolunteerAssessment;
import com.elder.health.entity.VolunteerAssessmentPeriod;
import com.elder.health.entity.VolunteerServiceLog;
import com.elder.health.entity.VolunteerTask;
import com.elder.health.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AssessmentService {

    private final VolunteerAssessmentPeriodMapper periodMapper;
    private final VolunteerAssessmentMapper assessmentMapper;
    private final SysUserMapper userMapper;
    private final VolunteerServiceLogMapper serviceLogMapper;
    private final VolunteerTaskMapper taskMapper;

    @Transactional
    public Long createPeriod(CreatePeriodCmd cmd) {
        VolunteerAssessmentPeriod period = new VolunteerAssessmentPeriod();
        period.setPeriodName(cmd.getName());
        period.setStartTime(cmd.getStartDate().atStartOfDay());
        period.setEndTime(cmd.getEndDate().atTime(23, 59, 59));
        period.setCommunityId(cmd.getCommunityId());
        period.setCreatedBy(cmd.getCreatedBy());
        period.setStatus(0); // 0未开始
        period.setCreatedAt(LocalDateTime.now());
        period.setUpdatedAt(LocalDateTime.now());
        
        periodMapper.insert(period);
        return period.getId();
    }

    public List<AssessmentPeriodDTO> listPeriods(Long communityId, String status) {
        LambdaQueryWrapper<VolunteerAssessmentPeriod> wrapper = new LambdaQueryWrapper<VolunteerAssessmentPeriod>()
                .eq(communityId != null, VolunteerAssessmentPeriod::getCommunityId, communityId);
        
        if (status != null) {
            wrapper.eq(VolunteerAssessmentPeriod::getStatus, Integer.parseInt(status));
        }
        
        return periodMapper.selectList(wrapper).stream().map(period -> {
            AssessmentPeriodDTO dto = new AssessmentPeriodDTO();
            dto.setId(period.getId());
            dto.setName(period.getPeriodName());
            dto.setStartDate(period.getStartTime().toLocalDate());
            dto.setEndDate(period.getEndTime().toLocalDate());
            dto.setStatus(String.valueOf(period.getStatus()));
            dto.setCommunityId(period.getCommunityId());
            dto.setCreatedBy(period.getCreatedBy());
            return dto;
        }).toList();
    }

    @Transactional
    public Long scoreVolunteer(ScoreVolunteerCmd cmd) {
        // 验证考核周期是否存在
        VolunteerAssessmentPeriod period = periodMapper.selectById(cmd.getPeriodId());
        if (period == null) {
            throw new IllegalArgumentException("考核周期不存在");
        }
        
        // 验证志愿者是否存在
        if (userMapper.selectById(cmd.getVolunteerId()) == null) {
            throw new IllegalArgumentException("志愿者不存在");
        }
        
        // 计算总评分
        Integer totalScore = calculateTotalScore(cmd);
        
        // 检查是否已存在评分记录
        VolunteerAssessment existing = assessmentMapper.selectOne(new LambdaQueryWrapper<VolunteerAssessment>()
                .eq(VolunteerAssessment::getVolunteerId, cmd.getVolunteerId())
                .eq(VolunteerAssessment::getPeriodId, cmd.getPeriodId()));
        
        VolunteerAssessment assessment;
        if (existing != null) {
            // 更新现有记录
            assessment = existing;
            assessment.setScoreTotal(totalScore);
            assessment.setRemark(cmd.getRemark());
            assessment.setGraderId(cmd.getGraderId());
            assessment.setUpdatedAt(LocalDateTime.now());
            assessmentMapper.updateById(assessment);
        } else {
            // 创建新记录
            assessment = new VolunteerAssessment();
            assessment.setVolunteerId(cmd.getVolunteerId());
            assessment.setPeriodId(cmd.getPeriodId());
            assessment.setScoreTotal(totalScore);
            assessment.setRemark(cmd.getRemark());
            assessment.setGraderId(cmd.getGraderId());
            assessment.setCreatedAt(LocalDateTime.now());
            assessment.setUpdatedAt(LocalDateTime.now());
            assessmentMapper.insert(assessment);
        }
        
        return assessment.getId();
    }

    @Transactional
    public void archivePeriod(Long periodId, Long operatorId) {
        VolunteerAssessmentPeriod period = periodMapper.selectById(periodId);
        if (period == null) {
            throw new IllegalArgumentException("考核周期不存在");
        }
        
        period.setStatus(2); // 2已结束
        period.setUpdatedAt(LocalDateTime.now());
        periodMapper.updateById(period);
    }

    public List<LeaderboardItemDTO> getLeaderboard(LeaderboardQuery query) {
        List<LeaderboardItemDTO> leaderboard = new ArrayList<>();
        
        if ("hours".equals(query.getMetric())) {
            // 按服务时长排名
            List<VolunteerServiceLog> logs = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                    .ge(query.getStartDate() != null, VolunteerServiceLog::getCreatedAt, query.getStartDate().atStartOfDay())
                    .le(query.getEndDate() != null, VolunteerServiceLog::getCreatedAt, query.getEndDate().atTime(23, 59, 59)));
            
            Map<Long, Long> volunteerHours = new HashMap<>();
            for (VolunteerServiceLog log : logs) {
                volunteerHours.put(log.getVolunteerId(), 
                        volunteerHours.getOrDefault(log.getVolunteerId(), 0L) + log.getDurationMinutes() / 60);
            }
            
            // 转换为排行榜项并排序
            List<Map.Entry<Long, Long>> sortedEntries = volunteerHours.entrySet().stream()
                    .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                    .toList();
            
            for (int i = 0; i < sortedEntries.size(); i++) {
                Map.Entry<Long, Long> entry = sortedEntries.get(i);
                LeaderboardItemDTO item = new LeaderboardItemDTO();
                item.setVolunteerId(entry.getKey());
                item.setVolunteerName(userMapper.selectById(entry.getKey()).getName());
                item.setServiceHours(entry.getValue());
                item.setRank(i + 1);
                leaderboard.add(item);
            }
        } else if ("tasks".equals(query.getMetric())) {
            // 按完成任务数排名
            List<VolunteerTask> completedTasks = taskMapper.selectList(new LambdaQueryWrapper<VolunteerTask>()
                    .eq(VolunteerTask::getStatus, "COMPLETED")
                    .ge(query.getStartDate() != null, VolunteerTask::getFinishAt, query.getStartDate().atStartOfDay())
                    .le(query.getEndDate() != null, VolunteerTask::getFinishAt, query.getEndDate().atTime(23, 59, 59)));
            
            Map<Long, Integer> taskCounts = new HashMap<>();
            for (VolunteerTask task : completedTasks) {
                if (task.getAssignedVolunteerId() != null) {
                    taskCounts.put(task.getAssignedVolunteerId(), 
                            taskCounts.getOrDefault(task.getAssignedVolunteerId(), 0) + 1);
                }
            }
            
            // 转换为排行榜项并排序
            List<Map.Entry<Long, Integer>> sortedEntries = taskCounts.entrySet().stream()
                    .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                    .toList();
            
            for (int i = 0; i < sortedEntries.size(); i++) {
                Map.Entry<Long, Integer> entry = sortedEntries.get(i);
                LeaderboardItemDTO item = new LeaderboardItemDTO();
                item.setVolunteerId(entry.getKey());
                item.setVolunteerName(userMapper.selectById(entry.getKey()).getName());
                item.setCompletedTasks(entry.getValue());
                item.setRank(i + 1);
                leaderboard.add(item);
            }
        } else if ("score".equals(query.getMetric())) {
            // 按评分排名
            List<VolunteerAssessment> assessments = assessmentMapper.selectList(new LambdaQueryWrapper<VolunteerAssessment>()
                    .eq(query.getPeriodId() != null, VolunteerAssessment::getPeriodId, query.getPeriodId()));
            
            List<VolunteerAssessment> sortedAssessments = assessments.stream()
                    .sorted((a, b) -> b.getScoreTotal().compareTo(a.getScoreTotal()))
                    .toList();
            
            for (int i = 0; i < sortedAssessments.size(); i++) {
                VolunteerAssessment assessment = sortedAssessments.get(i);
                LeaderboardItemDTO item = new LeaderboardItemDTO();
                item.setVolunteerId(assessment.getVolunteerId());
                item.setVolunteerName(userMapper.selectById(assessment.getVolunteerId()).getName());
                item.setScore(assessment.getScoreTotal().doubleValue());
                item.setRank(i + 1);
                leaderboard.add(item);
            }
        }
        
        return leaderboard;
    }

    private Integer calculateTotalScore(ScoreVolunteerCmd cmd) {
        // 评分计算：totalScore = serviceQuality*0.4 + punctuality*0.3 + hoursScore*0.2 + complaintScore*0.1 + bonus - penalty
        
        // 服务质量分（0-100）
        Integer serviceQualityScore = cmd.getServiceQualityScore() != null ? cmd.getServiceQualityScore() : 0;
        
        // 准时性分（0-100）
        Integer punctualityScore = cmd.getPunctualityScore() != null ? cmd.getPunctualityScore() : 0;
        
        // 服务时长分（根据实际服务时长计算）
        Integer hoursScore = calculateHoursScore(cmd.getVolunteerId());
        
        // 投诉扣分
        Integer complaintPenalty = cmd.getComplaintPenalty() != null ? cmd.getComplaintPenalty() : 0;
        
        // 奖励分
        Integer bonus = cmd.getBonus() != null ? cmd.getBonus() : 0;
        
        // 计算总分
        Double totalScore = serviceQualityScore * 0.4 + punctualityScore * 0.3 + hoursScore * 0.2 - complaintPenalty + bonus;
        
        return totalScore.intValue();
    }

    private Integer calculateHoursScore(Long volunteerId) {
        // 根据服务时长计算得分（示例逻辑）
        Long totalMinutes = serviceLogMapper.selectList(new LambdaQueryWrapper<VolunteerServiceLog>()
                .eq(VolunteerServiceLog::getVolunteerId, volunteerId))
                .stream()
                .mapToLong(VolunteerServiceLog::getDurationMinutes)
                .sum();
        
        Long hours = totalMinutes / 60;
        
        // 简单的线性评分：每小时1分，最高100分
        return Math.min(hours.intValue(), 100);
    }
}