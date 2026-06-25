# workflow_service

基于 Activiti 5.22 的工作流审批服务，实现 Maker-Checker 审批流程。

## 技术栈

| 组件 | 版本 |
|------|------|
| Java | 8 |
| Spring Boot | 2.7.18 |
| MyBatis-Plus | 3.5.5 |
| Activiti | 5.22.0 |
| MySQL | 8.0 |
| Lombok | 1.18.30 |

## 快速开始

```bash
# 编译安装
mvn install -DskipTests

# 运行集成测试
mvn test -pl workflow-service-app -Dtest="com.example.workflow.test.it.ProcessItTest"

# 启动应用
cd workflow-service-app && mvn spring-boot:run
```

## 模块结构

```
workflow-service-interface/    # 共享契约（DTO、常量、枚举）
workflow-service-app/          # 应用实现（Controller、Service、Activiti 集成）
```

## API

| 接口 | 说明 |
|------|------|
| `POST /api/process/start` | 启动流程实例 |
| `POST /api/process/tasks` | 查询待办任务 |
| `POST /api/process/claim` | 认领任务 |
| `POST /api/process/complete` | 完成任务（支持退回重提时更新 bizData） |
| `POST /api/process/reassign` | 改派任务 |
| `POST /api/process/cancel` | maker 撤销流程 |
| `POST /api/process/definitions` | 查询已部署流程定义 |

## 状态流转

```
SAVE(待提交) → PENDING(待审批) → APPROVED(审批通过)
                               → REJECTED(审批拒绝)
                               → RETURNED(复核退回) → maker 重提 → PENDING
                → CANCELLED(已取消)
```

## 集成测试

```bash
mvn test -pl workflow-service-app -Dtest="com.example.workflow.test.it.ProcessItTest"
```

覆盖 4 个场景：

- **审批通过**：发起 → maker 提交 → checker 认领 → checker 通过
- **转派**：发起 → maker 转派 → maker02 提交 → checker 认领转派 → checker02 通过
- **退回重提**：发起 → maker 提交 → checker 退回 → maker 更新业务数据重提 → checker 通过
- **退回撤销**：发起 → maker 提交 → checker 退回 → maker 撤销

每步操作后自动校验 `wkfl_process_info.currentHandler` 与 `ACT_RU_TASK.assignee_` 一致性。

## 配置

复制 `application-variable.properties.example` 为 `application-variable.properties`，填入实际数据库连接信息：

```properties
db.url=jdbc:mysql://<host>:<port>/workflow
db.user=<username>
db.passwd=<password>
```
