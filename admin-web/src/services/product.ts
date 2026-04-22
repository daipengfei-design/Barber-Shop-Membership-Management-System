import api from './api'

// 分页响应接口定义
export interface PageResponse<T> {
  list: T[];
  total: number;
}

// 产品分类接口定义
export interface ProductCategory {
  id?: number;
  name: string;
  parentId?: number;
  sortOrder?: number;
  status?: number;
  createTime?: string;
}

// 产品接口定义
export interface Product {
  id?: number;
  name: string;
  categoryId: number;
  description?: string;
  price: number;
  cost: number;
  stock: number;
  minStock: number;
  unit: string;
  barcode?: string;
  image?: string;
  status: number;
  sortOrder: number;
  created_at?: string;
  updated_at?: string;
}

// 产品库存记录接口定义
export interface InventoryRecord {
  id?: number;
  productId: number;
  type: number;
  quantity: number;
  beforeStock: number;
  afterStock: number;
  operatorId: number;
  description?: string;
  created_at?: string;
}

// 产品服务类
export class ProductService {
  /**
   * 产品管理
   */

  /**
   * 获取产品列表
   * @param params 查询参数
   */
  async getProducts(params?: any): Promise<PageResponse<Product>> {
    const res = await api.get('/product/list', { params })
    // 响应拦截器已经处理了后端的Result对象格式，直接返回data字段
    // 后端返回的是产品数组，需要转换为前端期望的分页格式
    console.log('getProducts response:', res) // 添加调试日志
    
    // 响应拦截器已经返回了Result.data，所以res直接是产品列表
    if (Array.isArray(res)) {
      return {
        list: res,
        total: res.length
      }
    }
    // 如果已经是分页格式，直接返回
    if (res && res.list) {
      return {
        list: res.list,
        total: res.total || res.list.length
      }
    }
    // 处理后端返回的records格式
    if (res && res.records) {
      return {
        list: res.records,
        total: res.total || res.records.length
      }
    }
    return {
      list: [],
      total: 0
    }
  }

  /**
   * 根据产品分类获取产品
   * @param categoryId 产品分类ID
   */
  async getProductsByCategory(categoryId: number): Promise<Product[]> {
    const res = await api.get(`/product/list/category/${categoryId}`)
    // 响应拦截器已经处理了后端的Result对象格式，直接返回data字段
    // 如果是数组，直接返回；如果不是数组，尝试获取list属性
    if (Array.isArray(res)) {
      return res
    }
    if (res && res.list) {
      return res.list
    }
    return []
  }

  /**
   * 添加产品
   * @param product 产品信息
   */
  async addProduct(product: Product): Promise<Product> {
    // 转换前端字段到后端字段
    const backendProduct = {
      ...product,
      costPrice: product.cost
    }
    const res = await api.post('/product', backendProduct)
    return res
  }

  /**
   * 更新产品
   * @param product 产品信息
   */
  async updateProduct(product: Product): Promise<Product> {
    // 转换前端字段名为后端字段名
    const backendProduct = {
      ...product,
      costPrice: product.cost // 前端使用cost，后端使用costPrice
    }
    delete backendProduct.cost // 删除前端字段名
    
    // 确保unit字段不为null或undefined，并设置默认值
    if (!backendProduct.unit) {
      backendProduct.unit = '个'
    }
    
    console.log('更新产品数据:', backendProduct) // 添加调试日志
    const res = await api.put('/product', backendProduct)
    return res
  }

  /**
   * 删除产品
   * @param id 产品ID
   */
  async deleteProduct(id: number): Promise<void> {
    return api.delete(`/product/${id}`)
  }

  /**
   * 获取产品分类列表
   */
  async getCategories(): Promise<ProductCategory[]> {
    const res = await api.get('/product-category')
    // 响应拦截器已经处理了后端的Result对象格式，直接返回data字段
    // 如果是数组，直接返回；如果不是数组，尝试获取list属性
    if (Array.isArray(res)) {
      return res
    }
    if (res && res.list) {
      return res.list
    }
    return []
  }

  /**
   * 添加产品分类
   * @param category 产品分类信息
   */
  async addCategory(category: ProductCategory): Promise<ProductCategory> {
    return api.post('/product-category', category)
  }

  /**
   * 更新产品分类
   * @param category 产品分类信息
   */
  async updateCategory(category: ProductCategory): Promise<ProductCategory> {
    return api.put('/product-category', category)
  }

  /**
   * 删除产品分类
   * @param id 产品分类ID
   */
  async deleteCategory(id: number): Promise<void> {
    return api.delete(`/product-category/${id}`)
  }

  /**
   * 根据ID获取产品分类信息（包括已删除的）
   * @param id 产品分类ID
   */
  async getCategoryById(id: number): Promise<ProductCategory | null> {
    try {
      const res = await api.get(`/product-category/${id}`)
      return res
    } catch (error) {
      console.error('获取分类信息失败:', error)
      return null
    }
  }

  /**
   * 更新产品状态
   * @param id 产品ID
   * @param status 产品状态
   */
  async updateProductStatus(id: number, status: number): Promise<Product> {
    return api.put('/product/status', { id, status })
  }

  /**
   * 根据状态获取产品
   * @param status 产品状态
   */
  async getProductsByStatus(status: number): Promise<Product[]> {
    const res = await api.get(`/product/list/status/${status}`)
    // 响应拦截器已经处理了后端的Result对象格式，直接返回data字段
    // 如果是数组，直接返回；如果不是数组，尝试获取list属性
    if (Array.isArray(res)) {
      return res
    }
    if (res && res.list) {
      return res.list
    }
    return []
  }
}

export default new ProductService()