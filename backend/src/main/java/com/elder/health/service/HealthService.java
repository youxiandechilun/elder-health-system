package com.elder.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elder.health.entity.*;
import com.elder.health.mapper.*;
import com.elder.health.util.HealthAI;
import com.elder.health.util.HealthAI.AnalysisResult;
import com.elder.health.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final HealthBpMapper bpMapper;
    private final HealthGlucoseMapper glucoseMapper;
    private final HealthHrMapper hrMapper;
    private final HealthBodyMapper bodyMapper;
    private final HealthSleepMapper sleepMapper;
    private final HealthActivityMapper activityMapper;
    private final HealthAlertMapper alertMapper;
    private final DietRecordMapper dietRecordMapper;
    private final MedicalHistoryMapper medicalHistoryMapper;

    // ──── 血压 ────
    @Transactional
    public R<?> saveBp(Long userId, int systolic, int diastolic) {
        AnalysisResult ai = HealthAI.analyzeBP(systolic, diastolic);
        HealthBp bp = new HealthBp();
        bp.setUserId(userId);
        bp.setSystolic(systolic);
        bp.setDiastolic(diastolic);
        bp.setMeasureTime(LocalDateTime.now());
        bp.setAiStatus(ai.status());
        bp.setAiAdvice(ai.advice());
        bpMapper.insert(bp);
        checkBpAlert(userId, systolic, diastolic, ai);
        Map<String, Object> result = new HashMap<>();
        result.put("record", bp);
        result.put("ai", ai);
        return R.ok(result);
    }

    public R<?> listBp(Long userId, int limit) {
        var list = bpMapper.selectList(new LambdaQueryWrapper<HealthBp>()
                .eq(HealthBp::getUserId, userId)
                .orderByDesc(HealthBp::getMeasureTime)
                .last("LIMIT " + limit));
        Collections.reverse(list);
        return R.ok(list);
    }

    public R<?> latestBp(Long userId) {
        var bp = bpMapper.selectOne(new LambdaQueryWrapper<HealthBp>()
                .eq(HealthBp::getUserId, userId)
                .orderByDesc(HealthBp::getMeasureTime)
                .last("LIMIT 1"));
        if (bp == null) return R.ok(null);
        Map<String, Object> result = new HashMap<>();
        result.put("record", bp);
        result.put("ai", HealthAI.analyzeBP(bp.getSystolic(), bp.getDiastolic()));
        return R.ok(result);
    }

    // ──── 血糖 ────
    @Transactional
    public R<?> saveGlucose(Long userId, String type, double value) {
        AnalysisResult ai = HealthAI.analyzeGlucose(value, type);
        HealthGlucose g = new HealthGlucose();
        g.setUserId(userId);
        g.setGlucoseType(type);
        g.setValue(BigDecimal.valueOf(value));
        g.setMeasureTime(LocalDateTime.now());
        g.setAiStatus(ai.status());
        g.setAiAdvice(ai.advice());
        glucoseMapper.insert(g);
        if (!"正常".equals(ai.status())) {
            createAlert(userId, "mid", "glucose", "血糖" + ai.status() + "：" + value + " mmol/L (" + type + ")");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("record", g);
        result.put("ai", ai);
        return R.ok(result);
    }

    public R<?> listGlucose(Long userId, int limit) {
        var list = glucoseMapper.selectList(new LambdaQueryWrapper<HealthGlucose>()
                .eq(HealthGlucose::getUserId, userId)
                .orderByDesc(HealthGlucose::getMeasureTime)
                .last("LIMIT " + limit));
        Collections.reverse(list);
        return R.ok(list);
    }

    public R<?> latestGlucose(Long userId) {
        var g = glucoseMapper.selectOne(new LambdaQueryWrapper<HealthGlucose>()
                .eq(HealthGlucose::getUserId, userId)
                .orderByDesc(HealthGlucose::getMeasureTime)
                .last("LIMIT 1"));
        if (g == null) return R.ok(null);
        Map<String, Object> result = new HashMap<>();
        result.put("record", g);
        result.put("ai", HealthAI.analyzeGlucose(g.getValue().doubleValue(), g.getGlucoseType()));
        return R.ok(result);
    }

    // ──── 心率 ────
    @Transactional
    public R<?> saveHr(Long userId, int value) {
        AnalysisResult ai = HealthAI.analyzeHR(value);
        HealthHr hr = new HealthHr();
        hr.setUserId(userId);
        hr.setValue(value);
        hr.setMeasureTime(LocalDateTime.now());
        hr.setAiStatus(ai.status());
        hr.setAiAdvice(ai.advice());
        hrMapper.insert(hr);
        if (!"正常".equals(ai.status())) {
            createAlert(userId, value > 120 || value < 50 ? "high" : "mid", "hr", "心率" + ai.status() + "：" + value + " bpm");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("record", hr);
        result.put("ai", ai);
        return R.ok(result);
    }

    public R<?> listHr(Long userId, int limit) {
        var list = hrMapper.selectList(new LambdaQueryWrapper<HealthHr>()
                .eq(HealthHr::getUserId, userId)
                .orderByDesc(HealthHr::getMeasureTime)
                .last("LIMIT " + limit));
        Collections.reverse(list);
        return R.ok(list);
    }

    // ──── 身高体重 ────
    @Transactional
    public R<?> saveBody(Long userId, double height, double weight) {
        double bmi = weight / Math.pow(height / 100.0, 2);
        bmi = BigDecimal.valueOf(bmi).setScale(1, RoundingMode.HALF_UP).doubleValue();
        AnalysisResult ai = HealthAI.analyzeBMI(bmi);
        HealthBody b = new HealthBody();
        b.setUserId(userId);
        b.setHeight(BigDecimal.valueOf(height));
        b.setWeight(BigDecimal.valueOf(weight));
        b.setBmi(BigDecimal.valueOf(bmi));
        b.setMeasureTime(LocalDateTime.now());
        b.setAiStatus(ai.status());
        b.setAiAdvice(ai.advice());
        bodyMapper.insert(b);
        Map<String, Object> result = new HashMap<>();
        result.put("record", b);
        result.put("ai", ai);
        return R.ok(result);
    }

    public R<?> listBody(Long userId, int limit) {
        var list = bodyMapper.selectList(new LambdaQueryWrapper<HealthBody>()
                .eq(HealthBody::getUserId, userId)
                .orderByDesc(HealthBody::getMeasureTime)
                .last("LIMIT " + limit));
        Collections.reverse(list);
        return R.ok(list);
    }

    // ──── 睡眠 ────
    public R<?> saveSleep(HealthSleep sleep) {
        sleepMapper.insert(sleep);
        return R.ok(sleep);
    }

    public R<?> listSleep(Long userId, int limit) {
        var list = sleepMapper.selectList(new LambdaQueryWrapper<HealthSleep>()
                .eq(HealthSleep::getUserId, userId)
                .orderByDesc(HealthSleep::getRecordDate)
                .last("LIMIT " + limit));
        Collections.reverse(list);
        return R.ok(list);
    }

    // ──── 运动 ────
    public R<?> saveActivity(HealthActivity act) {
        activityMapper.insert(act);
        return R.ok(act);
    }

    public R<?> listActivity(Long userId, int limit) {
        var list = activityMapper.selectList(new LambdaQueryWrapper<HealthActivity>()
                .eq(HealthActivity::getUserId, userId)
                .orderByDesc(HealthActivity::getRecordDate)
                .last("LIMIT " + limit));
        Collections.reverse(list);
        return R.ok(list);
    }

    // ──── 饮食 ────
    public R<?> saveDiet(DietRecord record) {
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDate.now());
        }
        dietRecordMapper.insert(record);
        return R.ok(record);
    }

    public R<?> listDiet(Long userId, int limit) {
        var list = dietRecordMapper.selectList(new LambdaQueryWrapper<DietRecord>()
                .eq(DietRecord::getUserId, userId)
                .orderByDesc(DietRecord::getRecordDate)
                .orderByDesc(DietRecord::getCreatedAt)
                .last("LIMIT " + limit));
        Collections.reverse(list);
        return R.ok(list);
    }

    // ──── 既往病史 ────
    public R<?> saveMedicalHistory(MedicalHistory history) {
        medicalHistoryMapper.insert(history);
        return R.ok(history);
    }

    public R<?> listMedicalHistory(Long userId) {
        return R.ok(medicalHistoryMapper.selectList(new LambdaQueryWrapper<MedicalHistory>()
                .eq(MedicalHistory::getUserId, userId)
                .orderByDesc(MedicalHistory::getCreatedAt)));
    }

    // ──── 预警 ────
    public R<?> listAlerts(Long elderId) {
        return R.ok(alertMapper.selectList(new LambdaQueryWrapper<HealthAlert>()
                .eq(elderId != null, HealthAlert::getElderId, elderId)
                .orderByDesc(HealthAlert::getCreatedAt)
                .last("LIMIT 50")));
    }

    public R<?> handleAlert(Long alertId, Long handlerId, String status) {
        HealthAlert alert = alertMapper.selectById(alertId);
        if (alert == null) return R.fail("预警不存在");
        alert.setStatus(status);
        alert.setHandlerId(handlerId);
        alert.setHandledAt(LocalDateTime.now());
        alertMapper.updateById(alert);
        return R.ok();
    }

    // ──── 健康报告 ────
    public R<?> weeklyReport(Long userId) {
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        var bpList = bpMapper.selectList(new LambdaQueryWrapper<HealthBp>()
                .eq(HealthBp::getUserId, userId).ge(HealthBp::getMeasureTime, weekAgo));
        var gluList = glucoseMapper.selectList(new LambdaQueryWrapper<HealthGlucose>()
                .eq(HealthGlucose::getUserId, userId).ge(HealthGlucose::getMeasureTime, weekAgo));
        var hrList = hrMapper.selectList(new LambdaQueryWrapper<HealthHr>()
                .eq(HealthHr::getUserId, userId).ge(HealthHr::getMeasureTime, weekAgo));
        var sleepList = sleepMapper.selectList(new LambdaQueryWrapper<HealthSleep>()
                .eq(HealthSleep::getUserId, userId).ge(HealthSleep::getRecordDate, LocalDate.now().minusDays(7)));
        var actList = activityMapper.selectList(new LambdaQueryWrapper<HealthActivity>()
                .eq(HealthActivity::getUserId, userId).ge(HealthActivity::getRecordDate, LocalDate.now().minusDays(7)));

        Map<String, Object> report = new HashMap<>();
        report.put("bp", bpList);
        report.put("glucose", gluList);
        report.put("hr", hrList);
        report.put("sleep", sleepList);
        report.put("activity", actList);

        // 统计
        if (!bpList.isEmpty()) {
            double avgSys = bpList.stream().mapToInt(HealthBp::getSystolic).average().orElse(0);
            int maxSys = bpList.stream().mapToInt(HealthBp::getSystolic).max().orElse(0);
            long bpNormal = bpList.stream().filter(b -> b.getSystolic() <= 139 && b.getDiastolic() <= 89).count();
            report.put("bpAvgSystolic", Math.round(avgSys));
            report.put("bpMaxSystolic", maxSys);
            report.put("bpComplianceRate", Math.round(bpNormal * 100.0 / bpList.size()));
        }
        if (!sleepList.isEmpty()) {
            double avgSleep = sleepList.stream().mapToDouble(s -> s.getDuration().doubleValue()).average().orElse(0);
            report.put("avgSleepHours", BigDecimal.valueOf(avgSleep).setScale(1, RoundingMode.HALF_UP));
        }
        report.put("activityDays", actList.size());
        int totalActMin = actList.stream().mapToInt(HealthActivity::getDuration).sum();
        report.put("totalActivityMinutes", totalActMin);

        return R.ok(report);
    }

    // ── internal ──
    private void checkBpAlert(Long userId, int sys, int dia, AnalysisResult ai) {
        if (sys >= 140 || dia >= 90) {
            // 检查是否连续3天偏高
            var recent = bpMapper.selectList(new LambdaQueryWrapper<HealthBp>()
                    .eq(HealthBp::getUserId, userId)
                    .orderByDesc(HealthBp::getMeasureTime)
                    .last("LIMIT 3"));
            boolean allHigh = recent.size() >= 3 && recent.stream().allMatch(b -> b.getSystolic() >= 140 || b.getDiastolic() >= 90);
            String level = allHigh ? "high" : "mid";
            createAlert(userId, level, "bp",
                    (allHigh ? "血压连续3天偏高" : "血压" + ai.status()) + "：" + sys + "/" + dia + " mmHg");
        }
    }

    private void createAlert(Long userId, String level, String type, String message) {
        HealthAlert alert = new HealthAlert();
        alert.setElderId(userId);
        alert.setLevel(level);
        alert.setAlertType(type);
        alert.setMessage(message);
        alert.setStatus("待处理");
        alertMapper.insert(alert);
    }
}
