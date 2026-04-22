# Redis在理发店会员管理系统中的技术文档

## 目录
1. [用户操作路径分析](#1-用户操作路径分析)
2. [Redis工作流程详解](#2-redis工作流程详解)
3. [技术架构说明](#3-技术架构说明)
4. [性能优化点](#4-性能优化点)
5. [异常处理机制](#5-异常处理机制)
6. [关键参数配置](#6-关键参数配置)

---

## 1. 用户操作路径分析

### 1.1 登录认证流程

**用户操作路径**：
1. 用户在前端输入用户名和密码
2. 前端发送POST请求到`/api/admin/user/login`
3. 后端验证用户凭据
4. 生成JWT token并返回给前端
5. 前端存储token到localStorage和Pinia状态管理
6. 前端调用`/api/permission/user-permissions`获取用户权限
7. 后端从缓存或数据库获取用户权限
8. 前端存储权限到localStorage和Pinia状态管理

**Redis参与环节**：
- 用户权限缓存：键格式为`user:permissions:{userId}`，缓存用户权限代码列表
- 权限树缓存：键为`permission:tree`，缓存系统完整权限树结构

### 1.2 权限验证流程

**用户操作路径**：
1. 用户访问需要权限的页面或API
2. 前端检查本地存储的权限列表
3. 前端发送带有Authorization头的API请求
4. 后端AuthInterceptor拦截器验证token
5. 后端PermissionInterceptor拦截器验证用户权限
6. 后端从缓存或数据库获取用户权限
7. 返回API响应

**Redis参与环节**：
- 用户权限缓存：快速获取用户权限代码
- 权限树缓存：用于权限验证时的上下文检查

### 1.3 权限管理流程

**用户操作路径**：
1. 管理员访问权限管理页面
2. 前端调用`/api/permission/tree`获取权限树
3. 后端从缓存或数据库获取权限树
4. 管理员添加/修改/删除权限
5. 前端发送相应API请求
6. 后端更新数据库并清除相关缓存

**Redis参与环节**：
- 权限树缓存：获取权限树结构
- 缓存清除：权限变更后清除权限树缓存和所有用户权限缓存

### 1.4 角色管理流程

**用户操作路径**：
1. 管理员访问角色管理页面
2. 前端调用`/api/role/list`获取角色列表
3. 管理员添加/修改/删除角色
4. 前端发送相应API请求
5. 后端更新数据库
6. 管理员分配角色权限
7. 前端调用`/api/role/{roleId}/permissions`
8. 后端更新数据库并清除相关缓存

**Redis参与环节**：
- 角色权限缓存：键格式为`role:permissions:{roleId}`
- 缓存清除：角色权限变更后清除相关缓存

### 1.5 用户管理流程

**用户操作路径**：
1. 管理员访问用户管理页面
2. 前端调用`/api/admin/user/list`获取用户列表
3. 管理员添加/修改/删除用户
4. 前端发送相应API请求
5. 后端更新数据库
6. 管理员分配用户角色
7. 前端调用相应API
8. 后端更新数据库并清除相关缓存

**Redis参与环节**：
- 用户权限缓存：用户角色变更后清除相关用户权限缓存

---

## 2. Redis工作流程详解

### 2.1 权限缓存工作流程

#### 权限树缓存流程

```mermaid
graph TD
    A[前端请求权限树] --> B[PermissionServiceImpl.getPermissionTree]
    B --> C{检查缓存是否存在}
    C -->|存在| D[从Redis获取权限树]
    C -->|不存在| E[从数据库查询权限树]
    E --> F[将权限树缓存到Redis]
    F --> G[返回权限树给前端]
    D --> G
```

**详细流程说明**：

1. **缓存读取**：
   - 缓存键：`permission:tree`
   - 缓存类型：String
   - 序列化方式：Jackson2JsonRedisSerializer
   - 过期时间：2小时

2. **缓存写入**：
   - 权限树从数据库查询后，立即写入Redis缓存
   - 使用`PermissionCacheService.cachePermissionTree()`方法
   - 设置2小时过期时间

3. **缓存清除**：
   - 权限添加/修改/删除时调用`deletePermissionTreeCache()`
   - 角色权限变更时调用`clearAllPermissionCache()`

#### 用户权限缓存流程

```mermaid
graph TD
    A[权限验证请求] --> B[PermissionServiceImpl.getPermissionCodesByUserId]
    B --> C{检查用户权限缓存}
    C -->|存在| D[从Redis获取用户权限]
    C -->|不存在| E[从数据库查询用户权限]
    E --> F[将用户权限缓存到Redis]
    F --> G[返回用户权限]
    D --> G
```

**详细流程说明**：

1. **缓存读取**：
   - 缓存键：`user:permissions:{userId}`
   - 缓存类型：String
   - 序列化方式：Jackson2JsonRedisSerializer
   - 过期时间：2小时

2. **缓存写入**：
   - 用户权限从数据库查询后，立即写入Redis缓存
   - 使用`PermissionCacheService.cacheUserPermissions()`方法
   - 设置2小时过期时间

3. **缓存清除**：
   - 用户角色变更时调用`clearUserPermissionCache(userId)`
   - 权限变更时调用`clearAllPermissionCache()`

#### 角色权限缓存流程

**详细流程说明**：

1. **缓存读取**：
   - 缓存键：`role:permissions:{roleId}`
   - 缓存类型：String
   - 序列化方式：Jackson2JsonRedisSerializer
   - 过期时间：2小时

2. **缓存写入**：
   - 角色权限从数据库查询后，立即写入Redis缓存
   - 使用`PermissionCacheService.cacheRolePermissions()`方法
   - 设置2小时过期时间

3. **缓存清除**：
   - 角色权限变更时调用`deleteRolePermissionsCache(roleId)`
   - 权限变更时调用`clearAllPermissionCache()`

### 2.2 缓存一致性保障

1. **写入策略**：
   - 采用Write-Through策略：写入数据库的同时更新缓存
   - 数据库操作成功后才更新缓存

2. **失效策略**：
   - 权限数据变更时主动清除相关缓存
   - 设置合理的过期时间作为兜底机制

3. **补偿机制**：
   - 缓存不可用时自动降级到数据库查询
   - 通过`isCacheAvailable()`方法检查Redis可用性

---

## 3. 技术架构说明

### 3.1 Redis在系统架构中的位置

```mermaid
graph TB
    subgraph "前端层"
        A[管理后台] --> B[请求拦截器]
        B --> C[认证状态管理]
    end
    
    subgraph "应用层"
        D[AuthInterceptor] --> E[PermissionInterceptor]
        E --> F[PermissionService]
        F --> G[PermissionCacheService]
    end
    
    subgraph "缓存层"
        G --> H[Redis]
    end
    
    subgraph "数据层"
        I[MySQL数据库]
    end
    
    A --> D
    G --> H
    F --> I
```

### 3.2 Redis与组件交互方式

1. **与应用服务器交互**：
   - 通过Spring Data Redis连接
   - 使用RedisTemplate进行操作
   - 配置连接池管理连接

2. **与数据库交互**：
   - 作为数据库的前置缓存
   - 减少数据库访问压力
   - 提高系统响应速度

3. **数据流转路径**：
   - 写入：应用 → 数据库 → Redis缓存
   - 读取：应用 → Redis缓存 → 数据库(缓存未命中时)

### 3.3 Redis数据结构设计

| 数据类型 | 键格式 | 值类型 | 用途 | 过期时间 |
|---------|--------|--------|------|----------|
| String | permission:tree | JSON字符串 | 权限树缓存 | 2小时 |
| String | user:permissions:{userId} | JSON字符串 | 用户权限缓存 | 2小时 |
| String | role:permissions:{roleId} | JSON字符串 | 角色权限缓存 | 2小时 |

---

## 4. 性能优化点

### 4.1 缓存策略优化

1. **缓存预热**：
   - 系统启动时预加载权限树到缓存
   - 用户首次登录时预加载用户权限

2. **缓存穿透防护**：
   - 缓存空值：避免频繁查询不存在的数据
   - 布隆过滤器：快速判断数据是否存在

3. **缓存击穿防护**：
   - 热点数据永不过期：如权限树
   - 互斥锁更新：防止缓存重建时的并发问题

4. **缓存雪崩防护**：
   - 随机过期时间：避免大量缓存同时过期
   - 多级缓存：本地缓存+Redis缓存

### 4.2 性能监控指标

1. **缓存命中率**：
   - 目标：90%以上
   - 监控方法：Redis INFO命令

2. **响应时间**：
   - 目标：缓存查询<10ms
   - 监控方法：APM工具

3. **内存使用率**：
   - 目标：<80%
   - 监控方法：Redis INFO命令

### 4.3 优化建议

1. **数据结构优化**：
   - 使用Hash结构存储用户权限，减少内存占用
   - 对权限树进行压缩存储

2. **连接池优化**：
   - 合理设置连接池大小
   - 监控连接池使用情况

3. **网络优化**：
   - 使用Pipeline批量操作
   - 开启压缩传输

---

## 5. 异常处理机制

### 5.1 Redis服务异常处理

1. **连接异常处理**：
   - 自动重连机制
   - 连接超时设置
   - 熔断机制

2. **降级策略**：
   ```java
   // 伪代码示例
   public List<String> getUserPermissions(Long userId) {
       try {
           // 尝试从缓存获取
           return permissionCacheService.getUserPermissions(userId);
       } catch (RedisConnectionException e) {
           // 降级到数据库查询
           log.warn("Redis连接异常，降级到数据库查询", e);
           return permissionDao.getUserPermissions(userId);
       }
   }
   ```

3. **容错机制**：
   - 缓存不可用时自动降级
   - 数据库查询失败时的错误处理
   - 超时处理机制

### 5.2 数据一致性保障

1. **最终一致性**：
   - 允许短暂的数据不一致
   - 通过过期时间保证最终一致

2. **强一致性场景**：
   - 权限变更时同步清除缓存
   - 使用分布式锁保证原子操作

3. **数据修复机制**：
   - 定期任务检查缓存一致性
   - 手动触发缓存刷新接口

### 5.3 监控告警

1. **关键指标监控**：
   - Redis连接状态
   - 缓存命中率
   - 响应时间
   - 错误率

2. **告警规则**：
   - Redis连接断开
   - 缓存命中率低于80%
   - 响应时间超过100ms

---

## 6. 关键参数配置

### 6.1 Redis连接配置

```yaml
# application.yml
spring:
  redis:
    host: localhost
    port: 6379
    database: 0
    timeout: 3000ms
    jedis:
      pool:
        max-active: 8      # 最大连接数
        max-wait: -1ms     # 最大等待时间
        max-idle: 8        # 最大空闲连接
        min-idle: 0        # 最小空闲连接
```

### 6.2 RedisTemplate配置

```java
@Configuration
@EnableCaching
public class RedisConfig {
    
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        
        // 设置String序列化器
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringRedisSerializer);
        template.setHashKeySerializer(stringRedisSerializer);
        
        // 设置Jackson序列化器
        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = 
            new Jackson2JsonRedisSerializer<>(Object.class);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        objectMapper.activateDefaultTyping(LazyLoadingAwareJavassistProxyFactory.class, ObjectMapper.DefaultTyping.NON_FINAL);
        jackson2JsonRedisSerializer.setObjectMapper(objectMapper);
        
        template.setValueSerializer(jackson2JsonRedisSerializer);
        template.setHashValueSerializer(jackson2JsonRedisSerializer);
        template.afterPropertiesSet();
        return template;
    }
    
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(2))  // 默认缓存过期时间2小时
            .disableCachingNullValues();     // 不缓存空值
        
        return RedisCacheManager.builder(factory)
            .cacheDefaults(config)
            .build();
    }
}
```

### 6.3 缓存参数配置

| 参数名 | 当前值 | 说明 | 建议值 |
|--------|--------|------|--------|
| 缓存过期时间 | 2小时 | 权限缓存过期时间 | 1-4小时，根据业务调整 |
| 最大连接数 | 8 | Redis连接池最大连接数 | 根据并发量调整 |
| 连接超时时间 | 3000ms | Redis连接超时时间 | 1000-5000ms |
| 最大等待时间 | -1ms | 获取连接最大等待时间 | -1(无限等待)或设置合理值 |
| 最大空闲连接 | 8 | 连接池最大空闲连接 | 与最大连接数相同 |
| 最小空闲连接 | 0 | 连接池最小空闲连接 | 2-5，保证快速响应 |

### 6.4 JVM参数建议

```bash
# 针对Redis客户端的JVM参数建议
-Xms2g -Xmx2g
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200
-XX:+DisableExplicitGC
-Dio.netty.allocator.type=pooled
-Dio.netty.recycler.maxCapacityPerThread=0
```

---

## 总结

Redis在理发店会员管理系统中主要承担权限数据的缓存功能，通过合理的缓存策略和异常处理机制，有效提升了系统的响应速度和用户体验。系统采用了多层缓存架构，实现了缓存与数据库之间的数据一致性保障，并提供了完善的降级策略确保系统高可用性。

通过本文档的详细说明，技术人员可以深入了解Redis在系统中的工作原理和配置方法，非技术人员也能理解Redis对系统性能提升的重要作用。