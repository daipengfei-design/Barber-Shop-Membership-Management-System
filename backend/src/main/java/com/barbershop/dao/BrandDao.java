package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.Brand;
import org.apache.ibatis.annotations.Mapper;

/**
 * 品牌数据访问对象
 */
@Mapper
public interface BrandDao extends BaseMapper<Brand> {
}