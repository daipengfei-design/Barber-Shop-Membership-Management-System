package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.OrderInfo;
import com.barbershop.vo.OrderInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 订单DAO接口
 * 用于对订单表进行数据库操作
 */
@Mapper
public interface OrderInfoDao extends BaseMapper<OrderInfo> {

    /**
     * 根据会员ID查询订单列表
     * @param memberId 会员ID
     * @return 订单列表
     */
    List<OrderInfo> selectByMemberId(Long memberId);

    /**
     * 根据服务人员ID查询订单列表
     * @param staffId 服务人员ID
     * @return 订单列表
     */
    List<OrderInfo> selectByStaffId(Long staffId);

    /**
     * 根据订单类型查询订单列表
     * @param orderType 订单类型：0-服务订单，1-产品订单，2-充值订单
     * @return 订单列表
     */
    List<OrderInfo> selectByOrderType(Integer orderType);

    /**
     * 根据状态查询订单列表
     * @param status 订单状态：1-待支付，2-已支付，3-已完成，4-已取消
     * @return 订单列表
     */
    List<OrderInfo> selectByStatus(Integer status);

    /**
     * 根据订单编号查询订单信息
     * @param orderNo 订单编号
     * @return 订单信息
     */
    OrderInfo selectByOrderNo(String orderNo);

    /**
     * 更新订单状态
     * @param id 订单ID
     * @param status 订单状态
     * @return 更新结果
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 根据日期范围查询订单列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 订单列表
     */
    List<OrderInfo> selectByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    /**
     * 查询订单详情（包含会员和员工信息）
     * @param id 订单ID
     * @return 订单详情
     */
    OrderInfoVO selectOrderDetailWithMemberAndEmployee(@Param("id") Long id);
}