package com.elder.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.elder.health.entity.FamilyMessage;
import com.elder.health.entity.ForumMessage;
import com.elder.health.mapper.FamilyMessageMapper;
import com.elder.health.mapper.ForumMessageMapper;
import com.elder.health.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final ForumMessageMapper forumMessageMapper;
    private final FamilyMessageMapper familyMessageMapper;

    public R<?> unreadCount(Long userId) {
        Long forumCount = forumMessageMapper.selectCount(new LambdaQueryWrapper<ForumMessage>()
                .eq(ForumMessage::getUserId, userId)
                .eq(ForumMessage::getIsRead, 0));
        Long familyCount = familyMessageMapper.selectCount(new LambdaQueryWrapper<FamilyMessage>()
                .eq(FamilyMessage::getToId, userId)
                .eq(FamilyMessage::getIsRead, 0));
        int forumUnread = forumCount == null ? 0 : forumCount.intValue();
        int familyUnread = familyCount == null ? 0 : familyCount.intValue();
        return R.ok(Map.of(
                "count", forumUnread + familyUnread,
                "forum", forumUnread,
                "family", familyUnread
        ));
    }

    public R<?> list(Long userId, String type) {
        LambdaQueryWrapper<ForumMessage> wrapper = new LambdaQueryWrapper<ForumMessage>()
                .eq(ForumMessage::getUserId, userId)
                .eq(type != null && !type.isBlank(), ForumMessage::getMsgType, type)
                .orderByDesc(ForumMessage::getCreatedAt)
                .last("LIMIT 100");
        return R.ok(forumMessageMapper.selectList(wrapper));
    }

    public R<?> markRead(Long userId, Long id) {
        forumMessageMapper.update(null, new LambdaUpdateWrapper<ForumMessage>()
                .eq(ForumMessage::getId, id)
                .eq(ForumMessage::getUserId, userId)
                .set(ForumMessage::getIsRead, 1));
        return R.ok();
    }

    public R<?> markAllRead(Long userId) {
        forumMessageMapper.update(null, new LambdaUpdateWrapper<ForumMessage>()
                .eq(ForumMessage::getUserId, userId)
                .set(ForumMessage::getIsRead, 1));
        return R.ok();
    }

    public R<?> send(Long fromUserId, Map<String, Object> body) {
        Object toId = body.get("toId");
        if (toId == null) return R.fail(400, "缺少接收人");
        String content = String.valueOf(body.getOrDefault("content", "")).trim();
        if (content.isEmpty()) return R.fail(400, "消息内容不能为空");
        String type = String.valueOf(body.getOrDefault("type", "system"));
        if (!"like".equals(type) && !"comment".equals(type) && !"at".equals(type) && !"system".equals(type)) {
            type = "system";
        }
        ForumMessage message = new ForumMessage();
        message.setUserId(Long.valueOf(String.valueOf(toId)));
        message.setFromId(fromUserId);
        message.setMsgType(type);
        message.setContent(content);
        message.setIsRead(0);
        forumMessageMapper.insert(message);
        return R.ok(message);
    }

    public R<?> listFamilyMessages(Long userId) {
        return R.ok(familyMessageMapper.selectList(new LambdaQueryWrapper<FamilyMessage>()
                .and(w -> w.eq(FamilyMessage::getFromId, userId).or().eq(FamilyMessage::getToId, userId))
                .orderByDesc(FamilyMessage::getCreatedAt)
                .last("LIMIT 100")));
    }

    public R<?> sendFamilyMessage(Long fromUserId, Map<String, Object> body) {
        Object toId = body.get("toId");
        if (toId == null) return R.fail(400, "缺少接收人");
        String content = String.valueOf(body.getOrDefault("content", "")).trim();
        if (content.isEmpty()) return R.fail(400, "消息内容不能为空");

        FamilyMessage message = new FamilyMessage();
        message.setFromId(fromUserId);
        message.setToId(Long.valueOf(String.valueOf(toId)));
        message.setContent(content);
        message.setIsRead(0);
        familyMessageMapper.insert(message);
        return R.ok(message);
    }

    public R<?> markFamilyMessageRead(Long userId, Long id) {
        familyMessageMapper.update(null, new LambdaUpdateWrapper<FamilyMessage>()
                .eq(FamilyMessage::getId, id)
                .eq(FamilyMessage::getToId, userId)
                .set(FamilyMessage::getIsRead, 1));
        return R.ok();
    }
}

