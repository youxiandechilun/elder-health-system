package com.elder.health.controller;

import com.elder.health.entity.ContactPhone;
import com.elder.health.service.ExtraService;
import com.elder.health.util.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ExtraController {

    private final ExtraService extraService;

    // ===== family =====
    @PostMapping("/family/binding")
    public R<?> bind(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long familyId = (Long) req.getAttribute("userId");
        String elderPhone = String.valueOf(body.getOrDefault("elderPhone", ""));
        return extraService.bind(familyId, elderPhone);
    }

    @GetMapping("/family/elders")
    public R<?> elders(HttpServletRequest req) {
        Long familyId = (Long) req.getAttribute("userId");
        return extraService.elders(familyId);
    }

    @DeleteMapping("/family/binding/{elderId}")
    public R<?> unbind(HttpServletRequest req, @PathVariable Long elderId) {
        Long familyId = (Long) req.getAttribute("userId");
        return extraService.unbind(familyId, elderId);
    }

    @GetMapping("/family/elder/{id}/profile")
    public R<?> elderProfile(@PathVariable Long id) {
        return extraService.elderProfile(id);
    }

    @GetMapping("/contacts")
    public R<?> contacts(HttpServletRequest req) {
        return extraService.listContactPhones((Long) req.getAttribute("userId"));
    }

    @PostMapping("/contacts")
    public R<?> saveContact(HttpServletRequest req, @RequestBody ContactPhone body) {
        return extraService.saveContactPhone((Long) req.getAttribute("userId"), body);
    }

    @PutMapping("/contacts/{id}")
    public R<?> updateContact(HttpServletRequest req, @PathVariable Long id, @RequestBody ContactPhone body) {
        return extraService.updateContactPhone((Long) req.getAttribute("userId"), id, body);
    }

    @DeleteMapping("/contacts/{id}")
    public R<?> deleteContact(HttpServletRequest req, @PathVariable Long id) {
        return extraService.deleteContactPhone((Long) req.getAttribute("userId"), id);
    }

    @PutMapping("/family/elder/{id}/profile")
    public R<?> updateElderProfile(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return extraService.updateElderProfile(id, body);
    }

    // ===== location/geofence =====
    @PostMapping("/elder/location")
    public R<?> reportLocation(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long userId = (Long) req.getAttribute("userId");
        return extraService.reportLocation(userId, body);
    }

    @GetMapping("/family/elder/{elderId}/tracks")
    public R<?> tracks(@PathVariable Long elderId, @RequestParam(required = false) String date) {
        return extraService.tracks(elderId, date);
    }

    @PostMapping("/family/elder/{elderId}/geofence")
    public R<?> geofence(@PathVariable Long elderId, @RequestBody Map<String, Object> body) {
        return extraService.geofence(elderId, body);
    }

    // ===== SOS =====
    @PostMapping("/elder/sos")
    public R<?> createSos(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Long userId = (Long) req.getAttribute("userId");
        return extraService.createSos(userId, body);
    }

    @GetMapping("/elder/sos/history")
    public R<?> sosHistory(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        return extraService.sosHistory(userId);
    }

    @PutMapping("/elder/sos/{id}/cancel")
    public R<?> cancelSos(@PathVariable Long id) {
        return extraService.cancelSos(id);
    }

    // ===== admin extended =====
    @PutMapping("/admin/users/{id}/punish")
    public R<?> punish(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return extraService.punish(id, body);
    }

    @GetMapping("/admin/sensitive-words")
    public R<?> words() {
        return extraService.words();
    }

    @PostMapping("/admin/sensitive-words")
    public R<?> addWord(@RequestBody Map<String, Object> body) {
        return extraService.addWord(body);
    }

    @DeleteMapping("/admin/sensitive-words/{id}")
    public R<?> delWord(@PathVariable Long id) {
        return extraService.delWord(id);
    }

    @PostMapping("/admin/backup")
    public R<?> backup() {
        return R.ok(Map.of("status", "ok", "time", System.currentTimeMillis(), "message", "请使用数据库工具执行物理备份"));
    }

    @GetMapping("/admin/alert/rules")
    public R<?> rules() {
        return extraService.rules();
    }

    @PutMapping("/admin/alert/rules/{id}")
    public R<?> updateRule(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return extraService.updateRule(id, body);
    }

    @GetMapping("/admin/logs")
    public R<?> logs() {
        return extraService.logs();
    }

    @GetMapping("/admin/forum/report-stats")
    public R<?> reports() {
        return extraService.reports();
    }
}

