import api from './api'

// 订单类型接口定义
export interface Order {
  id?: number;
  orderNumber: string;
  memberId: number;
  staffId: number;
  totalPrice: number;
  payAmount: number;
  discount: number;
  payType: number;
  status: number;
  remark?: string;
  createTime?: string;
  updateTime?: string;
  items?: OrderItem[];
  payments?: OrderPayment[];
  // 新增会员信息字段
  memberName?: string;
  memberPhone?: string;
  cashierName?: string;
}

// 订单项目接口定义
export interface OrderItem {
  id?: number;
  orderId: number;
  type: number; // 1: 服务, 2: 产品
  itemId: number;
  itemName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  notes?: string;
}

// 订单支付记录接口定义
export interface OrderPayment {
  id?: number;
  orderId: number;
  amount: number;
  paymentMethod: number;
  transactionId?: string;
  created_at?: string;
}

// 辅助函数：将后端返回的订单数据转换为前端需要的格式
const mapOrderFromBackend = (backendOrder: any): Order => {
  return {
    id: backendOrder.id || 0,
    orderNumber: backendOrder.orderNo || '', // 后端是orderNo，前端是orderNumber
    memberId: backendOrder.memberId || 0,
    staffId: backendOrder.staffId || backendOrder.employeeId || 0, // 后端可能是employeeId
    totalPrice: backendOrder.totalAmount || 0, // 后端是totalAmount，前端是totalPrice
    payAmount: backendOrder.payAmount || backendOrder.actualAmount || 0, // 后端可能是actualAmount
    discount: backendOrder.discountAmount || 0, // 后端是discountAmount，前端是discount
    payType: backendOrder.payType || backendOrder.paymentMethod || 1, // 后端可能是paymentMethod
    status: backendOrder.status || 1,
    remark: backendOrder.remark || '',
    createTime: backendOrder.createTime ? new Date(backendOrder.createTime).toISOString() : '',
    updateTime: backendOrder.updateTime ? new Date(backendOrder.updateTime).toISOString() : '',
    items: backendOrder.items || [],
    payments: backendOrder.payments || [],
    // 映射会员信息字段
    memberName: backendOrder.memberName || '',
    memberPhone: backendOrder.memberPhone || '',
    cashierName: backendOrder.cashierName || ''
  };
};

// 辅助函数：将前端订单数据转换为后端需要的格式
const mapOrderToBackend = (frontendOrder: Order): any => {
  return {
    orderId: frontendOrder.id, // 后端是orderId，前端是id
    orderNo: frontendOrder.orderNumber, // 前端是orderNumber，后端是orderNo
    memberId: frontendOrder.memberId,
    employeeId: frontendOrder.staffId, // 前端是staffId，后端是employeeId
    totalAmount: frontendOrder.totalPrice, // 前端是totalPrice，后端是totalAmount
    actualAmount: frontendOrder.payAmount, // 前端是payAmount，后端是actualAmount
    discountAmount: frontendOrder.discount, // 前端是discount，后端是discountAmount
    paymentMethod: frontendOrder.payType, // 前端是payType，后端是paymentMethod
    status: frontendOrder.status,
    remark: frontendOrder.remark
  };
};

// 订单服务类
export class OrderService {
  /**
   * 获取订单列表（分页）
   * @param params 查询参数
   */
  async getOrders(params?: any): Promise<{list: Order[], total: number}> {
    // 使用分页查询接口
    const res = await api.get('/order/list/page', { params })
    if (res && res.records) {
      // 转换列表中的每个订单数据
      return {
        list: res.records.map(mapOrderFromBackend),
        total: res.total || 0
      };
    }
    // 如果返回的是数组格式
    return {
      list: (res || []).map(mapOrderFromBackend),
      total: res.length || 0
    };
  }

  /**
   * 获取订单详情（包含订单明细）
   * @param id 订单ID
   */
  async getOrderDetail(id: number): Promise<{order: Order, orderDetails: OrderItem[]}> {
    const res = await api.get(`/order/detail/${id}`)
    
    // 转换订单数据
    const order = mapOrderFromBackend(res.order || res);
    
    // 转换订单明细数据
    let orderDetails: OrderItem[] = [];
    if (res.orderDetails && Array.isArray(res.orderDetails)) {
      orderDetails = res.orderDetails.map((detail: any) => ({
        id: detail.id || 0,
        orderId: detail.orderId || 0,
        type: detail.itemType || 0,
        itemId: detail.itemId || 0,
        itemName: detail.itemName || '',
        quantity: detail.quantity || 0,
        unitPrice: detail.price || 0,
        totalPrice: detail.subtotal || 0,
        notes: detail.notes || ''
      }));
    }
    
    return { order, orderDetails };
  }

  /**
   * 创建服务订单
   * @param order 订单信息
   */
  async createServiceOrder(order: Omit<Order, 'id' | 'orderNumber' | 'created_at' | 'updated_at'>): Promise<Order> {
    const res = await api.post('/order/service', mapOrderToBackend(order as Order))
    return mapOrderFromBackend(res)
  }

  /**
   * 创建产品订单
   * @param order 订单信息
   */
  async createProductOrder(order: Omit<Order, 'id' | 'orderNumber' | 'created_at' | 'updated_at'>): Promise<Order> {
    const res = await api.post('/order/product', mapOrderToBackend(order as Order))
    return mapOrderFromBackend(res)
  }

  /**
   * 创建充值订单
   * @param order 订单信息
   */
  async createRechargeOrder(order: Omit<Order, 'id' | 'orderNumber' | 'created_at' | 'updated_at'>): Promise<Order> {
    const res = await api.post('/order/recharge', mapOrderToBackend(order as Order))
    return mapOrderFromBackend(res)
  }

  /**
   * 更新订单状态
   * @param id 订单ID
   * @param status 订单状态
   */
  async updateOrderStatus(id: number, status: number): Promise<Order> {
    const res = await api.put('/order/status', { id, status })
    return mapOrderFromBackend(res)
  }

  /**
   * 删除订单
   * @param id 订单ID
   */
  async deleteOrder(id: number): Promise<void> {
    return api.delete(`/order/${id}`)
  }

  /**
   * 订单支付
   * @param orderId 订单ID
   * @param paymentMethod 支付方式
   */
  async payOrder(orderId: number, paymentMethod: number): Promise<Order> {
    const res = await api.put('/order/pay', { orderId, paymentMethod })
    return mapOrderFromBackend(res)
  }

  /**
   * 订单退款
   * @param orderId 订单ID
   */
  async refundOrder(orderId: number): Promise<Order> {
    const res = await api.put('/order/refund', { orderId })
    return mapOrderFromBackend(res)
  }
}

export default new OrderService()