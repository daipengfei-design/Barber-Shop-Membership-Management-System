package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.common.Result;
import com.barbershop.dto.ProductOrderDTO;
import com.barbershop.entity.OrderInfo;
import com.barbershop.entity.OrderDetail;
import com.barbershop.entity.Product;
import com.barbershop.dao.OrderInfoDao;
import com.barbershop.service.OrderInfoService;
import com.barbershop.service.OrderDetailService;
import com.barbershop.service.ProductService;
import com.barbershop.vo.OrderInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 订单服务实现类
 * 实现订单相关的业务逻辑方法
 */
@Service
public class OrderInfoServiceImpl extends ServiceImpl<OrderInfoDao, OrderInfo> implements OrderInfoService {

    @Autowired
    private OrderInfoDao orderInfoMapper;
    
    @Autowired
    private OrderDetailService orderDetailService;
    
    @Autowired
    private ProductService productService;

    /**
     * 获取所有订单
     * @return 订单列表
     */
    @Override
    public List<OrderInfo> getAllOrders() {
        return orderInfoMapper.selectList(new QueryWrapper<>());
    }

    /**
     * 根据会员ID获取订单
     * @param memberId 会员ID
     * @return 订单列表
     */
    @Override
    public List<OrderInfo> getOrdersByMemberId(Long memberId) {
        return orderInfoMapper.selectList(new QueryWrapper<OrderInfo>().eq("member_id", memberId));
    }

    /**
     * 根据服务人员ID获取订单
     * @param staffId 服务人员ID
     * @return 订单列表
     */
    @Override
    public List<OrderInfo> getOrdersByStaffId(Long staffId) {
        return orderInfoMapper.selectList(new QueryWrapper<OrderInfo>().eq("staff_id", staffId));
    }

    /**
     * 根据订单类型获取订单
     * @param orderType 订单类型：0-服务订单，1-产品订单，2-充值订单
     * @return 订单列表
     */
    @Override
    public List<OrderInfo> getOrdersByType(Integer orderType) {
        return orderInfoMapper.selectList(new QueryWrapper<OrderInfo>().eq("order_type", orderType));
    }

    /**
     * 根据订单状态获取订单
     * @param status 订单状态：0-待支付，1-已支付，2-已完成，3-已取消
     * @return 订单列表
     */
    @Override
    public List<OrderInfo> getOrdersByStatus(Integer status) {
        return orderInfoMapper.selectList(new QueryWrapper<OrderInfo>().eq("status", status));
    }



    /**
     * 根据订单编号获取订单
     * @param orderNo 订单编号
     * @return 订单信息
     */
    @Override
    public OrderInfo getOrderByNo(String orderNo) {
        return orderInfoMapper.selectOne(new QueryWrapper<OrderInfo>().eq("order_no", orderNo));
    }

    /**
     * 根据日期范围获取订单
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 订单列表
     */
    @Override
    public List<OrderInfo> getOrdersByDateRange(Date startDate, Date endDate) {
        return orderInfoMapper.selectList(new QueryWrapper<OrderInfo>()
                .between("create_time", startDate, endDate));
    }

    /**
     * 根据ID获取订单
     * @param id 订单ID
     * @return 订单信息
     */
    @Override
    public OrderInfo getOrderById(Long id) {
        return orderInfoMapper.selectById(id);
    }

    /**
     * 根据ID获取订单详情（包含会员和员工信息）
     * @param id 订单ID
     * @return 订单详情信息
     */
    @Override
    public OrderInfoVO getOrderDetailWithMemberAndEmployee(Long id) {
        return orderInfoMapper.selectOrderDetailWithMemberAndEmployee(id);
    }

    /**
     * 创建服务订单
     * @param orderInfo 订单信息
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createServiceOrder(OrderInfo orderInfo) {
        return createOrder(orderInfo, 0); // 0-服务订单
    }

    /**
     * 创建产品订单
     * @param productOrderDTO 产品订单信息
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createProductOrder(ProductOrderDTO productOrderDTO) {
        // 1. 获取产品信息
        Product product = productService.getById(productOrderDTO.getProductId());
        if (product == null) {
            return Result.error("产品不存在");
        }
        
        // 2. 创建订单主记录
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setMemberId(productOrderDTO.getMemberId());
        orderInfo.setStaffId(productOrderDTO.getStaffId());
        
        // 生成订单编号
        String orderNo = generateOrderNo(1); // 1-产品订单
        orderInfo.setOrderNo(orderNo);
        orderInfo.setCreateTime(new Date());
        orderInfo.setUpdateTime(new Date());
        orderInfo.setOrderType(1); // 1-产品订单
        orderInfo.setStatus(1); // 1-待支付
        
        // 计算订单金额
        BigDecimal price = product.getPrice();
        BigDecimal quantity = new BigDecimal(productOrderDTO.getQuantity());
        BigDecimal totalAmount = price.multiply(quantity);
        
        orderInfo.setTotalAmount(totalAmount);
        orderInfo.setPayAmount(totalAmount);
        orderInfo.setDiscountAmount(BigDecimal.ZERO);
        orderInfo.setPayType(productOrderDTO.getPayType());
        orderInfo.setRemark(productOrderDTO.getRemark());
        
        // 插入订单
        orderInfoMapper.insert(orderInfo);
        
        // 3. 创建订单明细
        List<OrderDetail> orderDetails = new ArrayList<>();
        OrderDetail orderDetail = new OrderDetail();
        orderDetail.setOrderId(orderInfo.getId());
        orderDetail.setItemType(2); // 2-产品
        orderDetail.setItemId(product.getId());
        orderDetail.setItemName(product.getName());
        orderDetail.setQuantity(productOrderDTO.getQuantity());
        orderDetail.setPrice(product.getPrice());
        orderDetail.setSubtotal(totalAmount);
        
        orderDetails.add(orderDetail);
        
        // 批量插入订单明细
        orderDetailService.saveBatch(orderDetails);
        
        return Result.success("订单创建成功", orderInfo);
    }

    /**
     * 创建充值订单
     * @param orderInfo 订单信息
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createRechargeOrder(OrderInfo orderInfo) {
        return createOrder(orderInfo, 2); // 2-充值订单
    }

    /**
     * 创建订单的通用方法
     * @param orderInfo 订单信息
     * @param orderType 订单类型
     * @return 操作结果
     */
    private Result createOrder(OrderInfo orderInfo, Integer orderType) {
        // 生成订单编号
        String orderNo = generateOrderNo(orderType);
        orderInfo.setOrderNo(orderNo);
        orderInfo.setCreateTime(new Date());
        orderInfo.setUpdateTime(new Date());
        orderInfo.setOrderType(orderType);

        // 默认状态：待支付
        orderInfo.setStatus(1);

        // 插入订单
        orderInfoMapper.insert(orderInfo);

        return Result.success("订单创建成功", orderInfo);
    }

    /**
     * 生成订单编号
     * @param orderType 订单类型
     * @return 订单编号
     */
    private String generateOrderNo(Integer orderType) {
        // 订单类型前缀：S-服务订单，P-产品订单，R-充值订单
        String prefix = "S";
        if (orderType == 1) {
            prefix = "P";
        } else if (orderType == 2) {
            prefix = "R";
        }

        // 生成订单编号：前缀 + 时间戳 + 4位随机数
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return prefix + timestamp + random;
    }

    /**
     * 更新订单
     * @param orderInfo 订单信息
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateOrder(OrderInfo orderInfo) {
        orderInfo.setUpdateTime(new Date());
        orderInfoMapper.updateById(orderInfo);
        return Result.success("订单更新成功");
    }

    /**
     * 删除订单
     * @param id 订单ID
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteOrder(Long id) {
        orderInfoMapper.deleteById(id);
        return Result.success("订单删除成功");
    }

    /**
     * 批量删除订单
     * @param ids 订单ID列表
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchDeleteOrder(List<Long> ids) {
        orderInfoMapper.deleteBatchIds(ids);
        return Result.success("订单批量删除成功");
    }

    /**
     * 更新订单状态
     * @param id 订单ID
     * @param status 订单状态：0-待支付，1-已支付，2-已完成，3-已取消
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateOrderStatus(Long id, Integer status) {
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setId(id);
        orderInfo.setStatus(status);
        orderInfo.setUpdateTime(new Date());
        orderInfoMapper.updateById(orderInfo);
        return Result.success("订单状态更新成功");
    }



    /**
     * 订单支付
     * @param orderId 订单ID
     * @param paymentMethod 支付方式：1-现金，2-微信，3-支付宝，4-余额
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result payOrder(Long orderId, Integer paymentMethod) {
        OrderInfo orderInfo = orderInfoMapper.selectById(orderId);
        if (orderInfo == null) {
            return Result.error("订单不存在");
        }

        if (orderInfo.getStatus() >= 2) {
            return Result.error("订单已支付");
        }

        // 更新订单支付方式和状态
        orderInfo.setPayType(paymentMethod);
        orderInfo.setUpdateTime(new Date());
        
        // 已支付订单自动设置为已完成状态
        orderInfo.setStatus(2);

        orderInfoMapper.updateById(orderInfo);
        return Result.success("订单支付成功");
    }

    /**
     * 订单退款
     * @param orderId 订单ID
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result refundOrder(Long orderId) {
        OrderInfo orderInfo = orderInfoMapper.selectById(orderId);
        if (orderInfo == null) {
            return Result.error("订单不存在");
        }

        if (orderInfo.getStatus() == 1) {
            return Result.error("订单未支付，无需退款");
        }

        if (orderInfo.getStatus() == 3) {
            return Result.error("订单已取消，无需退款");
        }

        // 更新订单状态为已取消
        orderInfo.setStatus(3);
        orderInfo.setUpdateTime(new Date());
        orderInfoMapper.updateById(orderInfo);
        
        // TODO: 会员余额退款逻辑
        
        return Result.success("订单退款成功");
    }
}