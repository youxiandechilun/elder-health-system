package com.elder.health.controller;

import com.elder.health.dto.common.PageResult;
import com.elder.health.dto.hub.HubOverviewDTO;
import com.elder.health.dto.hub.HubOverviewQuery;
import com.elder.health.dto.volunteer.VolunteerListQuery;
import com.elder.health.dto.volunteer.VolunteerListItemDTO;
import com.elder.health.dto.volunteer.VolunteerProfileDTO;
import com.elder.health.dto.stats.TimeSummaryQuery;
import com.elder.health.dto.stats.TimeSummaryDTO;
import com.elder.health.dto.stats.TimeTrendQuery;
import com.elder.health.dto.stats.TimeTrendDTO;
import com.elder.health.dto.stats.TimeDetailQuery;
import com.elder.health.dto.stats.TimeDetailDTO;
import com.elder.health.dto.stats.TimeExportQuery;
import com.elder.health.dto.stats.FileTokenDTO;
import com.elder.health.dto.data.ServiceStatsQuery;
import com.elder.health.dto.data.ServiceStatsDTO;
import com.elder.health.dto.data.TypeRatioDTO;
import com.elder.health.dto.data.TrendDTO;
import com.elder.health.dto.assessment.CreatePeriodCmd;
import com.elder.health.dto.assessment.AssessmentPeriodDTO;
import com.elder.health.dto.assessment.ScoreVolunteerCmd;
import com.elder.health.dto.assessment.LeaderboardQuery;
import com.elder.health.dto.assessment.LeaderboardItemDTO;
import com.elder.health.service.VolunteerHubService;
import com.elder.health.service.VolunteerAdminService;
import com.elder.health.service.VolunteerStatsService;
import com.elder.health.service.VolunteerDataService;
import com.elder.health.service.AssessmentService;
import com.elder.health.util.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/community/volunteer-hub")
@RequiredArgsConstructor
public class VolunteerHubController {

    private final VolunteerHubService hubService;
    private final VolunteerAdminService adminService;
    private final VolunteerStatsService statsService;
    private final VolunteerDataService dataService;
    private final AssessmentService assessmentService;

    // ──── 统一聚合入口 ────
    @GetMapping("/overview")
    public R<HubOverviewDTO> getHubOverview(HttpServletRequest req, HubOverviewQuery query) {
        query.setCommunityId((Long) req.getAttribute("communityId"));
        return R.ok(hubService.getHubOverview(query));
    }

    // ──── 志愿者管理 ────
    @GetMapping("/volunteers")
    public R<PageResult<VolunteerListItemDTO>> listVolunteers(VolunteerListQuery query) {
        return R.ok(adminService.listVolunteers(query));
    }

    @GetMapping("/volunteers/{id}")
    public R<VolunteerProfileDTO> getVolunteerProfile(@PathVariable Long id) {
        return R.ok(adminService.getVolunteerProfile(id));
    }

    @PutMapping("/volunteers/{id}/profile")
    public R<?> updateVolunteerProfile(@PathVariable Long id, @RequestBody com.elder.health.entity.VolunteerProfile body) {
        return R.ok(adminService.updateVolunteerProfile(id, body));
    }

    @PutMapping("/volunteers/{id}/status")
    public R<?> updateVolunteerStatus(
            HttpServletRequest req,
            @PathVariable Long id,
            @RequestBody UpdateVolunteerStatusCmd cmd) {
        Long operatorId = (Long) req.getAttribute("userId");
        adminService.updateVolunteerStatus(id, cmd.getStatus(), cmd.getReason(), operatorId);
        return R.ok();
    }

    @GetMapping("/grab-logs")
    public R<?> listGrabLogs(@RequestParam(required = false) Long volunteerId,
                             @RequestParam(required = false) Long taskId) {
        return R.ok(adminService.listGrabLogs(volunteerId, taskId));
    }

    @GetMapping("/grab-logs/fail-reasons")
    public R<?> grabFailReasonStats(@RequestParam(required = false) Long volunteerId,
                                    @RequestParam(required = false) Long taskId) {
        return R.ok(adminService.grabFailReasonStats(volunteerId, taskId));
    }

    // ──── 服务时长统计 ────
    @GetMapping("/time-summary")
    public R<TimeSummaryDTO> getTimeSummary(TimeSummaryQuery query) {
        return R.ok(statsService.getTimeSummary(query));
    }

    @GetMapping("/time-trend")
    public R<TimeTrendDTO> getTimeTrend(TimeTrendQuery query) {
        return R.ok(statsService.getTimeTrend(query));
    }

    @GetMapping("/time-details")
    public R<PageResult<TimeDetailDTO>> listTimeDetails(TimeDetailQuery query) {
        return R.ok(statsService.listTimeDetails(query));
    }

    @PostMapping("/time-export")
    public R<FileTokenDTO> exportTimeReport(@RequestBody TimeExportQuery query) {
        return R.ok(statsService.exportTimeReport(query));
    }

    // ──── 服务数据统计 ────
    @GetMapping("/service-stats")
    public R<ServiceStatsDTO> getServiceStats(ServiceStatsQuery query) {
        return R.ok(dataService.getServiceStats(query));
    }

    @GetMapping("/service-type-distribution")
    public R<List<TypeRatioDTO>> getServiceTypeDistribution(ServiceStatsQuery query) {
        return R.ok(dataService.getServiceTypeDistribution(query));
    }

    @GetMapping("/daily-service-trend")
    public R<TrendDTO> getDailyServiceTrend(ServiceStatsQuery query) {
        return R.ok(dataService.getDailyServiceTrend(query));
    }

    // ──── 绩效考核管理 ────
    @PostMapping("/assessments/periods")
    public R<Long> createAssessmentPeriod(HttpServletRequest req, @RequestBody CreatePeriodCmd cmd) {
        cmd.setCreatedBy((Long) req.getAttribute("userId"));
        return R.ok(assessmentService.createPeriod(cmd));
    }

    @GetMapping("/assessments/periods")
    public R<List<AssessmentPeriodDTO>> listAssessmentPeriods(
            HttpServletRequest req,
            @RequestParam(required = false) String status) {
        Long communityId = (Long) req.getAttribute("communityId");
        return R.ok(assessmentService.listPeriods(communityId, status));
    }

    @PostMapping("/assessments/scores")
    public R<Long> scoreVolunteer(HttpServletRequest req, @RequestBody ScoreVolunteerCmd cmd) {
        cmd.setGraderId((Long) req.getAttribute("userId"));
        return R.ok(assessmentService.scoreVolunteer(cmd));
    }

    @PutMapping("/assessments/periods/{id}/archive")
    public R<?> archivePeriod(HttpServletRequest req, @PathVariable Long id) {
        Long operatorId = (Long) req.getAttribute("userId");
        assessmentService.archivePeriod(id, operatorId);
        return R.ok();
    }

    @GetMapping("/leaderboard")
    public R<List<LeaderboardItemDTO>> getLeaderboard(LeaderboardQuery query) {
        return R.ok(assessmentService.getLeaderboard(query));
    }

    // 请求体DTO
    public static class UpdateVolunteerStatusCmd {
        private String status;
        private String reason;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
