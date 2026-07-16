# Mall 电商系统

一个基于 **Spring Boot 3 + Vue 3 + Element Plus** 的前后端分离电商系统，涵盖用户认证、商品管理、购物车、订单、支付、优惠券、秒杀、搜索等完整电商链路。

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.2.5 | 基础框架 |
| MyBatis-Plus | 3.5.6 | ORM |
| MySQL | 8.0 | 主数据库 |
| Redis | 7 | 缓存 / 分布式ID / 购物车 / 优惠券库存 |
| RabbitMQ | 3.x | 消息队列（订单超时取消） |
| Elasticsearch | 8.12 | 全文搜索 |
| Spring Security | 6.x | 认证鉴权 |
| JWT (jjwt) | 0.12.5 | Token 认证 |
| Knife4j | 4.4.0 | API 文档 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4 | 前端框架 |
| Vite | 5.x | 构建工具 |
| Element Plus | 2.6 | UI 组件库 |
| Pinia | 2.x | 状态管理 |
| Vue Router | 4.x | 路由管理 |
| Axios | 1.x | HTTP 请求 |

## 项目结构

```
mall/
├── pom.xml                    # Maven 父 POM
├── mall-common/                # 公共模块（统一响应、异常处理、JWT、Security）
├── mall-model/                 # 数据模型（实体、Mapper、ES Document）
├── mall-service/               # 业务逻辑（Service 层、RabbitMQ 配置、Lua 脚本）
├── mall-admin/                 # 后台管理 API（端口 8080）
├── mall-app/                   # 前台用户 API（端口 8081）
└── mall-ui/                    # Vue 3 前端项目（端口 5173）
```

## 功能模块

| 模块 | 后端 | 前端 | 核心技术点 |
|------|------|------|-----------|
| 用户认证 | JWT + Spring Security | 登录/注册页 | RBAC 权限模型，BCrypt 加密 |
| 商品管理 | SPU/SKU 分离设计 | 商品列表/详情页 | 树形分类、乐观锁库存扣减 |
| 购物车 | Redis Hash 存储 | 购物车页 | 缓存策略、合并逻辑 |
| 订单 | 状态机 + 事务 | 订单列表/详情页 | 状态机流转、Redis 分布式订单号 |
| 支付 | PaymentService 接口（模拟/支付宝可切换） | 支付流程 | 异步回调架构 |
| 优惠券 | Redis DECR 预扣减防超发 | 优惠券领取/使用 | 原子操作防并发 |
| 秒杀 | Lua 脚本原子扣减 + Guava RateLimiter | 秒杀页面 | 限流 + 分布式锁 |
| 搜索 | Elasticsearch 全文搜索 | 搜索/筛选/热词 | 倒排索引、相关性打分 |

## 快速开始

### 环境要求

- JDK 21+
- Node.js 20+
- Maven 3.8+
- Docker（用于部署 MySQL、Redis、RabbitMQ、Elasticsearch）

### 1. 启动基础设施

```bash
# MySQL
docker run -d --name mall-mysql -p 3307:3306 \
  -e MYSQL_ROOT_PASSWORD=mall123456 \
  -e MYSQL_DATABASE=mall \
  -v mall-mysql-data:/var/lib/mysql \
  mysql:8.0 --character-set-server=utf8mb4 --collation-server=utf8mb4_general_ci

# Redis
docker run -d --name mall-redis -p 6379:6379 redis:7-alpine

# RabbitMQ
docker run -d --name mall-rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management

# Elasticsearch
docker run -d --name mall-elasticsearch -p 9200:9200 \
  -e "discovery.type=single-node" \
  -e "xpack.security.enabled=false" \
  -e "ES_JAVA_OPTS=-Xms512m -Xmx512m" \
  elasticsearch:8.12.0
```

### 2. 初始化数据库

```bash
# 执行建表脚本（18张表 + 初始数据）
docker exec -i mall-mysql mysql -uroot -pmall123456 mall < mall-model/src/main/resources/db/init.sql
```

### 3. 启动后端

```bash
# 编译安装
mvn install -DskipTests

# 启动后台管理服务（端口 8080）
mvn spring-boot:run -pl mall-admin

# 启动前台用户服务（端口 8081）
mvn spring-boot:run -pl mall-app
```

### 4. 启动前端

```bash
cd mall-ui
npm install
npm run dev
```

访问地址：

| 服务 | 地址 |
|------|------|
| 前台页面 | http://localhost:5173 |
| 后台管理 | http://localhost:5173/admin |
| 后台 API 文档 | http://localhost:8080/doc.html |
| 前台 API 文档 | http://localhost:8081/doc.html |
| RabbitMQ 管理界面 | http://localhost:15672 (guest/guest) |

### 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123456 |
| 测试用户 | testuser | 123456 |

## 面试亮点

- **统一响应封装 + 全局异常处理**：工程规范，统一错误码体系
- **JWT + Redis 双重认证**：Token 存 Redis 支持强制失效
- **RBAC 权限模型**：用户-角色-菜单三级权限，@PreAuthorize 注解控制
- **SPU/SKU 商品模型**：标准电商数据建模，支持多规格
- **Redis 购物车**：Hash 结构存储，减少数据库压力
- **订单状态机**：Map 定义合法转换路径，防止非法状态跳转
- **乐观锁防超卖**：SQL 层 `WHERE stock >= quantity` CAS 控制
- **RabbitMQ 死信队列**：订单超时自动取消，比定时任务轮询高效
- **Redis INCR 分布式订单号**：全局唯一递增
- **Redis DECR 优惠券防超发**：原子预扣减 + 数据库异步落盘
- **Lua 脚本秒杀库存扣减**：保证多命令原子性
- **Guava RateLimiter 秒杀限流**：单机 QPS 控制
- **Elasticsearch 全文搜索**：倒排索引 + 多条件筛选 + 排序
- **Redis ZINCRBY 热词统计**：原子计数 + TOP N O(logN) 获取

## License

MIT
