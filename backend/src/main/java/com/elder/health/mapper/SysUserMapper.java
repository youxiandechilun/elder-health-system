package com.elder.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.elder.health.entity.*;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface SysUserMapper extends BaseMapper<SysUser> {
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser findByUsername(@Param("username") String username);

    @Select("SELECT * FROM sys_user WHERE uid = #{uid} LIMIT 1")
    SysUser findByUid(@Param("uid") String uid);

    @Select("SELECT u.* FROM sys_user u JOIN elder_family_binding b ON u.id = b.elder_id WHERE b.family_id = #{familyId}")
    List<SysUser> findEldersByFamilyId(@Param("familyId") Long familyId);

    @Select("SELECT u.* FROM sys_user u JOIN elder_family_binding b ON u.id = b.family_id WHERE b.elder_id = #{elderId}")
    List<SysUser> findFamiliesByElderId(@Param("elderId") Long elderId);
}
