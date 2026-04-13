package com.elder.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elder.health.entity.*;
import com.elder.health.mapper.*;
import com.elder.health.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MedicationService {

    private final MedicationMapper medMapper;
    private final MedicationCheckinMapper checkinMapper;
    private final HealthAlertMapper alertMapper;
    private final JdbcTemplate jdbcTemplate;

    public R<?> listMeds(Long userId) {
        var meds = medMapper.selectList(new LambdaQueryWrapper<Medication>()
                .eq(Medication::getUserId, userId)
                .eq(Medication::getStatus, 1));

        // 附加近7天打卡记录
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        List<Map<String, Object>> result = new ArrayList<>();
        for (var med : meds) {
            Map<String, Object> m = new HashMap<>();
            m.put("med", med);
            var checkins = checkinMapper.selectList(new LambdaQueryWrapper<MedicationCheckin>()
                    .eq(MedicationCheckin::getMedId, med.getId())
                    .ge(MedicationCheckin::getCheckinTime, weekAgo)
                    .orderByAsc(MedicationCheckin::getCheckinTime));
            m.put("checkins", checkins);
            // 本周打卡状态数组
            boolean[] taken = new boolean[7];
            for (var c : checkins) {
                int dayIdx = (int) (c.getCheckinTime().toLocalDate().toEpochDay() - LocalDate.now().minusDays(6).toEpochDay());
                if (dayIdx >= 0 && dayIdx < 7) taken[dayIdx] = true;
            }
            m.put("takenThisWeek", taken);
            result.add(m);
        }
        return R.ok(result);
    }

    public R<?> addMed(Medication med) {
        med.setStatus(1);
        medMapper.insert(med);
        return R.ok(med);
    }

    public R<?> checkin(Long medId, Long userId) {
        Medication med = medMapper.selectById(medId);
        if (med == null) return R.fail("药品不存在");
        MedicationCheckin c = new MedicationCheckin();
        c.setMedId(medId);
        c.setUserId(userId);
        c.setCheckinTime(LocalDateTime.now());
        c.setStatus("按时服用");
        checkinMapper.insert(c);
        return R.ok(c);
    }

    public R<?> checkinHistory(Long userId, int limit) {
        return R.ok(checkinMapper.selectList(new LambdaQueryWrapper<MedicationCheckin>()
                .eq(MedicationCheckin::getUserId, userId)
                .orderByDesc(MedicationCheckin::getCheckinTime)
                .last("LIMIT " + limit)));
    }

    public R<?> updateMed(Long id, Medication updates) {
        Medication med = medMapper.selectById(id);
        if (med == null) return R.fail("药品不存在");
        if (updates.getName() != null) med.setName(updates.getName());
        if (updates.getDose() != null) med.setDose(updates.getDose());
        if (updates.getFrequency() != null) med.setFrequency(updates.getFrequency());
        if (updates.getTimeSlot() != null) med.setTimeSlot(updates.getTimeSlot());
        if (updates.getNote() != null) med.setNote(updates.getNote());
        medMapper.updateById(med);
        return R.ok(med);
    }

    public R<?> removeMed(Long id) {
        medMapper.deleteById(id);
        return R.ok();
    }

    public R<?> stopMed(Long id) {
        Medication med = medMapper.selectById(id);
        if (med == null) return R.fail("药品不存在");
        med.setStatus(0);
        medMapper.updateById(med);
        return R.ok();
    }

    public R<?> resumeMed(Long id) {
        Medication med = medMapper.selectById(id);
        if (med == null) return R.fail("药品不存在");
        med.setStatus(1);
        medMapper.updateById(med);
        return R.ok();
    }

    public R<?> adherence(String month, Long userId) {
        String start = (month == null || month.isBlank()) ? LocalDate.now().withDayOfMonth(1).toString() : month + "-01";
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM medication_checkin WHERE user_id=? AND DATE(checkin_time)>=?",
                Integer.class, userId, start
        );
        Integer meds = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM medication WHERE user_id=? AND status=1", Integer.class, userId);
        Map<String, Object> m = new HashMap<>();
        m.put("month", month == null ? LocalDate.now().toString().substring(0, 7) : month);
        m.put("checkinCount", total == null ? 0 : total);
        m.put("activeMeds", meds == null ? 0 : meds);
        return R.ok(m);
    }

    public R<?> todayReminders(Long userId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id AS medId, name AS medicationName, time_slot AS reminderTime, 'pending' AS status FROM medication WHERE user_id=? AND status=1",
                userId
        );
        return R.ok(rows);
    }
}
