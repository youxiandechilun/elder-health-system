package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("forum_channel_member")
public class ForumChannelMember {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long channelId;
    private Long userId;
    private LocalDateTime joinedAt;
}
