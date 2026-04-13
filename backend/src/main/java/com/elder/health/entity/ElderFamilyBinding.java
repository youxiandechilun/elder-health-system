package com.elder.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("elder_family_binding")
public class ElderFamilyBinding {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long elderId;
    private Long familyId;
    private LocalDateTime bindingAt;
}
