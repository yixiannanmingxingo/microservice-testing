# 微服务架构下软件测试方法研究

课程论文《微服务架构下软件测试方法研究》配套代码与实验数据。

## 目录结构

```
├── services/               # 三个微服务源码（Spring Boot 2.7）
│   ├── user-service/       # 用户服务（提供者）
│   ├── order-service/      # 订单服务（消费者）
│   └── stock-service/      # 库存服务（提供者）
├── tests-mock/             # 方案A：Mock 隔离测试
├── tests-cdc/              # 方案B：CDC Pact 契约测试
├── defect-injection/       # API 破坏性变更注入脚本
├── experiment-results/     # 实验原始数据（CSV）
├── defects.json            # 50 个种子缺陷清单
└── ci/                     # CI/CD 流水线配置（Jenkinsfile）
```

## 数据集

| 文件 | 说明 |
|------|------|
| [defects.json](defects.json) | 50 个种子缺陷，含注入方式、期望结果 |
| [experiment-results/exp1-mock-vs-cdc.csv](experiment-results/exp1-mock-vs-cdc.csv) | 实验一：CDC vs Mock，10 类缺陷 × 3 次重复 |
| [experiment-results/exp2-pyramid.csv](experiment-results/exp2-pyramid.csv) | 实验二：传统金字塔 vs 重构金字塔，50 个缺陷 + 基线性能 |

CSV 文件头部有字段注释。所有缺陷注入所使用的 Git patch 文件位于 `defect-injection/branches/`。

## 环境要求

- JDK 17
- Maven 3.8+
- Docker（Testcontainers 需要）
- Kubernetes v1.28（部署用，可选）
- Pact Broker（CDC 契约管理；可选，Pact 支持离线文件模式）

## 快速运行

### 1. 启动微服务

```bash
cd services/user-service   && mvn spring-boot:run &
cd services/order-service  && mvn spring-boot:run &
cd services/stock-service  && mvn spring-boot:run &
```

### 2. 运行 Mock 测试（方案A）

```bash
mvn test -pl tests-mock
```

### 3. 运行 CDC 契约测试（方案B）

```bash
mvn test -pl tests-cdc
```

### 4. 缺陷注入

```bash
./defect-injection/inject.sh list          # 列出所有缺陷
./defect-injection/inject.sh apply B1      # 注入 B1（字段删除）
./defect-injection/inject.sh restore       # 恢复到基线版本
```
