package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.ServiceItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 服务项目DAO接口
 * 用于对服务项目表进行数据库操作
 */
@Mapper
public interface ServiceItemDao extends BaseMapper<ServiceItem> {

    /**
     * 批量更新服务项目状态
     * @param ids 服务项目ID列表
     * @param status 状态：0-下架，1-上架
     * @return 更新结果
     */
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);
}