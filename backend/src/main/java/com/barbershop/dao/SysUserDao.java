package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 系统用户数据访问层接口
 */
@Mapper
public interface SysUserDao extends BaseMapper<Map<String, Object>> {
    
    /**
     * 获取所有启用的用户（员工作为可预约员工）
     * @return 用户列表
     */
    @Select("SELECT user_id as userId, real_name as realName, phone FROM sys_user WHERE status = 1")
    List<Map<String, Object>> getAvailableUsers();
}