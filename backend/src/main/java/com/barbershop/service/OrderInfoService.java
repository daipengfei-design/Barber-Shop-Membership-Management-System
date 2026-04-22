package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.dto.ProductOrderDTO;
import com.barbershop.entity.OrderInfo;
import com.barbershop.vo.OrderInfoVO;
import com.barbershop.common.Result;

import java.util.Date;
import java.util.List;

/**
 * 订单服务接口
 * 定义订单相关的业务逻辑方法
 */
public interface OrderInfoService extends IService<OrderInfo> {

    /**
     * 获取所有订单
     * @return 订单列表
     */
    List<OrderInfo> getAllOrders();

    /**
     * 根据会员ID获取订单
     * @param memberId 会员ID
     * @return 订单列表
     */
    List<OrderInfo> getOrdersByMemberId(Long memberId);

    /**
     * 根据服务人员ID获取订单
     * @param staffId 服务人员ID
     * @return 订单列表
     */
    List<OrderInfo> getOrdersByStaffId(Long staffId);

    /**
     * 根据订单类型获取订单
     * @param orderType 订单类型：0-服务订单，1-产品订单，2-充值订单
     * @return 订单列表
     */
    List<OrderInfo> getOrdersByType(Integer orderType);

    /**
     * 根据订单状态获取订单
     * @param status 订单状态：0-待支付，1-已支付，2-已完成，3-已取消
     * @return 订单列表
     */
    List<OrderInfo> getOrdersByStatus(Integer status);

    

    /**
     * 根据订单编号获取订单
     * @param orderNo 订单编号
     * @return 订单信息
     */
    OrderInfo getOrderByNo(String orderNo);

    /**
     * 根据日期范围获取订单
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 订单列表
     */
    List<OrderInfo> getOrdersByDateRange(Date startDate, Date endDate);

    /**
     * 根据ID获取订单
     * @param id 订单ID
     * @return 订单信息
     */
    OrderInfo getOrderById(Long id);
    
    /**
     * 根据ID获取订单详情（包含会员和员工信息）
     * @param id 订单ID
     * @return 订单详情
     */
    OrderInfoVO getOrderDetailWithMemberAndEmployee(Long id);

    /**
     * 创建服务订单
     * @param orderInfo 订单信息
     * @return 操作结果
     */
    Result createServiceOrder(OrderInfo orderInfo);

    /**
     * 创建产品订单
     * @param productOrderDTO 产品订单信息
     * @return 操作结果
     */
    Result createProductOrder(ProductOrderDTO productOrderDTO);

    /**
     * 创建充值订单
     * @param orderInfo 订单信息
     * @return 操作结果
     */
    Result createRechargeOrder(OrderInfo orderInfo);

    /**
     * 更新订单
     * @param orderInfo 订单信息
     * @return 操作结果
     */
    Result updateOrder(OrderInfo orderInfo);

    /**
     * 删除订单
     * @param id 订单ID
     * @return 操作结果
     */
    Result deleteOrder(Long id);

    /**
     * 批量删除订单
     * @param ids 订单ID列表
     * @return 操作结果
     */
    Result batchDeleteOrder(List<Long> ids);

    /**
     * 更新订单状态
     * @param id 订单ID
     * @param status 订单状态：0-待支付，1-已支付，2-已完成，3-已取消
     * @return 操作结果
     */
    Result updateOrderStatus(Long id, Integer status);



    /**
     * 订单支付
     * @param orderId 订单ID
     * @param paymentMethod 支付方式：0-现金，1-微信，2-支付宝
     * @return 操作结果
     */
    Result payOrder(Long orderId, Integer paymentMethod);

    /**
     * 订单退款
     * @param orderId 订单ID
     * @return 操作结果
     */
    Result refundOrder(Long orderId);
}