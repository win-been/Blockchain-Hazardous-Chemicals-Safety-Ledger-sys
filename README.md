# 基于WeBase的区块链农产品质量追溯系统

## 项目简介

本系统基于 FISCO BCOS 联盟链 + WeBase 中间件，实现农产品从种植、采摘、加工、质检、物流到销售全流程的质量追溯。通过区块链不可篡改的特性，确保食品安全数据的真实可信。

## 技术栈

| 层级 | 技术 |
|------|------|
| 区块链 | FISCO BCOS 2.x |
| 中间件 | WeBase-Front |
| 智能合约 | Solidity 0.4.25 |
| 后端 | SpringBoot 2.6 + MyBatis-Plus + MySQL |
| 前端 | Vue 3 + Vite + Element Plus + Pinia |
| 认证 | JWT |

## 系统架构

```
┌─────────────┐     ┌──────────────┐     ┌─────────────────┐     ┌──────────────┐
│   Vue 前端   │────▶│ SpringBoot   │────▶│  WeBase-Front   │────▶│  FISCO BCOS  │
│  Element UI  │◀────│   后端服务    │◀────│    中间件        │◀────│   联盟链节点  │
└─────────────┘     └──────┬───────┘     └─────────────────┘     └──────────────┘
                           │
                    ┌──────▼───────┐
                    │    MySQL     │
                    │   离链存储    │
                    └──────────────┘
```

## 角色设计

| 角色 | 账号 | 密码 | 功能 |
|------|------|------|------|
| 农户 | farmer01 | 123456 | 创建产品批次、录入种植/采摘信息 |
| 加工企业 | processor01 | 123456 | 录入加工信息 |
| 物流企业 | logistics01 | 123456 | 录入物流运输信息 |
| 销售商 | seller01 | 123456 | 录入销售信息 |
| 消费者 | consumer01 | 123456 | 查询溯源信息 |
| 监管方 | regulator01 | 123456 | 查看所有数据、录入质检信息 |

## 核心功能

1. **产品批次创建**：农户创建新的农产品批次
2. **种植信息上链**：记录种植品种、肥料、农药等信息
3. **采摘信息上链**：记录采摘时间、数量
4. **加工信息上链**：记录加工方式、地点
5. **质检信息上链**：监管方录入检测结果
6. **物流信息上链**：记录运输方式、温度
7. **销售信息上链**：记录销售门店、价格
8. **消费者溯源查询**：输入批次ID查看完整溯源链

## 项目结构

```
product2/
├── contracts/              # Solidity 智能合约
│   └── FarmTrace.sol
├── backend/                # SpringBoot 后端
│   ├── pom.xml
│   └── src/main/java/com/farm/trace/
│       ├── FarmTraceApplication.java
│       ├── config/         # 配置类（CORS、拦截器）
│       ├── controller/     # 控制器
│       ├── service/        # 服务层（含WeBase调用）
│       ├── entity/         # 实体类
│       ├── dto/            # 数据传输对象
│       ├── mapper/         # MyBatis Mapper
│       └── util/           # 工具类（JWT）
├── frontend/               # Vue3 前端
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── views/          # 页面组件
│       ├── router/         # 路由
│       ├── stores/         # Pinia 状态管理
│       └── api/            # API 接口
├── sql/
│   └── init.sql            # 数据库初始化
└── README.md
```

## 部署运行

### 1. 环境要求

- JDK 1.8+
- Maven 3.6+
- Node.js 16+
- MySQL 5.7+
- FISCO BCOS 2.x 网络
- WeBase-Front 已部署

### 2. 数据库初始化

```bash
mysql -u root -p < sql/init.sql
```

### 3. 部署智能合约

1. 登录 WeBase 管理平台
2. 进入「合约管理」→「合约IDE」
3. 新建合约，粘贴 `contracts/FarmTrace.sol` 内容
4. 编译并部署合约
5. 记录合约地址，填入后端 `application.yml` 的 `webase.contract-address`

### 4. 启动后端

```bash
cd backend
mvn clean package -DskipTests
java -jar target/farm-trace-backend-1.0.0.jar
```

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

访问 http://localhost:5180

## 智能合约说明

合约 `FarmTrace.sol` 主要方法：

| 方法 | 说明 |
|------|------|
| createProduct | 创建农产品批次（仅农户） |
| addTraceInfo | 添加溯源信息（各角色） |
| getProduct | 查询产品信息 |
| getTraceRecords | 获取溯源记录 |
| getTraceCount | 获取溯源记录数 |
| getProductCount | 获取产品总数 |

## WeBase 接口调用

后端通过 HTTP 调用 WeBase-Front 的 `/WeBASE-Front/trans/handle` 接口：

```json
{
  "groupId": 1,
  "user": "用户地址",
  "contractName": "FarmTrace",
  "contractAddress": "合约地址",
  "funcName": "createProduct",
  "funcParam": ["FARM-2025-001", "有机苹果", "水果", "重庆北碚", "farmer01"],
  "contractAbi": [...]
}
```
