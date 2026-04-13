package com.elder.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.elder.health.entity.*;
import com.elder.health.mapper.*;
import com.elder.health.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ExtraService {

    private final SysUserMapper sysUserMapper;
    private final ElderFamilyBindingMapper elderFamilyBindingMapper;
    private final ContactPhoneMapper contactPhoneMapper;
    private final ElderLocationMapper elderLocationMapper;
    private final FamilyGeofenceMapper familyGeofenceMapper;
    private final SosEventMapper sosEventMapper;
    private final SensitiveWordMapper sensitiveWordMapper;
    private final AlertRuleMapper alertRuleMapper;
    private final SysLogMapper sysLogMapper;
    private final ForumPostReportMapper forumPostReportMapper;
    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public R<?> bind(Long familyId, String elderPhone) {
        SysUser elder = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, elderPhone)
                .last("LIMIT 1"));
        if (elder == null) {
            return R.fail("长者不存在");
        }
        ElderFamilyBinding binding = elderFamilyBindingMapper.selectOne(new LambdaQueryWrapper<ElderFamilyBinding>()
                .eq(ElderFamilyBinding::getElderId, elder.getId())
                .eq(ElderFamilyBinding::getFamilyId, familyId));
        if (binding != null) {
            return R.ok("已绑定");
        }
        ElderFamilyBinding entity = new ElderFamilyBinding();
        entity.setElderId(elder.getId());
        entity.setFamilyId(familyId);
        elderFamilyBindingMapper.insert(entity);
        return R.ok();
    }

    public R<?> elders(Long familyId) {
        return R.ok(sysUserMapper.findEldersByFamilyId(familyId));
    }

    @Transactional
    public R<?> unbind(Long familyId, Long elderId) {
        elderFamilyBindingMapper.delete(new LambdaQueryWrapper<ElderFamilyBinding>()
                .eq(ElderFamilyBinding::getElderId, elderId)
                .eq(ElderFamilyBinding::getFamilyId, familyId));
        return R.ok();
    }

    public R<?> elderProfile(Long id) {
        return R.ok(sysUserMapper.selectById(id));
    }

    public R<?> listContactPhones(Long userId) {
        return R.ok(contactPhoneMapper.selectList(new LambdaQueryWrapper<ContactPhone>()
                .eq(ContactPhone::getUserId, userId)
                .orderByAsc(ContactPhone::getSortOrder)
                .orderByDesc(ContactPhone::getUrgent)
                .orderByAsc(ContactPhone::getId)));
    }

    @Transactional
    public R<?> saveContactPhone(Long userId, ContactPhone contactPhone) {
        contactPhone.setUserId(userId);
        contactPhoneMapper.insert(contactPhone);
        return R.ok(contactPhone);
    }

    @Transactional
    public R<?> updateContactPhone(Long userId, Long id, ContactPhone body) {
        ContactPhone existing = contactPhoneMapper.selectById(id);
        if (existing == null || !Objects.equals(existing.getUserId(), userId)) {
            return R.fail("联系人不存在");
        }
        body.setId(id);
        body.setUserId(userId);
        contactPhoneMapper.updateById(body);
        return R.ok(contactPhoneMapper.selectById(id));
    }

    @Transactional
    public R<?> deleteContactPhone(Long userId, Long id) {
        contactPhoneMapper.delete(new LambdaQueryWrapper<ContactPhone>()
                .eq(ContactPhone::getId, id)
                .eq(ContactPhone::getUserId, userId));
        return R.ok();
    }

    @Transactional
    public R<?> updateElderProfile(Long id, Map<String, Object> body) {
        SysUser update = new SysUser();
        update.setId(id);
        if (body.get("height") != null) {
            update.setHeight(new BigDecimal(String.valueOf(body.get("height"))));
        }
        if (body.get("weight") != null) {
            update.setWeight(new BigDecimal(String.valueOf(body.get("weight"))));
        }
        sysUserMapper.updateById(update);
        return R.ok();
    }

    @Transactional
    public R<?> reportLocation(Long userId, Map<String, Object> body) {
        ElderLocation location = new ElderLocation();
        location.setElderId(userId);
        location.setLongitude(new BigDecimal(String.valueOf(body.get("longitude"))));
        location.setLatitude(new BigDecimal(String.valueOf(body.get("latitude"))));
        elderLocationMapper.insert(location);
        return R.ok();
    }

    public R<?> tracks(Long elderId, String date) {
        if (date == null || date.isBlank()) {
            return R.ok(elderLocationMapper.selectList(new LambdaQueryWrapper<ElderLocation>()
                    .eq(ElderLocation::getElderId, elderId)
                    .orderByDesc(ElderLocation::getCreatedAt)
                    .last("LIMIT 200")));
        }
        return R.ok(jdbcTemplate.queryForList(
                "SELECT elder_id,longitude,latitude,created_at FROM elder_location WHERE elder_id=? AND DATE(created_at)=? ORDER BY created_at DESC LIMIT 200",
                elderId, LocalDate.parse(date)
        ));
    }

    @Transactional
    public R<?> geofence(Long elderId, Map<String, Object> body) {
        FamilyGeofence geofence = new FamilyGeofence();
        geofence.setElderId(elderId);
        if (body.get("radius") != null) {
            geofence.setRadius(Integer.valueOf(String.valueOf(body.get("radius"))));
        }
        if (body.get("centerLng") != null) {
            geofence.setCenterLng(new BigDecimal(String.valueOf(body.get("centerLng"))));
        }
        if (body.get("centerLat") != null) {
            geofence.setCenterLat(new BigDecimal(String.valueOf(body.get("centerLat"))));
        }
        familyGeofenceMapper.deleteById(elderId);
        familyGeofenceMapper.insert(geofence);
        return R.ok();
    }

    @Transactional
    public R<?> createSos(Long userId, Map<String, Object> body) {
        SosEvent event = new SosEvent();
        event.setElderId(userId);
        if (body.get("longitude") != null) {
            event.setLongitude(new BigDecimal(String.valueOf(body.get("longitude"))));
        }
        if (body.get("latitude") != null) {
            event.setLatitude(new BigDecimal(String.valueOf(body.get("latitude"))));
        }
        event.setTriggerMethod(String.valueOf(body.getOrDefault("triggerMethod", "button")));
        event.setStatus("active");
        sosEventMapper.insert(event);
        return R.ok();
    }

    public R<?> sosHistory(Long userId) {
        return R.ok(sosEventMapper.selectList(new LambdaQueryWrapper<SosEvent>()
                .eq(SosEvent::getElderId, userId)
                .orderByDesc(SosEvent::getCreatedAt)
                .last("LIMIT 100")));
    }

    @Transactional
    public R<?> cancelSos(Long id) {
        sosEventMapper.update(null, new LambdaUpdateWrapper<SosEvent>()
                .eq(SosEvent::getId, id)
                .set(SosEvent::getStatus, "cancelled"));
        return R.ok();
    }

    @Transactional
    public R<?> punish(Long id, Map<String, Object> body) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            return R.fail("用户不存在");
        }
        SysLog log = new SysLog();
        log.setUserId(user.getId());
        log.setUserName(user.getName());
        log.setAction("punish:" + String.valueOf(body.getOrDefault("action", "warn")));
        log.setLogType("系统");
        sysLogMapper.insert(log);
        return R.ok();
    }

    public R<?> words() {
        return R.ok(sensitiveWordMapper.selectList(new LambdaQueryWrapper<SensitiveWord>()
                .orderByDesc(SensitiveWord::getId)));
    }

    @Transactional
    public R<?> addWord(Map<String, Object> body) {
        SensitiveWord word = new SensitiveWord();
        word.setWord(String.valueOf(body.get("word")));
        word.setLevel(String.valueOf(body.getOrDefault("level", "mid")));
        sensitiveWordMapper.insert(word);
        return R.ok();
    }

    @Transactional
    public R<?> delWord(Long id) {
        sensitiveWordMapper.deleteById(id);
        return R.ok();
    }

    public R<?> rules() {
        List<AlertRule> list = alertRuleMapper.selectList(new LambdaQueryWrapper<AlertRule>().orderByAsc(AlertRule::getId));
        List<Map<String, Object>> result = list.stream().map(r -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("ruleName", r.getRuleName());
            m.put("metricType", r.getUnit());
            m.put("minValue", r.getThresholdLow());
            m.put("maxValue", r.getThresholdHigh());
            m.put("thresholdHigh", r.getThresholdHigh());
            m.put("thresholdLow", r.getThresholdLow());
            m.put("unit", r.getUnit());
            m.put("enabled", r.getEnabled());
            m.put("updatedAt", r.getUpdatedAt());
            return m;
        }).toList();
        return R.ok(result);
    }

    @Transactional
    public R<?> updateRule(Long id, Map<String, Object> body) {
        AlertRule rule = new AlertRule();
        rule.setId(id);
        if (body.get("thresholdHigh") != null) {
            rule.setThresholdHigh(new BigDecimal(String.valueOf(body.get("thresholdHigh"))));
        }
        if (body.get("thresholdLow") != null) {
            rule.setThresholdLow(new BigDecimal(String.valueOf(body.get("thresholdLow"))));
        }
        if (body.get("enabled") != null) {
            rule.setEnabled(Integer.valueOf(String.valueOf(body.get("enabled"))));
        }
        alertRuleMapper.updateById(rule);
        return R.ok();
    }

    public R<?> logs() {
        return R.ok(sysLogMapper.selectList(new LambdaQueryWrapper<SysLog>()
                .orderByDesc(SysLog::getCreatedAt)
                .last("LIMIT 200")));
    }

    public R<?> reports() {
        return R.ok(forumPostReportMapper.selectList(new LambdaQueryWrapper<ForumPostReport>()
                .orderByDesc(ForumPostReport::getCreatedAt)
                .last("LIMIT 200")));
    }
}
