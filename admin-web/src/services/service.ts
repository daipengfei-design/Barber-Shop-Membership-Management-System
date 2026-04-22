import api from './api'

// 服务类别接口定义
export interface ServiceCategory {
  id?: number;
  name: string;
  description?: string;
  sortOrder: number;
  status: number;
}

// 服务项目接口定义
export interface ServiceItem {
  id?: number;
  name: string;
  price: number;
  duration: number;
  categoryId: number;
  description?: string;
  status: number;
  sortOrder?: number; // 排序字段，前端使用
  createTime?: string;
  updateTime?: string;
}

// 辅助函数：将后端返回的服务项目数据转换为前端需要的格式
const mapServiceItemFromBackend = (backendItem: any): ServiceItem => {
  return {
    id: backendItem.id || 0,
    name: backendItem.name || '',
    price: Number(backendItem.price || 0),
    duration: backendItem.duration || 0,
    categoryId: backendItem.categoryId || 0,
    description: backendItem.description || '',
    status: backendItem.status ?? 1,
    sortOrder: typeof backendItem.sort === 'number' ? backendItem.sort : 1,
    createTime: backendItem.createTime ? new Date(backendItem.createTime).toISOString() : '',
    updateTime: backendItem.updateTime ? new Date(backendItem.updateTime).toISOString() : ''
  };
};

// 辅助函数：将前端服务项目数据转换为后端需要的格式
const mapServiceItemToBackend = (frontendItem: ServiceItem): any => {
  return {
    id: frontendItem.id, // 后端实体类中使用id字段，通过@TableId映射到数据库的service_id
    name: frontendItem.name, // 后端实体类中使用name字段，通过@TableField映射到数据库的service_name
    price: frontendItem.price,
    duration: frontendItem.duration,
    categoryId: frontendItem.categoryId,
    description: frontendItem.description,
    status: frontendItem.status
    // 注意：sortOrder字段只在前端使用，后端实体类没有该字段，因此不发送到后端
  };
};

// 辅助函数：将后端返回的服务类别数据转换为前端需要的格式
const mapServiceCategoryFromBackend = (backendCategory: any): ServiceCategory => {
  return {
    id: backendCategory.id || 0,
    name: backendCategory.name || '',
    description: backendCategory.description || '',
    // 注意：后端使用sort字段，前端使用sortOrder字段
    sortOrder: Array.isArray(backendCategory.sort) ? (backendCategory.sort[0] || 1) : (backendCategory.sort || 1),
    // 正确处理状态字段，只有undefined和null时才使用默认值1
    status: backendCategory.status ?? 1
  };
};

// 辅助函数：将前端服务类别数据转换为后端需要的格式
const mapServiceCategoryToBackend = (frontendCategory: ServiceCategory): any => {
  return {
    id: frontendCategory.id,
    name: frontendCategory.name,
    description: frontendCategory.description,
    // 注意：前端使用sortOrder字段，后端使用sort字段
    sort: frontendCategory.sortOrder,
    status: frontendCategory.status
  };
};

// 服务类
export class ServiceService {
  /**
   * 服务类别管理
   */

  /**
   * 获取服务类别列表
   */
  async getCategories(): Promise<ServiceCategory[]> {
    const res = await api.get('/service/category/list')
    return Array.isArray(res) ? res.map(mapServiceCategoryFromBackend) : []
  }

  /**
   * 添加服务类别
   * @param category 服务类别信息
   */
  async addCategory(category: ServiceCategory): Promise<ServiceCategory> {
    const res = await api.post('/service/category', mapServiceCategoryToBackend(category))
    return mapServiceCategoryFromBackend(res)
  }

  /**
   * 更新服务类别
   * @param category 服务类别信息
   */
  async updateCategory(category: ServiceCategory): Promise<ServiceCategory> {
    const res = await api.put('/service/category', mapServiceCategoryToBackend(category))
    return mapServiceCategoryFromBackend(res)
  }

  /**
   * 删除服务类别
   * @param id 服务类别ID
   */
  async deleteCategory(id: number): Promise<void> {
    await api.delete(`/service/category/${id}`)
  }

  /**
   * 服务项目管理
   */

  /**
   * 获取服务项目列表
   * @param params 查询参数
   */
  async getServiceItems(params?: any): Promise<any> {
    const query = { page: 1, pageSize: 100, ...(params || {}) }
    const res = await api.get('/service/item/list', { params: query })
    if (res && Array.isArray((res as any).records)) {
      return {
        list: (res as any).records.map(mapServiceItemFromBackend),
        total: (res as any).total || (res as any).records.length
      }
    }
    if (Array.isArray(res)) {
      return { list: res.map(mapServiceItemFromBackend), total: res.length }
    }
    return { list: [], total: 0 }
  }

  /**
   * 根据服务类别获取服务项目
   * @param categoryId 服务类别ID
   */
  async getServiceItemsByCategory(categoryId: number): Promise<ServiceItem[]> {
    const res = await api.get(`/service/item/category/${categoryId}`)
    return Array.isArray(res) ? res.map(mapServiceItemFromBackend) : []
  }

  /**
   * 添加服务项目
   * @param service 服务项目信息
   */
  async addServiceItem(service: ServiceItem): Promise<ServiceItem> {
    const res = await api.post('/service/item', mapServiceItemToBackend(service))
    return mapServiceItemFromBackend(res)
  }

  /**
   * 更新服务项目
   * @param service 服务项目信息
   */
  async updateServiceItem(service: ServiceItem): Promise<ServiceItem> {
    const res = await api.put('/service/item', mapServiceItemToBackend(service))
    return mapServiceItemFromBackend(res)
  }

  /**
   * 删除服务项目
   * @param id 服务项目ID
   */
  async deleteServiceItem(id: number): Promise<void> {
    await api.delete(`/service/item/${id}`)
  }
  
  /**
   * 更新服务项目状态
   * @param id 服务项目ID
   * @param status 新状态
   */
  async updateServiceItemStatus(id: number, status: number): Promise<void> {
    await api.put(`/service/item/status`, null, {
      params: {
        id,
        status
      }
    })
  }
}

export default new ServiceService()