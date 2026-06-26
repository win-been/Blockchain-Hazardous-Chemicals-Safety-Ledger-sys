# 区块链农产品质量追溯系统 - 部署运行指南

## 项目改进概述

### 🎨 UI/UX 全面升级

#### 1. 设计系统重构
- **Codeforge 风格工作台**：参考 Magic UI Codeforge 的浅色网格、细边框和蓝色主操作
- **字体系统**：标题使用 Fraunces/DM Serif Display 衬线字体，正文使用 Inter
- **圆角与阴影**：8px 克制圆角卡片，轻量化阴影系统
- **玻璃拟态效果**：backdrop-filter 模糊背景

#### 2. 动画与交互
- **粒子背景系统**：蓝色动态粒子连线效果
- **悬停效果**：卡片 hover 提升、阴影增强
- **页面过渡**：fade-slide 转场动画
- **脉冲动画**：区块链状态指示器

#### 3. 组件优化
- **Dashboard**：
  - 欢迎语与快捷操作
  - 统计卡片带趋势指标
  - 可视化流程时间线
  - 技术栈展示卡片
  
- **Login**：
  - 左右分栏布局
  - 粒子背景动画
  - 品牌展示区
  - 快速测试账户卡片

- **ProductCreate**：
  - 分区表单设计
  - 眉标徽章
  - 斜体强调标题
  - 成功弹窗带复制功能

- **TraceQuery**：
  - 产品摘要卡片
  - 时间线可视化
  - 二维码生成功能
  - 导出报告按钮

- **ProductList**：
  - 表情符号类别图标
  - 筛选条件组合
  - 二维码快捷查看
  - 空状态引导

- **TraceAdd**：
  - 产品信息预览卡片
  - 动态表单字段
  - 角色权限提示
  - 上链结果反馈

#### 4. 响应式优化
- 移动端适配
- 平板端布局调整
- 窗口大小响应

### 🔧 功能增强

#### 1. 二维码功能
- 产品溯源二维码生成
- 二维码下载功能
- 扫码查询支持

#### 2. 数据可视化
- 统计数据趋势
- 流程进度展示
- 角色色彩区分

#### 3. 交互优化
- 快捷操作入口
- 复制哈希功能
- 表单重置功能
- 关联页面跳转

### 🐛 逻辑修复

#### 1. 状态流转
- 状态顺序校验
- 角色权限控制
- 操作类型限制

#### 2. 数据关联
- 产品与溯源记录关联
- 用户与操作记录关联
- 页面跳转携带参数

#### 3. 错误处理
- 统一错误提示
- 表单验证优化
- 网络超时处理

---

## 环境准备

### 1. 基础环境
```bash
JDK 1.8+
Maven 3.6+
Node.js 16+
MySQL 5.7+
```

### 2. 区块链环境
- FISCO BCOS 2.x 节点
- WeBase-Front 中间件

---

## 部署步骤

### 1. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source sql/init.sql

# 验证
USE farm_trace;
SHOW TABLES;
SELECT * FROM sys_user;
```

### 2. 智能合约部署

1. 登录 WeBase 管理平台
2. 进入「合约管理」→「合约IDE」
3. 新建合约，粘贴 `contracts/FarmTrace.sol` 内容
4. 编译并部署合约
5. 记录合约地址

### 3. 后端配置

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/farm_trace?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 你的密码

webase:
  front-url: http://你的IP:5002
  group-id: 1
  user-address: 你的用户地址
  contract-name: FarmTrace
  contract-address: 你的合约地址
```

### 4. 启动后端

```bash
cd backend
mvn clean package -DskipTests
java -jar target/farm-trace-backend-1.0.0.jar
```

后端启动在 `http://localhost:8080`

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端启动在 `http://localhost:5180`

---

## 测试账户

| 角色 | 账号 | 密码 | 功能 |
|------|------|------|------|
| 农户 | farmer01 | 123456 | 创建产品批次、录入种植/采摘信息 |
| 加工企业 | processor01 | 123456 | 录入加工信息 |
| 物流企业 | logistics01 | 123456 | 录入物流运输信息 |
| 销售商 | seller01 | 123456 | 录入销售信息 |
| 消费者 | consumer01 | 123456 | 查询溯源信息 |
| 监管方 | regulator01 | 123456 | 查看所有数据、录入质检信息 |

---

## 测试流程

### 完整溯源链路测试

1. **农户登录** (farmer01)
   - 创建产品批次：`FARM-2025-001`
   - 录入种植信息
   - 录入采摘信息

2. **加工企业登录** (processor01)
   - 查询产品：`FARM-2025-001`
   - 录入加工信息

3. **监管方登录** (regulator01)
   - 查询产品：`FARM-2025-001`
   - 录入质检信息

4. **物流企业登录** (logistics01)
   - 查询产品：`FARM-2025-001`
   - 录入物流信息

5. **销售商登录** (seller01)
   - 查询产品：`FARM-2025-001`
   - 录入销售信息

6. **消费者登录** (consumer01)
   - 溯源查询：`FARM-2025-001`
   - 查看完整链路
   - 生成二维码

---

## 技术架构

```
┌─────────────┐     ┌──────────────┐     ┌─────────────────┐     ┌──────────────┐
│   Vue 3     │────▶│ Spring Boot  │────▶│  WeBase-Front   │────▶│  FISCO BCOS  │
│  前端界面    │◀────│   后端 API    │◀────│    中间件        │◀────│   联盟链      │
└─────────────┘     └──────┬───────┘     └─────────────────┘     └──────────────┘
                           │
                    ┌──────▼───────┐
                    │    MySQL     │
                    │   离链存储    │
                    └──────────────┘
```

### 前端技术栈
- Vue 3 + Vite
- Element Plus
- Pinia (状态管理)
- Vue Router
- Axios
- QRCode.js

### 后端技术栈
- Spring Boot 3
- MyBatis-Plus
- MySQL
- JWT 认证
- Apache HttpClient 5

### 区块链技术栈
- FISCO BCOS 2.x
- Solidity 0.4.25
- WeBase-Front

---

## 常见问题

### 1. 前端无法连接后端
- 检查后端是否启动成功
- 检查 `vite.config.js` 代理配置
- 查看浏览器控制台错误

### 2. 后端无法连接 WeBase
- 检查 WeBase-Front 是否启动
- 检查 `application.yml` 配置
- 查看后端日志

### 3. 智能合约调用失败
- 检查合约地址是否正确
- 检查用户地址是否正确
- 查看 WeBase 日志

### 4. 数据库连接失败
- 检查 MySQL 是否启动
- 检查数据库账号密码
- 检查数据库是否已创建

---

## 性能优化建议

1. **前端**
   - 启用 Gzip 压缩
   - 图片懒加载
   - 路由懒加载
   - CDN 加速

2. **后端**
   - 连接池优化
   - 缓存机制
   - 异步处理
   - 日志级别调整

3. **数据库**
   - 索引优化
   - 查询优化
   - 定期清理
   - 主从分离

---

## 后续优化方向

### 功能增强
- [ ] PDF 溯源报告导出
- [ ] 数据可视化图表（ECharts）
- [ ] 消息通知系统
- [ ] 文件上传（产品图片、检测报告）
- [ ] 批量导入功能
- [ ] 数据导出功能

### 性能优化
- [ ] Redis 缓存
- [ ] 分页加载优化
- [ ] WebSocket 实时通知
- [ ] 前端虚拟滚动

### 安全增强
- [ ] 图形验证码
- [ ] 双因素认证
- [ ] 操作审计日志
- [ ] 权限细粒度控制

---

## 联系方式

如有问题，请查看：
- 项目文档：`README.md`
- 计划文档：`PLAN.md`
- 合约源码：`contracts/FarmTrace.sol`
