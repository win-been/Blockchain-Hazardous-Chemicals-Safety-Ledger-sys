# 基于WeBase的区块链农产品质量追溯系统 - 实现方案

## 技术栈
- 区块链：FISCO BCOS 2.x
- 中间件：WeBase-Front（合约部署/调用）
- 智能合约：Solidity
- 后端：SpringBoot 2.6 + MyBatis-Plus + MySQL
- 前端：Vue 3 + Vite + Element Plus + Pinia
- 认证：JWT

## 项目结构

```
product2/
├── contracts/                    # Solidity 智能合约
│   └── FarmTrace.sol            # 农产品溯源合约
├── backend/                      # SpringBoot 后端
│   ├── pom.xml
│   └── src/main/java/com/farm/trace/
│       ├── FarmTraceApplication.java
│       ├── config/
│       │   ├── CorsConfig.java
│       │   └── WebConfig.java
│       ├── controller/
│       │   ├── UserController.java
│       │   ├── TraceController.java
│       │   └── ChainController.java
│       ├── service/
│       │   ├── UserService.java
│       │   ├── TraceService.java
│       │   └── WeBaseService.java    # 调用WeBase接口
│       ├── entity/
│       │   ├── User.java
│       │   ├── FarmProduct.java
│       │   └── TraceRecord.java
│       ├── dto/
│       │   ├── LoginRequest.java
│       │   ├── TraceRequest.java
│       │   └── ApiResponse.java
│       ├── mapper/
│       │   ├── UserMapper.java
│       │   ├── FarmProductMapper.java
│       │   └── TraceRecordMapper.java
│       └── util/
│           └── JwtUtil.java
├── frontend/                     # Vue3 前端
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── router/index.js
│       ├── stores/user.js
│       ├── api/index.js
│       ├── views/
│       │   ├── Login.vue          # 登录
│       │   ├── Dashboard.vue      # 仪表盘
│       │   ├── ProductCreate.vue  # 创建产品批次
│       │   ├── TraceAdd.vue       # 溯源信息上链
│       │   ├── TraceQuery.vue     # 溯源查询
│       │   ├── ProductList.vue    # 产品列表
│       │   └── ChainInfo.vue      # 链上信息查看
│       └── styles/global.css
├── sql/
│   └── init.sql                  # 数据库初始化脚本
└── README.md
```

## 角色设计（6个角色）
| 角色 | 账号 | 功能 |
|------|------|------|
| 农户 | farmer01 | 创建产品批次、录入种植/采摘信息 |
| 加工企业 | processor01 | 录入加工信息 |
| 物流企业 | logistics01 | 录入物流运输信息 |
| 销售商 | seller01 | 录入销售信息 |
| 消费者 | consumer01 | 扫码/查询溯源信息 |
| 监管方 | regulator01 | 查看所有数据、录入质检信息 |

## 智能合约设计（Solidity）
- createProduct：创建农产品批次（农户）
- addPlantInfo：添加种植信息（农户）
- addProcessInfo：添加加工信息（加工企业）
- addLogisticsInfo：添加物流信息（物流企业）
- addSaleInfo：添加销售信息（销售商）
- addInspectionInfo：添加质检信息（监管方）
- queryProduct：查询产品完整溯源链
- getTraceHistory：获取溯源历史记录

## 核心流程
1. 农户创建产品批次 → 种植信息上链
2. 采摘后录入采摘信息 → 上链
3. 加工企业录入加工信息 → 上链
4. 监管方录入质检信息 → 上链
5. 物流企业录入运输信息 → 上链
6. 销售商录入销售信息 → 上链
7. 消费者扫码查询完整溯源链

## WeBase 调用方式
后端通过 HTTP 调用 WeBase-Front 的 RESTful API：
- POST /trans/handle：发送交易（合约调用）
- POST /contract/deploy：部署合约

## 实现步骤
1. 编写 Solidity 智能合约
2. 创建 MySQL 数据库表结构
3. 搭建 SpringBoot 后端（含 WeBase 对接）
4. 搭建 Vue3 前端
5. 前后端联调
