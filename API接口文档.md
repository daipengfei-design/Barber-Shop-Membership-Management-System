# 理发店会员管理系统 API 接口文档

## 1. 管理员用户管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /admin/user/login | POST | username: string (必填) 用户名<br>password: string (必填) 密码 | 200: 登录成功<br>401: 用户名或密码错误 | `{"code": 200, "message": "success", "data": {"token": "string", "user": {"id": "long", "username": "string", "name": "string"}}}` |
| /admin/user/current | GET | 无 | 200: 获取成功<br>401: 未登录 | `{"code": 200, "message": "success", "data": {"id": "long", "username": "string", "name": "string"}}` |
| /admin/user | POST | body: AdminUser 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /admin/user | PUT | body: AdminUser 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /admin/user/{id} | DELETE | id: long (路径参数) 用户ID | 200: 删除成功<br>404: 用户不存在 | `{"code": 200, "message": "success", "data": null}` |
| /admin/user/{id} | GET | id: long (路径参数) 用户ID | 200: 获取成功<br>404: 用户不存在 | `{"code": 200, "message": "success", "data": {"id": "long", "username": "string", "name": "string"}}` |
| /admin/user/list | GET | username: string (可选) 用户名<br>phone: string (可选) 手机号<br>status: integer (可选) 状态<br>page: integer (默认: 1) 页码<br>size: integer (默认: 10) 每页大小 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"records": [AdminUser], "total": "long", "pages": "integer"}}` |
| /admin/user/password | PUT | oldPassword: string (必填) 旧密码<br>newPassword: string (必填) 新密码 | 200: 更新成功<br>400: 密码错误 | `{"code": 200, "message": "success", "data": null}` |
| /admin/user/upload/avatar | POST | file: MultipartFile (必填) 头像文件 | 200: 上传成功<br>400: 上传失败 | `{"code": 200, "message": "success", "data": {"avatarUrl": "string"}}` |

## 2. 预约管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /appointment/my | GET | 无 | 200: 获取成功<br>401: 未登录 | `{"code": 200, "message": "success", "data": [Appointment]}` |
| /appointment/list | GET | memberId: long (可选) 会员ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [AppointmentVO]}` |
| /appointment/list/member/{memberId} | GET | memberId: long (路径参数) 会员ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Appointment]}` |
| /appointment/list/staff/{employeeId} | GET | employeeId: long (路径参数) 员工ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Appointment]}` |
| /appointment/list/status/{status} | GET | status: integer (路径参数) 预约状态 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Appointment]}` |
| /appointment/list/payment/{paymentStatus} | GET | paymentStatus: integer (路径参数) 支付状态 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Appointment]}` |
| /appointment/{id} | GET | id: long (路径参数) 预约ID | 200: 获取成功<br>404: 预约不存在 | `{"code": 200, "message": "success", "data": AppointmentVO}` |
| /appointment/create | POST | body: Appointment 对象 | 200: 创建成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /appointment/update | PUT | body: Appointment 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /appointment/delete/{id} | DELETE | id: long (路径参数) 预约ID | 200: 删除成功<br>404: 预约不存在 | `{"code": 200, "message": "success", "data": null}` |
| /appointment/batch | DELETE | body: List<Long> 预约ID列表 | 200: 批量删除成功 | `{"code": 200, "message": "success", "data": null}` |
| /appointment/status | PUT | id: long (必填) 预约ID<br>status: integer (必填) 预约状态 | 200: 更新成功<br>404: 预约不存在 | `{"code": 200, "message": "success", "data": null}` |
| /appointment/payment/status | PUT | id: long (必填) 预约ID<br>paymentStatus: integer (必填) 支付状态 | 200: 更新成功<br>404: 预约不存在 | `{"code": 200, "message": "success", "data": null}` |
| /appointment/check/availability | GET | employeeId: long (必填) 员工ID<br>appointmentDate: string (必填) 预约日期<br>startTime: string (可选) 开始时间<br>endTime: string (可选) 结束时间 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [string]}` |

## 3. 品牌管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /brand/list | GET | page: integer (默认: 1) 页码<br>pageSize: integer (默认: 10) 每页大小<br>keyword: string (可选) 关键词 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"records": [Brand], "total": "long", "pages": "integer"}}` |
| /brand/list/enabled | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Brand]}` |
| /brand/{id} | GET | id: long (路径参数) 品牌ID | 200: 获取成功<br>404: 品牌不存在 | `{"code": 200, "message": "success", "data": Brand}` |
| /brand | POST | body: Brand 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /brand | PUT | body: Brand 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /brand/{id} | DELETE | id: long (路径参数) 品牌ID | 200: 删除成功<br>404: 品牌不存在 | `{"code": 200, "message": "success", "data": null}` |

## 4. 优惠券管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /coupon/available | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Coupon]}` |
| /coupon/available/{memberId} | GET | memberId: long (路径参数) 会员ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Coupon]}` |
| /coupon/receive | POST | memberId: long (必填) 会员ID<br>couponId: long (必填) 优惠券ID | 200: 领取成功<br>400: 领取失败 | `{"code": 200, "message": "success", "data": null}` |
| /coupon/member/{memberId} | GET | memberId: long (路径参数) 会员ID<br>useStatus: integer (可选) 使用状态 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [MemberCoupon]}` |
| /coupon/use | POST | memberCouponId: long (必填) 会员优惠券ID<br>orderId: long (必填) 订单ID | 200: 使用成功<br>400: 使用失败 | `{"code": 200, "message": "success", "data": null}` |
| /coupon/check | GET | memberCouponId: long (必填) 会员优惠券ID<br>orderAmount: double (必填) 订单金额 | 200: 检查成功 | `{"code": 200, "message": "success", "data": boolean}` |
| /coupon/add | POST | body: Coupon 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /coupon/update | PUT | body: Coupon 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /coupon/delete/{id} | DELETE | id: long (路径参数) 优惠券ID | 200: 删除成功<br>404: 优惠券不存在 | `{"code": 200, "message": "success", "data": null}` |

## 5. 会员管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /member/register | POST | phone: string (必填) 手机号<br>password: string (必填) 密码 | 200: 注册成功<br>400: 注册失败 | `{"code": 200, "message": "success", "data": {"token": "string", "member": Member}}` |
| /member/login | POST | phone: string (必填) 手机号<br>password: string (必填) 密码 | 200: 登录成功<br>401: 手机号或密码错误 | `{"code": 200, "message": "success", "data": {"token": "string", "member": Member}}` |
| /member/wxLogin | POST | code: string (必填) 微信登录码 | 200: 登录成功<br>400: 登录失败 | `{"code": 200, "message": "success", "data": {"token": "string", "member": Member}}` |
| /member/current | GET | 无 | 200: 获取成功<br>401: 未登录 | `{"code": 200, "message": "success", "data": {"member": Member}}` |
| /member/detail/{id} | GET | id: long (路径参数) 会员ID | 200: 获取成功<br>404: 会员不存在 | `{"code": 200, "message": "success", "data": {"member": Member}}` |
| /member/phone/{phone} | GET | phone: string (路径参数) 手机号 | 200: 获取成功<br>404: 会员不存在 | `{"code": 200, "message": "success", "data": {"member": Member}}` |
| /member/memberNo/{memberNo} | GET | memberNo: string (路径参数) 会员卡号 | 200: 获取成功<br>404: 会员不存在 | `{"code": 200, "message": "success", "data": {"member": Member}}` |
| /member/openId/{openId} | GET | openId: string (路径参数) 微信OpenID | 200: 获取成功<br>404: 会员不存在 | `{"code": 200, "message": "success", "data": {"member": Member}}` |
| /member/add | POST | body: Member 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /member/update | PUT | body: Member 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /member/password | PUT | oldPassword: string (必填) 旧密码<br>newPassword: string (必填) 新密码 | 200: 更新成功<br>400: 密码错误 | `{"code": 200, "message": "success", "data": null}` |
| /member/resetPassword | POST | phone: string (必填) 手机号<br>newPassword: string (必填) 新密码<br>code: string (必填) 验证码 | 200: 重置成功<br>400: 重置失败 | `{"code": 200, "message": "success", "data": null}` |
| /member/delete/{id} | DELETE | id: long (路径参数) 会员ID | 200: 删除成功<br>404: 会员不存在 | `{"code": 200, "message": "success", "data": null}` |
| /member/batchDelete | DELETE | body: List<Long> 会员ID列表 | 200: 批量删除成功 | `{"code": 200, "message": "success", "data": null}` |
| /member/freeze | PUT | id: long (必填) 会员ID<br>status: integer (必填) 状态 | 200: 更新成功<br>404: 会员不存在 | `{"code": 200, "message": "success", "data": null}` |
| /member/list | GET | name: string (可选) 会员姓名<br>phone: string (可选) 手机号<br>memberNo: string (可选) 会员卡号<br>levelId: long (可选) 会员等级ID<br>status: integer (可选) 状态<br>page: integer (默认: 1) 页码<br>size: integer (默认: 10) 每页大小 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"records": [Member], "total": "long", "pages": "integer"}}` |
| /member/recharge | POST | memberId: long (必填) 会员ID<br>amount: BigDecimal (必填) 充值金额 | 200: 充值成功<br>400: 充值失败 | `{"code": 200, "message": "success", "data": null}` |
| /member/consume | POST | memberId: long (必填) 会员ID<br>amount: BigDecimal (必填) 消费金额<br>points: integer (必填) 积分 | 200: 消费成功<br>400: 消费失败 | `{"code": 200, "message": "success", "data": null}` |
| /member/tag/{tag} | GET | tag: string (路径参数) 标签 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"members": [Member]}}` |
| /member/upgrade | POST | memberId: long (必填) 会员ID<br>newLevel: integer (必填) 新等级 | 200: 升级成功<br>400: 升级失败 | `{"code": 200, "message": "success", "data": null}` |
| /member/upload/avatar | POST | file: MultipartFile (必填) 头像文件 | 200: 上传成功<br>400: 上传失败 | `{"code": 200, "message": "success", "data": {"avatarUrl": "string"}}` |

## 6. 会员等级管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /member-level/list | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [MemberLevel]}` |
| /member-level/{id} | GET | id: long (路径参数) 会员等级ID | 200: 获取成功<br>404: 会员等级不存在 | `{"code": 200, "message": "success", "data": MemberLevel}` |
| /member-level/points/{points} | GET | points: integer (路径参数) 积分值 | 200: 获取成功<br>404: 未找到对应等级 | `{"code": 200, "message": "success", "data": MemberLevel}` |
| /member-level/consume/{consumeAmount} | GET | consumeAmount: double (路径参数) 消费金额 | 200: 获取成功<br>404: 未找到对应等级 | `{"code": 200, "message": "success", "data": MemberLevel}` |
| /member-level/key/{levelKey} | GET | levelKey: string (路径参数) 等级标识 | 200: 获取成功<br>404: 会员等级不存在 | `{"code": 200, "message": "success", "data": MemberLevel}` |
| /member-level | POST | body: MemberLevel 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /member-level | PUT | body: MemberLevel 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /member-level/{id} | DELETE | id: long (路径参数) 会员等级ID | 200: 删除成功<br>404: 会员等级不存在 | `{"code": 200, "message": "success", "data": null}` |
| /member-level/batch | DELETE | body: List<Long> 会员等级ID列表 | 200: 批量删除成功 | `{"code": 200, "message": "success", "data": null}` |
| /member-level/status | PUT | id: long (必填) 会员等级ID<br>status: integer (必填) 状态 | 200: 更新成功<br>404: 会员等级不存在 | `{"code": 200, "message": "success", "data": null}` |

## 7. 订单管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /order/list/page | GET | pageNum: integer (默认: 1) 页码<br>pageSize: integer (默认: 10) 每页大小<br>orderNo: string (可选) 订单编号<br>memberPhone: string (可选) 会员电话<br>status: integer (可选) 订单状态<br>startDate: Date (可选) 开始日期<br>endDate: Date (可选) 结束日期 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"records": [OrderInfoVO], "total": "long", "pages": "integer"}}` |
| /order/list/member/{memberId} | GET | memberId: long (路径参数) 会员ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [OrderInfo]}` |
| /order/list/staff/{staffId} | GET | staffId: long (路径参数) 服务人员ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [OrderInfo]}` |
| /order/list/type/{orderType} | GET | orderType: integer (路径参数) 订单类型 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [OrderInfo]}` |
| /order/list/status/{status} | GET | status: integer (路径参数) 订单状态 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [OrderInfo]}` |
| /order/no/{orderNo} | GET | orderNo: string (路径参数) 订单编号 | 200: 获取成功<br>404: 订单不存在 | `{"code": 200, "message": "success", "data": OrderInfo}` |
| /order/list/date | GET | startDate: Date (必填) 开始日期<br>endDate: Date (必填) 结束日期 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [OrderInfo]}` |
| /order/detail/{id} | GET | id: long (路径参数) 订单ID | 200: 获取成功<br>404: 订单不存在 | `{"code": 200, "message": "success", "data": {"order": OrderInfoVO, "orderDetails": [OrderDetail]}}` |
| /order/detail/vo/{id} | GET | id: long (路径参数) 订单ID | 200: 获取成功<br>404: 订单不存在 | `{"code": 200, "message": "success", "data": {"order": OrderInfoVO, "orderDetails": [OrderDetail]}}` |
| /order/service | POST | body: OrderInfo 对象 | 200: 创建成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /order/product | POST | body: OrderInfo 对象 | 200: 创建成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /order/recharge | POST | body: OrderInfo 对象 | 200: 创建成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /order | PUT | body: OrderInfo 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /order/{id} | DELETE | id: long (路径参数) 订单ID | 200: 删除成功<br>404: 订单不存在 | `{"code": 200, "message": "success", "data": null}` |
| /order/batch | DELETE | body: List<Long> 订单ID列表 | 200: 批量删除成功 | `{"code": 200, "message": "success", "data": null}` |
| /order/status | PUT | id: long (必填) 订单ID<br>status: integer (必填) 订单状态 | 200: 更新成功<br>404: 订单不存在 | `{"code": 200, "message": "success", "data": null}` |
| /order/pay | PUT | orderId: long (必填) 订单ID<br>paymentMethod: integer (必填) 支付方式 | 200: 支付成功<br>400: 支付失败 | `{"code": 200, "message": "success", "data": null}` |
| /order/refund | PUT | orderId: long (必填) 订单ID | 200: 退款成功<br>400: 退款失败 | `{"code": 200, "message": "success", "data": null}` |

## 8. 权限管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /permission/list | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [SysPermission]}` |
| /permission/tree | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [SysPermission]}` |
| /permission/{id} | GET | id: long (路径参数) 权限ID | 200: 获取成功<br>404: 权限不存在 | `{"code": 200, "message": "success", "data": SysPermission}` |
| /permission | POST | body: SysPermission 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /permission | PUT | body: SysPermission 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /permission/{id} | DELETE | id: long (路径参数) 权限ID | 200: 删除成功<br>404: 权限不存在 | `{"code": 200, "message": "success", "data": null}` |
| /permission/role/{roleId} | GET | roleId: long (路径参数) 角色ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [SysPermission]}` |
| /permission/assign | POST | roleId: long (必填) 角色ID<br>permissionIds: List<Long> (必填) 权限ID列表 | 200: 分配成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /permission/user-permissions | GET | 无 | 200: 获取成功<br>401: 未登录 | `{"code": 200, "message": "success", "data": [string]}` |
| /permission/check | GET | permission: string (必填) 权限编码 | 200: 检查成功 | `{"code": 200, "message": "success", "data": boolean}` |

## 9. 产品分类管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /product-category | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [ProductCategory]}` |
| /product-category/{id} | GET | id: long (路径参数) 分类ID | 200: 获取成功<br>404: 分类不存在 | `{"code": 200, "message": "success", "data": ProductCategory}` |
| /product-category | POST | body: ProductCategory 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": ProductCategory}` |
| /product-category | PUT | body: ProductCategory 对象 | 200: 更新成功<br>404: 分类不存在 | `{"code": 200, "message": "success", "data": ProductCategory}` |
| /product-category/{id} | DELETE | id: long (路径参数) 分类ID | 200: 删除成功 | `{"code": 200, "message": "success", "data": null}` |

## 10. 产品管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /product/list | GET | page: integer (默认: 1) 页码<br>pageSize: integer (默认: 10) 每页大小<br>keyword: string (可选) 关键词<br>categoryId: long (可选) 分类ID<br>sortBy: string (可选) 排序字段<br>sortDesc: boolean (默认: false) 是否降序 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"records": [Product], "total": "long", "pages": "integer"}}` |
| /product/{id} | GET | id: long (路径参数) 产品ID | 200: 获取成功<br>404: 产品不存在 | `{"code": 200, "message": "success", "data": Product}` |
| /product/list/category/{categoryId} | GET | categoryId: long (路径参数) 类别ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Product]}` |
| /product/list/brand/{brandId} | GET | brandId: long (路径参数) 品牌ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Product]}` |
| /product/list/status/{status} | GET | status: integer (路径参数) 状态 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Product]}` |
| /product | POST | body: Product 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /product | PUT | body: Product 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /product/{id} | DELETE | id: long (路径参数) 产品ID | 200: 删除成功<br>404: 产品不存在 | `{"code": 200, "message": "success", "data": null}` |
| /product/batch | DELETE | body: List<Long> 产品ID列表 | 200: 批量删除成功 | `{"code": 200, "message": "success", "data": null}` |
| /product/status | PUT | id: long (必填) 产品ID<br>status: integer (必填) 状态 | 200: 更新成功<br>404: 产品不存在 | `{"code": 200, "message": "success", "data": null}` |

## 11. 促销活动管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /promotion/list | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Promotion]}` |
| /promotion/active | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [Promotion]}` |
| /promotion/detail/{id} | GET | id: long (路径参数) 促销活动ID | 200: 获取成功<br>404: 活动不存在 | `{"code": 200, "message": "success", "data": Promotion}` |
| /promotion/add | POST | body: Promotion 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /promotion/update | PUT | body: Promotion 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /promotion/delete/{id} | DELETE | id: long (路径参数) 促销活动ID | 200: 删除成功<br>404: 活动不存在 | `{"code": 200, "message": "success", "data": null}` |
| /promotion/calculate-discount | GET | orderAmount: double (必填) 订单金额 | 200: 计算成功 | `{"code": 200, "message": "success", "data": double}` |
| /promotion/list-page | GET | page: integer (必填) 页码<br>pageSize: integer (必填) 每页数量<br>type: string (可选) 活动类型 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"records": [Promotion], "total": "long", "pages": "integer"}}` |
| /promotion/detail-with-associations/{id} | GET | id: long (路径参数) 促销活动ID | 200: 获取成功<br>404: 活动不存在 | `{"code": 200, "message": "success", "data": Promotion}` |
| /promotion/save-with-associations | POST | body: Promotion 对象 (包含productIds和serviceIds字段) | 200: 保存成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /promotion/update-products/{promotionId} | PUT | promotionId: long (路径参数) 促销活动ID<br>productIds: List<Long> (必填) 产品ID列表 | 200: 更新成功<br>404: 活动不存在 | `{"code": 200, "message": "success", "data": null}` |
| /promotion/update-services/{promotionId} | PUT | promotionId: long (路径参数) 促销活动ID<br>serviceIds: List<Long> (必填) 服务ID列表 | 200: 更新成功<br>404: 活动不存在 | `{"code": 200, "message": "success", "data": null}` |
| /promotion/available-products-services | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"products": [Product], "services": [ServiceItem]}}` |

## 12. 角色管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /role/list | GET | page: integer (默认: 1) 页码<br>size: integer (默认: 10) 每页大小<br>extraParams: Map<String, Object> (可选) 额外参数 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"data": [Map<String, Object>], "total": "long"}}` |
| /role/{id} | GET | id: long (路径参数) 角色ID | 200: 获取成功<br>404: 角色不存在 | `{"code": 200, "message": "success", "data": Map<String, Object>}` |
| /role | POST | body: Map<String, Object> 角色信息 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /role | PUT | body: Map<String, Object> 角色信息 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /role/{id} | DELETE | id: long (路径参数) 角色ID | 200: 删除成功<br>404: 角色不存在 | `{"code": 200, "message": "success", "data": null}` |
| /role/{id}/permissions | GET | id: long (路径参数) 角色ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [long]}` |
| /role/{id}/permissions | POST | id: long (路径参数) 角色ID<br>permissionIds: List<Long> (必填) 权限ID列表 | 200: 分配成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |

## 13. 服务分类管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /service/category/list | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [ServiceCategory]}` |
| /service/category/list/enabled | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [ServiceCategory]}` |
| /service/category/list/top | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [ServiceCategory]}` |
| /service/category/list/parent/{parentId} | GET | parentId: long (路径参数) 父类别ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [ServiceCategory]}` |
| /service/category/{id} | GET | id: long (路径参数) 服务类别ID | 200: 获取成功<br>404: 类别不存在 | `{"code": 200, "message": "success", "data": ServiceCategory}` |
| /service/category | POST | body: ServiceCategory 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /service/category | PUT | body: ServiceCategory 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /service/category/{id} | DELETE | id: long (路径参数) 服务类别ID | 200: 删除成功<br>404: 类别不存在 | `{"code": 200, "message": "success", "data": null}` |
| /service/category/batch | DELETE | body: List<Long> 服务类别ID列表 | 200: 批量删除成功 | `{"code": 200, "message": "success", "data": null}` |
| /service/category/status | PUT | id: long (必填) 服务类别ID<br>status: integer (必填) 状态 | 200: 更新成功<br>404: 类别不存在 | `{"code": 200, "message": "success", "data": null}` |

## 14. 服务管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /service/hot | GET | limit: integer (默认: 6) 限制返回数量 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [ServiceItem]}` |

## 15. 服务项目管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /service/item/list | GET | page: integer (可选) 页码<br>pageSize: integer (可选) 每页数量<br>categoryId: long (可选) 分类ID<br>sort: string (可选) 排序字段<br>sortOrder: string (默认: desc) 排序方向<br>keyword: string (可选) 关键词<br>minPrice: integer (可选) 最低价格<br>maxPrice: integer (可选) 最高价格<br>minDuration: integer (可选) 最短时长<br>maxDuration: integer (可选) 最长时长 | 200: 获取成功 | `{"code": 200, "message": "success", "data": {"records": [ServiceItem], "total": "long", "pages": "integer"}}` |
| /service/item/list/category/{categoryId} | GET | categoryId: long (路径参数) 类别ID | 200: 获取成功 | `{"code": 200, "message": "success", "data": [ServiceItem]}` |
| /service/item/list/status/{status} | GET | status: integer (路径参数) 状态 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [ServiceItem]}` |
| /service/item/list/gender/{gender} | GET | gender: integer (路径参数) 适用性别 | 200: 获取成功 | `{"code": 200, "message": "success", "data": [ServiceItem]}` |
| /service/item/{id} | GET | id: long (路径参数) 服务项目ID | 200: 获取成功<br>404: 项目不存在 | `{"code": 200, "message": "success", "data": ServiceItem}` |
| /service/item | POST | body: ServiceItem 对象 | 200: 添加成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /service/item | PUT | body: ServiceItem 对象 | 200: 更新成功<br>400: 参数错误 | `{"code": 200, "message": "success", "data": null}` |
| /service/item/{id} | DELETE | id: long (路径参数) 服务项目ID | 200: 删除成功<br>404: 项目不存在 | `{"code": 200, "message": "success", "data": null}` |
| /service/item/batch | DELETE | body: List<Long> 服务项目ID列表 | 200: 批量删除成功 | `{"code": 200, "message": "success", "data": null}` |
| /service/item/status | PUT | id: long (必填) 服务项目ID<br>status: integer (必填) 状态 | 200: 更新成功<br>404: 项目不存在 | `{"code": 200, "message": "success", "data": null}` |

## 16. 员工管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /staff | GET | name: string (可选) 姓名<br>employeeId: string (可选) 员工工号<br>position: string (可选) 职位<br>status: integer (可选) 状态<br>page: int (默认: 1) 页码<br>size: int (默认: 10) 每页大小 | 200: 获取成功<br>500: 获取失败 | `{"code": 200, "message": "success", "data": {"records": [Staff], "total": "long", "totalPages": "integer", "current": "integer", "size": "integer"}}` |
| /staff/{id} | GET | id: long (路径参数) 员工ID | 200: 获取成功<br>404: 员工不存在<br>500: 获取失败 | `{"code": 200, "message": "success", "data": Staff}` |
| /staff | POST | body: Staff 对象 | 200: 添加成功<br>500: 添加失败 | `{"code": 200, "message": "success", "data": Staff}` |
| /staff/{id} | PUT | id: long (路径参数) 员工ID<br>body: Staff 对象 | 200: 更新成功<br>500: 更新失败 | `{"code": 200, "message": "success", "data": Staff}` |
| /staff/{id} | DELETE | id: long (路径参数) 员工ID | 200: 删除成功<br>500: 删除失败 | `{"code": 200, "message": "success", "data": null}` |
| /staff/check/employeeId | GET | employeeId: string (必填) 员工工号 | 200: 检查成功<br>500: 检查失败 | `{"code": 200, "message": "success", "data": boolean}` |
| /staff/check/phone | GET | phone: string (必填) 手机号 | 200: 检查成功<br>500: 检查失败 | `{"code": 200, "message": "success", "data": boolean}` |

## 17. 统计数据管理

| 接口路径 | 请求方法 | 请求参数 | 响应状态码 | 响应数据结构 |
|---------|---------|---------|-----------|-------------|
| /statistics/dashboard | GET | days: integer (默认: 7) 天数 | 200: 获取成功<br>500: 获取失败 | `{"code": 200, "message": "success", "data": {"memberCount": "long", "orderCount": "long", "revenue": "double", "appointmentCount": "long"}}` |
| /statistics/members | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": StatisticsDto.MemberStatistics}` |
| /statistics/appointments | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": StatisticsDto.AppointmentStatistics}` |
| /statistics/orders | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": StatisticsDto.OrderStatistics}` |
| /statistics/products | GET | 无 | 200: 获取成功 | `{"code": 200, "message": "success", "data": StatisticsDto.ProductStatistics}` |

## 通用响应结构

所有API接口的响应都遵循以下通用结构：

```json
{
  "code": 200,          // 状态码
  "message": "success", // 响应消息
  "data": null          // 响应数据，类型根据接口而定
}
```

## 状态码说明

| 状态码 | 含义 |
|-------|------|
| 200 | 操作成功 |
| 400 | 参数错误或请求格式错误 |
| 401 | 未登录或登录已过期 |
| 403 | 无权限访问该资源 |
| 404 | 请求的资源不存在 |
| 500 | 服务器内部错误 |
