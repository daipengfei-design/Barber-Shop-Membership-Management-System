import api from './api'

// 促销活动类型接口
interface Promotion {
  id?: number
  name: string
  type: number
  description: string
  discount?: number
  minSpend?: number
  discountAmount?: number
  applyScope: number
  startTime: string
  endTime: string
  status: number
  createTime?: string
  updateTime?: string
  productIds?: number[]
  serviceIds?: number[]
}

// 促销活动服务
const promotionService = {
  // 获取所有促销活动列表
  getAllPromotions(): Promise<Promotion[]> {
    return api.get('/promotion/list')
      .then(res => Array.isArray(res) ? res : [])
      .catch(() => [])
  },

  // 获取当前生效的促销活动列表
  getActivePromotions(): Promise<Promotion[]> {
    return api.get('/promotion/active')
      .then(res => Array.isArray(res) ? res : [])
      .catch(() => [])
  },

  // 获取促销活动详情
  getPromotionDetail(id: number): Promise<Promotion> {
    return api.get(`/promotion/detail/${id}`)
  },

  // 添加促销活动
  addPromotion(promotion: Promotion): Promise<void> {
    return api.post('/promotion/add', promotion)
  },

  // 更新促销活动
  updatePromotion(promotion: Promotion): Promise<void> {
    return api.put('/promotion/update', promotion)
  },

  // 删除促销活动
  deletePromotion(id: number): Promise<void> {
    return api.delete(`/promotion/delete/${id}`)
  },

  // 计算订单的促销优惠金额
  calculateDiscount(orderAmount: number): Promise<number> {
    return api.get(`/promotion/calculate-discount?orderAmount=${orderAmount}`)
      .then(res => typeof res === 'number' ? res : 0)
      .catch(() => 0)
  },

  // 获取促销活动详情（包含关联的产品和服务信息）
  getPromotionDetailWithAssociations(id: number): Promise<Promotion> {
    return api.get(`/promotion/detail-with-associations/${id}`)
  },

  // 保存促销活动及关联的产品/服务关系
  savePromotionWithAssociations(promotion: Promotion): Promise<void> {
    return api.post('/promotion/save-with-associations', promotion)
  },

  // 获取可用的产品和服务列表
  getAvailableProductsAndServices(): Promise<{products: any[], services: any[]}> {
    return api.get('/promotion/available-products-services')
  }
}

export default promotionService