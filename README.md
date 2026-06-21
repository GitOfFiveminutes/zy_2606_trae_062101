# 社区临时停车互助系统

## 项目简介

一个基于 Spring Boot + Vue 3 的社区临时停车互助系统，用于解决老旧小区或城中村停车位紧张导致的挪车问题。车主可以登记临时停车信息并生成停车码，被堵车主可以通过扫描停车码或输入车牌号发起挪车请求。

## 技术栈

### 后端
- Spring Boot 3.2.0
- Spring Data JPA
- Spring Security Crypto（密码加密）
- JWT（身份认证）
- H2 Database（开发环境，内置数据库）
- MySQL（生产环境）
- Lombok
- Validation

### 前端
- Vue 3 + Vite
- Vue Router 4
- Pinia（状态管理）
- Vant 4（UI组件库）
- Axios（HTTP请求）
- qrcode（二维码生成）

## 功能模块

### 1. 用户注册与登录
- 手机号注册登录
- JWT 令牌认证
- 一个账户可绑定多辆车

### 2. 车辆管理
- 车辆绑定（车牌号、车型、颜色）
- 车辆信息编辑
- 车辆删除

### 3. 临时停车登记
- 选择车辆进行停车登记
- 设置预计停留时长、联系电话、停车位置
- 生成唯一停车码和二维码
- 结束停车

### 4. 挪车请求
- 扫码挪车（通过停车码）
- 车牌号挪车
- 记录请求位置和联系方式

### 5. 挪车响应与记录
- 车主响应（已出发、5分钟内到达、无法挪车）
- 收到的请求列表
- 发起的请求列表
- 请求详情查看
- 数据权限：用户仅能查看与自己相关的挪车记录

## 项目结构

```
.
├── backend/                    # 后端项目
│   ├── src/main/java/com/community/parking/
│   │   ├── common/            # 通用类
│   │   ├── config/            # 配置类
│   │   ├── controller/        # 控制器
│   │   ├── dto/               # 数据传输对象
│   │   ├── entity/            # 实体类
│   │   ├── exception/         # 异常处理
│   │   ├── interceptor/       # 拦截器
│   │   ├── repository/        # 数据访问层
│   │   ├── service/           # 业务逻辑层
│   │   │   └── impl/
│   │   ├── util/              # 工具类
│   │   └── vo/                # 视图对象
│   ├── src/main/resources/
│   │   └── application.yml    # 配置文件
│   └── pom.xml
│
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/               # API 接口
│   │   ├── router/            # 路由配置
│   │   ├── stores/            # 状态管理
│   │   ├── styles/            # 全局样式
│   │   ├── utils/             # 工具函数
│   │   ├── views/             # 页面组件
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
│
└── docs/
    └── init.sql               # 数据库初始化脚本
```

## 快速开始

### 后端启动

1. 进入后端目录
   ```bash
   cd backend
   ```

2. 编译运行
   ```bash
   mvn spring-boot:run
   ```

   或打包后运行
   ```bash
   mvn clean package
   java -jar target/parking-assist-0.0.1-SNAPSHOT.jar
   ```

3. 后端服务运行在 http://localhost:8080

4. H2 控制台：http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:parkingdb`
   - 用户名: `sa`
   - 密码: （空）

### 前端启动

1. 进入前端目录
   ```bash
   cd frontend
   ```

2. 安装依赖
   ```bash
   npm install
   ```

3. 启动开发服务器
   ```bash
   npm run dev
   ```

4. 前端运行在 http://localhost:5173

### 生产环境部署

1. 修改 `backend/src/main/resources/application.yml` 中的数据库配置为 MySQL
2. 执行 `docs/init.sql` 初始化数据库
3. 后端打包部署
4. 前端执行 `npm run build` 构建静态文件部署

## API 接口文档

### 用户模块
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/info` - 获取用户信息

### 车辆模块
- `GET /api/vehicle` - 获取我的车辆列表
- `POST /api/vehicle` - 添加车辆
- `GET /api/vehicle/{id}` - 获取车辆详情
- `PUT /api/vehicle/{id}` - 更新车辆
- `DELETE /api/vehicle/{id}` - 删除车辆

### 停车模块
- `POST /api/parking/register` - 登记停车
- `GET /api/parking/my` - 我的停车记录
- `GET /api/parking/scan/{code}` - 扫码查询停车信息
- `GET /api/parking/vehicle/{vehicleId}/active` - 获取车辆进行中的停车
- `PUT /api/parking/{id}/end` - 结束停车

### 挪车模块
- `POST /api/move/request` - 发起挪车请求
- `POST /api/move/respond/{id}` - 响应挪车请求
- `GET /api/move/received` - 收到的请求
- `GET /api/move/sent` - 发起的请求
- `GET /api/move/{id}` - 请求详情

## 使用说明

### 车主使用流程
1. 注册账号并登录
2. 添加车辆信息
3. 临时停车时，选择车辆进行停车登记
4. 系统生成停车码和二维码
5. 将停车码截图或打印放在挡风玻璃前

### 被堵车主使用流程
1. 扫描对方车辆上的停车码，或输入车牌号
2. 填写自己的位置和联系方式
3. 发起挪车请求
4. 系统通知车主
5. 等待车主响应

## 数据权限说明

- 用户只能查看和管理自己绑定的车辆
- 用户只能查看自己发起或收到的挪车请求
- 停车记录只能由所属用户操作
