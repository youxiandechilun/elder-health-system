package com.elder.health.controller;

import com.elder.health.entity.Medication;
import com.elder.health.service.MedicationService;
import com.elder.health.util.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/meds")
@RequiredArgsConstructor
public class MedicationController {

    private final MedicationService medicationService;

    @GetMapping
    public R<?> list(HttpServletRequest req, @RequestParam(required = false) Long elderId) {
        Long userId = elderId != null ? elderId : (Long) req.getAttribute("userId");
        return medicationService.listMeds(userId);
    }

    @PostMapping
    public R<?> add(HttpServletRequest req, @RequestBody Medication med) {
        if (med.getUserId() == null) med.setUserId((Long) req.getAttribute("userId"));
        return medicationService.addMed(med);
    }

    @PostMapping("/{medId}/checkin")
    public R<?> checkin(HttpServletRequest req, @PathVariable Long medId) {
        return medicationService.checkin(medId, (Long) req.getAttribute("userId"));
    }

    @GetMapping("/checkins")
    public R<?> checkinHistory(HttpServletRequest req, @RequestParam(defaultValue = "20") int limit) {
        return medicationService.checkinHistory((Long) req.getAttribute("userId"), limit);
    }

    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody Medication med) {
        return medicationService.updateMed(id, med);
    }

    @DeleteMapping("/{id}")
    public R<?> remove(@PathVariable Long id) {
        return medicationService.removeMed(id);
    }

    @PutMapping("/{id}/stop")
    public R<?> stop(@PathVariable Long id) {
        return medicationService.stopMed(id);
    }

    @PutMapping("/{id}/resume")
    public R<?> resume(@PathVariable Long id) {
        return medicationService.resumeMed(id);
    }

    @GetMapping("/adherence")
    public R<?> adherence(HttpServletRequest req, @RequestParam(required = false) String month) {
        return medicationService.adherence(month, (Long) req.getAttribute("userId"));
    }

    @GetMapping("/reminders/today")
    public R<?> todayReminders(HttpServletRequest req) {
        return medicationService.todayReminders((Long) req.getAttribute("userId"));
    }
}
