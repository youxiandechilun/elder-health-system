package com.elder.health.controller;

import com.elder.health.entity.*;
import com.elder.health.service.HealthService;
import com.elder.health.util.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    private Long uid(HttpServletRequest req) { return (Long) req.getAttribute("userId"); }
    private Long targetId(HttpServletRequest req, Long elderId) {
        return elderId != null ? elderId : uid(req);
    }

    // ──── 血压 ────
    @PostMapping("/bp")
    public R<?> saveBp(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long userId = targetId(req, body.containsKey("elderId") ? Long.valueOf(body.get("elderId").toString()) : null);
        return healthService.saveBp(userId, (int) body.get("systolic"), (int) body.get("diastolic"));
    }

    @GetMapping("/bp/latest")
    public R<?> latestBp(HttpServletRequest req, @RequestParam(required = false) Long elderId) {
        return healthService.latestBp(targetId(req, elderId));
    }

    @GetMapping("/bp/list")
    public R<?> listBp(HttpServletRequest req,
                       @RequestParam(required = false) Long elderId,
                       @RequestParam(defaultValue = "37") int limit) {
        return healthService.listBp(targetId(req, elderId), limit);
    }

    // ──── 血糖 ────
    @PostMapping("/glucose")
    public R<?> saveGlucose(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long userId = targetId(req, body.containsKey("elderId") ? Long.valueOf(body.get("elderId").toString()) : null);
        return healthService.saveGlucose(userId, (String) body.get("type"), Double.parseDouble(body.get("value").toString()));
    }

    @GetMapping("/glucose/latest")
    public R<?> latestGlucose(HttpServletRequest req, @RequestParam(required = false) Long elderId) {
        return healthService.latestGlucose(targetId(req, elderId));
    }

    @GetMapping("/glucose/list")
    public R<?> listGlucose(HttpServletRequest req,
                            @RequestParam(required = false) Long elderId,
                            @RequestParam(defaultValue = "37") int limit) {
        return healthService.listGlucose(targetId(req, elderId), limit);
    }

    // ──── 心率 ────
    @PostMapping("/hr")
    public R<?> saveHr(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long userId = targetId(req, body.containsKey("elderId") ? Long.valueOf(body.get("elderId").toString()) : null);
        return healthService.saveHr(userId, (int) body.get("value"));
    }

    @GetMapping("/hr/list")
    public R<?> listHr(HttpServletRequest req,
                       @RequestParam(required = false) Long elderId,
                       @RequestParam(defaultValue = "37") int limit) {
        return healthService.listHr(targetId(req, elderId), limit);
    }

    // ──── 身高体重 ────
    @PostMapping("/body")
    public R<?> saveBody(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long userId = targetId(req, body.containsKey("elderId") ? Long.valueOf(body.get("elderId").toString()) : null);
        return healthService.saveBody(userId, Double.parseDouble(body.get("height").toString()), Double.parseDouble(body.get("weight").toString()));
    }

    @GetMapping("/body/list")
    public R<?> listBody(HttpServletRequest req,
                         @RequestParam(required = false) Long elderId,
                         @RequestParam(defaultValue = "37") int limit) {
        return healthService.listBody(targetId(req, elderId), limit);
    }

    // ──── 睡眠 ────
    @PostMapping("/sleep")
    public R<?> saveSleep(HttpServletRequest req, @RequestBody HealthSleep sleep) {
        sleep.setUserId(uid(req));
        return healthService.saveSleep(sleep);
    }

    @GetMapping("/sleep/list")
    public R<?> listSleep(HttpServletRequest req, @RequestParam(defaultValue = "14") int limit) {
        return healthService.listSleep(uid(req), limit);
    }

    // ──── 运动 ────
    @PostMapping("/activity")
    public R<?> saveActivity(HttpServletRequest req, @RequestBody HealthActivity act) {
        act.setUserId(uid(req));
        return healthService.saveActivity(act);
    }

    @GetMapping("/activity/list")
    public R<?> listActivity(HttpServletRequest req, @RequestParam(defaultValue = "14") int limit) {
        return healthService.listActivity(uid(req), limit);
    }

    // ──── 饮食 ────
    @PostMapping("/diet")
    public R<?> saveDiet(HttpServletRequest req, @RequestBody DietRecord record) {
        record.setUserId(uid(req));
        return healthService.saveDiet(record);
    }

    @GetMapping("/diet/list")
    public R<?> listDiet(HttpServletRequest req, @RequestParam(defaultValue = "30") int limit) {
        return healthService.listDiet(uid(req), limit);
    }

    // ──── 既往病史 ────
    @PostMapping("/medical-history")
    public R<?> saveMedicalHistory(HttpServletRequest req, @RequestBody MedicalHistory history) {
        history.setUserId(uid(req));
        return healthService.saveMedicalHistory(history);
    }

    @GetMapping("/medical-history")
    public R<?> listMedicalHistory(HttpServletRequest req, @RequestParam(required = false) Long elderId) {
        return healthService.listMedicalHistory(targetId(req, elderId));
    }

    // ──── 预警 ────
    @GetMapping("/alerts")
    public R<?> listAlerts(@RequestParam(required = false) Long elderId) {
        return healthService.listAlerts(elderId);
    }

    @PutMapping("/alerts/{id}")
    public R<?> handleAlert(HttpServletRequest req, @PathVariable Long id, @RequestBody Map<String, String> body) {
        return healthService.handleAlert(id, uid(req), body.get("status"));
    }

    // ──── 健康报告 ────
    @GetMapping("/report/weekly")
    public R<?> weeklyReport(HttpServletRequest req, @RequestParam(required = false) Long elderId) {
        return healthService.weeklyReport(targetId(req, elderId));
    }

    @PutMapping("/{id}")
    public R<?> updateRecord(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return R.ok("暂不支持通用修改，请在对应模块中修改");
    }

    @DeleteMapping("/{id}")
    public R<?> deleteRecord(@PathVariable Long id) {
        return R.ok("暂不支持通用删除，请在对应模块中删除");
    }

    @GetMapping("/history")
    public R<?> history(HttpServletRequest req, @RequestParam(required = false) Long elderId) {
        Long id = targetId(req, elderId);
        Map<String, Object> m = new HashMap<>();
        m.put("bp", healthService.listBp(id, 30).getData());
        m.put("glucose", healthService.listGlucose(id, 30).getData());
        m.put("hr", healthService.listHr(id, 30).getData());
        m.put("body", healthService.listBody(id, 30).getData());
        m.put("sleep", healthService.listSleep(id, 30).getData());
        m.put("activity", healthService.listActivity(id, 30).getData());
        return R.ok(m);
    }

    @GetMapping("/dashboard")
    public R<?> dashboard(HttpServletRequest req, @RequestParam(required = false) Long elderId) {
        Long id = targetId(req, elderId);
        Map<String, Object> m = new HashMap<>();
        m.put("latestBp", healthService.latestBp(id).getData());
        m.put("latestGlucose", healthService.latestGlucose(id).getData());
        m.put("weekly", healthService.weeklyReport(id).getData());
        m.put("alerts", healthService.listAlerts(id).getData());
        return R.ok(m);
    }
}
