package com.barbershop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.barbershop.common.Result;
import com.barbershop.dto.ProductOrderDTO;
import com.barbershop.entity.OrderDetail;
import com.barbershop.entity.OrderInfo;
import com.barbershop.service.OrderDetailService;
import com.barbershop.service.OrderInfoService;
import com.barbershop.vo.OrderInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单控制器
 * 处理订单相关的HTTP请求
 */
@RestController
@RequestMapping("/order")
@CrossOrigin
public class OrderInfoController {

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private OrderDetailService orderDetailService;

    /**
     * 获取所有订单（分页）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param orderNo 订单编号（可选）
     * @param memberPhone 会员电话（可选）
     * @param status 订单状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 分页订单列表
     */
    @GetMapping("/list/page")
    public Result getOrderListPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String memberPhone,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        
        Page<OrderInfo> page = new Page<>(pageNum, pageSize);
        QueryWrapper<OrderInfo> queryWrapper = new QueryWrapper<>();
        
        // 添加查询条件
        if (orderNo != null && !orderNo.isEmpty()) {
            queryWrapper.like("order_no", orderNo);
        }
        if (memberPhone != null && !memberPhone.isEmpty()) {
            // 通过会员电话查询会员ID，再查询订单
            queryWrapper.inSql("member_id", "SELECT member_id FROM member WHERE phone LIKE '%" + memberPhone + "%'");
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        if (startDate != null) {
            queryWrapper.ge("create_time", startDate);
        }
        if (endDate != null) {
            queryWrapper.le("create_time", endDate);
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");
        
        IPage<OrderInfo> orderPage = orderInfoService.page(page, queryWrapper);
        
        // 转换为OrderInfoVO列表
        List<OrderInfoVO> orderVOList = new ArrayList<>();
        for (OrderInfo order : orderPage.getRecords()) {
            OrderInfoVO orderVO = orderInfoService.getOrderDetailWithMemberAndEmployee(order.getId());
            if (orderVO != null) {
                orderVOList.add(orderVO);
            }
        }
        
        // 构建返回结果
        IPage<OrderInfoVO> orderVOPage = new Page<>(pageNum, pageSize, orderPage.getTotal());
        orderVOPage.setRecords(orderVOList);
        
        return Result.success(orderVOPage);
    }

    /**
     * 根据会员ID获取订单
     * @param memberId 会员ID
     * @return 订单列表
     */
    @GetMapping("/list/member/{memberId}")
    public Result getOrdersByMemberId(@PathVariable Long memberId) {
        List<OrderInfo> orders = orderInfoService.getOrdersByMemberId(memberId);
        return Result.success(orders);
    }

    /**
     * 根据服务人员ID获取订单
     * @param staffId 服务人员ID
     * @return 订单列表
     */
    @GetMapping("/list/staff/{staffId}")
    public Result getOrdersByStaffId(@PathVariable Long staffId) {
        List<OrderInfo> orders = orderInfoService.getOrdersByStaffId(staffId);
        return Result.success(orders);
    }

    /**
     * 根据订单类型获取订单
     * @param orderType 订单类型：0-服务订单，1-产品订单，2-充值订单
     * @return 订单列表
     */
    @GetMapping("/list/type/{orderType}")
    public Result getOrdersByType(@PathVariable Integer orderType) {
        List<OrderInfo> orders = orderInfoService.getOrdersByType(orderType);
        return Result.success(orders);
    }

    /**
     * 根据订单状态获取订单
     * @param status 订单状态：0-待支付，1-已支付，2-已完成，3-已取消
     * @return 订单列表
     */
    @GetMapping("/list/status/{status}")
    public Result getOrdersByStatus(@PathVariable Integer status) {
        List<OrderInfo> orders = orderInfoService.getOrdersByStatus(status);
        return Result.success(orders);
    }



    /**
     * 根据订单编号获取订单
     * @param orderNo 订单编号
     * @return 订单信息
     */
    @GetMapping("/no/{orderNo}")
    public Result getOrderByNo(@PathVariable String orderNo) {
        OrderInfo order = orderInfoService.getOrderByNo(orderNo);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    /**
     * 根据日期范围获取订单
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 订单列表
     */
    @GetMapping("/list/date")
    public Result getOrdersByDateRange(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                       @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        List<OrderInfo> orders = orderInfoService.getOrdersByDateRange(startDate, endDate);
        return Result.success(orders);
    }

    /**
     * 根据ID获取订单详情（包含订单明细）
     * @param id 订单ID
     * @return 订单信息及明细
     */
    @GetMapping("/detail/{id}")
    public Result getOrderDetailById(@PathVariable Long id) {
        OrderInfoVO orderVO = orderInfoService.getOrderDetailWithMemberAndEmployee(id);
        if (orderVO == null) {
            return Result.error("订单不存在");
        }
        
        // 获取订单明细
        List<OrderDetail> orderDetails = orderDetailService.getByOrderId(id);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("order", orderVO);
        result.put("orderDetails", orderDetails);
        
        return Result.success(result);
    }

    /**
     * 根据ID获取订单详情（包含会员和员工信息）
     * @param id 订单ID
     * @return 订单详情信息
     */
    @GetMapping("/detail/vo/{id}")
    public Result getOrderDetailWithMemberAndEmployee(@PathVariable Long id) {
        OrderInfoVO orderVO = orderInfoService.getOrderDetailWithMemberAndEmployee(id);
        if (orderVO == null) {
            return Result.error("订单不存在");
        }
        
        // 获取订单明细
        List<OrderDetail> orderDetails = orderDetailService.getByOrderId(id);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("order", orderVO);
        result.put("orderDetails", orderDetails);
        
        return Result.success(result);
    }

    /**
     * 创建服务订单
     * @param orderInfo 订单信息
     * @return 操作结果
     */
    @PostMapping("/service")
    public Result createServiceOrder(@RequestBody OrderInfo orderInfo) {
        return orderInfoService.createServiceOrder(orderInfo);
    }

    /**
     * 创建产品订单
     * @param productOrderDTO 产品订单信息
     * @return 操作结果
     */
    @PostMapping("/product")
    public Result createProductOrder(@Valid @RequestBody ProductOrderDTO productOrderDTO) {
        return orderInfoService.createProductOrder(productOrderDTO);
    }

    /**
     * 创建充值订单
     * @param orderInfo 订单信息
     * @return 操作结果
     */
    @PostMapping("/recharge")
    public Result createRechargeOrder(@RequestBody OrderInfo orderInfo) {
        return orderInfoService.createRechargeOrder(orderInfo);
    }

    /**
     * 更新订单
     * @param orderInfo 订单信息
     * @return 操作结果
     */
    @PutMapping
    public Result updateOrder(@RequestBody OrderInfo orderInfo) {
        return orderInfoService.updateOrder(orderInfo);
    }

    /**
     * 删除订单
     * @param id 订单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result deleteOrder(@PathVariable Long id) {
        return orderInfoService.deleteOrder(id);
    }

    /**
     * 批量删除订单
     * @param ids 订单ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result batchDeleteOrder(@RequestBody List<Long> ids) {
        return orderInfoService.batchDeleteOrder(ids);
    }

    /**
     * 更新订单状态
     * @param id 订单ID
     * @param status 订单状态：0-待支付，1-已支付，2-已完成，3-已取消
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result updateOrderStatus(@RequestParam Long id, @RequestParam Integer status) {
        return orderInfoService.updateOrderStatus(id, status);
    }



    /**
     * 订单支付
     * @param orderId 订单ID
     * @param paymentMethod 支付方式：0-现金，1-微信，2-支付宝
     * @return 操作结果
     */
    @PutMapping("/pay")
    public Result payOrder(@RequestParam Long orderId, @RequestParam Integer paymentMethod) {
        return orderInfoService.payOrder(orderId, paymentMethod);
    }

    /**
     * 订单退款
     * @param orderId 订单ID
     * @return 操作结果
     */
    @PutMapping("/refund")
    public Result refundOrder(@RequestParam Long orderId) {
        return orderInfoService.refundOrder(orderId);
    }
}