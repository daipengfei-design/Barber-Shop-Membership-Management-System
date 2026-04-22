package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.ServiceCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 服务类别DAO接口
 * 用于对服务类别表进行数据库操作
 */
@Mapper
public interface ServiceCategoryDao extends BaseMapper<ServiceCategory> {

    /**
     * 查询所有顶级服务类别
     * @return 顶级服务类别列表
     */
    List<ServiceCategory> selectTopCategories();

    /**
     * 根据父类别ID查询子类别列表
     * @param parentId 父类别ID
     * @return 子类别列表
     */
    List<ServiceCategory> selectByParentId(Long parentId);

    /**
     * 查询所有启用的服务类别
     * @return 启用的服务类别列表
     */
    List<ServiceCategory> selectEnabledCategories();
}