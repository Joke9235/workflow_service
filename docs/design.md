# workflow-service 设计文档

## 1. 项目概述

基于 Activiti 5.22.0 的工作流引擎服务，采用 Maker-Checker 审批模型。

**技术栈：** Spring Boot 2.7.18 / MyBatis-Plus 3.5.5 / MySQL / Activiti 5.22.0 / Spring Cloud OpenFeign + Sleuth

---

## 2. 模块结构

```
workflow-service/
├── pom.xml                              # 根 POM（依赖版本管理）
├── workflow-service-interface/          # 接口模块：DTO、常量、枚举
│   └── src/main/java/com/example/workflow/
│       ├── constant/
│       │   ├── ErrorCode.java           # 通用错误码
│       │   ├── ErrorCodeDict.java       # 错误码接口
│       │   ├── ProcessStatus.java       # 流程实例状态（DB 存 INT）
│       │   ├── ProcessType.java         # 工作流类型 → processDefinitionKey 映射
│       │   ├── SysInfo.java             # 系统信息（模块 ID）
│       │   └── TaskDefKey.java          # BPMN userTask id 常量
│       └── dto/
│           ├── req/                     # 请求 DTO
│           └── resp/                    # 响应 DTO
├── workflow-service-app/                # 主模块：Activiti 引擎 + 业务逻辑
│   └── src/main/java/com/example/workflow/
│       ├── activiti/
│       │   ├── Deployment.java          # 定时扫描部署 BPMN
│       │   └── listener/
│       │       └── WkflTaskListener.java # 任务监听器（自动更新 wkfl_process_info）
│       ├── config/
│       │   ├── ActivitiConfig.java      # Activiti 引擎手动配置
│       │   ├── SwaggerConfig.java       # Swagger 文档
│       │   └── WebMvcConfig.java        # Web 配置
│       ├── controller/
│       │   └── ProcessController.java   # REST API（薄层，纯委托）
│       ├── dal/
│       │   ├── dao/WkflProcessInfoDao.java   # MyBatis-Plus BaseMapper
│       │   ├── po/WkflProcessInfoPo.java     # 实体
│       │   └── repo/WkflProcessInfoRepo.java # 数据访问层
│       ├── handler/                     # 通用框架：异常、响应包装、日志切面
│       ├── service/
│       │   ├── ProcessService.java      # 接口
│       │   └── impl/ProcessServiceImpl.java # 实现（@Transactional）
│       └── resources/
│           ├── application*.yml         # 多 Profile 配置
│           ├── db/schema.sql            # 建表 DDL
│           └── processes/*.bpmn20.xml   # BPMN 流程定义
```

---

## 3. 分层架构

```
Controller  ──参数校验、ResponseWrapper──▶ Service  ──@Transactional、业务编排──▶ Repo  ──LambdaQueryWrapper──▶ Dao (BaseMapper) ──▶ DB
                    │                              │                                    │
                    │                              │                                    └── wkfl_process_info 表 CRUD
                    │                              │
                    │                              ├── RuntimeService   (Activiti 引擎)
                    │                              ├── TaskService      (Activiti 引擎)
                    │                              └── RepositoryService(Activiti 引擎)
                    │
                    └── ProcessService 接口定义在 app 层，DTO 定义在 interface 层
```

**关键原则：**
- Controller 不写业务逻辑，只做校验 + 代理
- Service 加 `@Transactional`，编排 Activiti 操作 + 自定义表写入
- Repo 封装 MyBatis-Plus QueryWrapper，不暴露 Lambda 表达式到 Service
- 流程状态由 `WkflTaskListener` 通过 BPMN 事件自动维护，Service 不做重复更新

---

## 4. Activiti 配置（手动模式）

不使用 `activiti-spring-boot-starter-basic`，改为手动创建 `ProcessEngineFactoryBean`：

```java
@Configuration
public class ActivitiConfig {
    // SpringProcessEngineConfiguration
    //   - dbIdentityUsed = false        (不用 ACT_ID_* 表)
    //   - databaseSchemaUpdate = FALSE  (生产不自动更新表结构)
    //   - historyLevel = FULL
    // 显式注册: RepositoryService / RuntimeService / TaskService / HistoryService / ManagementService
}
```

**依赖排除：** `activiti-engine` 排除内置 mybatis，避免与 MyBatis-Plus 冲突。

---

## 5. 流程部署（定时扫描）

`Deployment.java` 通过 `@Scheduled(fixedRate=60000)` 每分钟扫描 `{tmpdir}/deployment/` 目录。

**文件命名规则：** `{name}_v{version}.bpmn20.xml`（例：`makerChecker_v1.bpmn20.xml`）

解析逻辑：文件名前缀作为 deploymentName + BPMN 内 process id，`enableDuplicateFiltering()` 防重，部署后删除源文件。

---

## 6. BPMN 流程设计（makerChecker）

```
start → MakerProcess[${maker}] → CheckerApprove[${checker}] → ApprovalResult[排他网关]
                                         ├── Pass    → End
                                         ├── Reject  → End
                                         └── Return  → 回到 MakerProcess
```

**状态转换（action 变量驱动）：**

| action   | 状态           | 流转 |
|----------|---------------|------|
| —        | pending (0)   | 启动时 |
| pass     | pass (1)      | End |
| reject   | reject (2)    | End |
| return   | return (3)    | 回到 Maker |
| (撤单)   | cancel (4)    | deleteProcessInstance |

**监听器绑定：**

每个 userTask 绑定 `@Component("wkflTaskListener")`，监听 `create` / `assignment` / `complete` 三个事件。

---

## 7. 自定义表 wkfl_process_info

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| proc_inst_id | VARCHAR(64) | Activiti 流程实例 ID |
| proc_key | VARCHAR(64) | 流程定义 key |
| status | TINYINT | 0-pending 1-pass 2-reject 3-return 4-cancel |
| task_id | VARCHAR(64) | 当前任务 ID |
| biz_data | TEXT | 业务数据 JSON |
| biz_id | VARCHAR(64) | 业务发起 ID（防重索引） |
| maker | VARCHAR(64) | 发起人 |
| checker | VARCHAR(64) | 审批人 |
| current_handler | VARCHAR(64) | 当前处理人 |
| delete_flag | CHAR(1) | N-正常 Y-软删除 |
| create_time / modify_time | DATETIME | 自动维护 |
| create_by / modify_by | VARCHAR(64) | 操作人 |

**更新时机：**

| 触发 | 更新字段 |
|------|---------|
| 启动流程 | INSERT 全量 |
| create 事件 | taskId, maker/checker, currentHandler, modifyTime |
| assignment 事件 | maker/checker, currentHandler, modifyTime |
| complete 事件 | status(按 action), currentHandler=null, modifyTime |
| maker 撤销 | status=CANCELLED, deleteFlag=Y, modifyBy |

---

## 8. REST API

全部 POST，前缀 `/api/process`：

| 接口 | 请求 | 说明 |
|------|------|------|
| /definitions | — | 查已部署流程定义 |
| /start | processType, bizId, maker, checker?, bizData | 启动流程 + 写表 |
| /tasks | assignee? | 查待办 |
| /claim | taskId, assignee | 认领 |
| /reassign | taskId, operator, assignee | 改派（只有当前受理人能改） |
| /complete | taskId, assignee, variables | 完成（校验当前受理人） |
| /cancel | procInstId, operator | maker 撤销（校验发起人） |

---

## 9. 添加新流程

1. 设计 BPMN → 命名 `{name}_v1.bpmn20.xml`，process id = name
  - userTask id 用有意义的值（如 `makerTask`、`checkerTask`）
  - 绑定 `wkflTaskListener` 到需要的 userTask
2. `ProcessType` 加枚举值，映射 process id
3. 如有新 userTask id → `TaskDefKey` 加枚举值
4. 有新的状态 → `ProcessStatus` 加枚举值
5. 扔到 `{tmpdir}/deployment/`，60 秒内自动部署
