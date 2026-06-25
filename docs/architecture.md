# workflow_service 项目架构

## 目录结构

```
workflow-service-interface/                         # 共享契约模块（外部消费者只依赖此模块）
├── constant/                                  # 枚举(ProcessStatus/ProcessType/TaskDefKey)、错误码
├── dto/req/                                   # 请求 DTO（@Valid 校验）
│   ├── StartProcessReq.java                   #   启动流程请求
│   ├── ClaimTaskReq.java                      #   认领任务请求
│   ├── CompleteTaskReq.java                   #   完成任务请求
│   ├── ReassignTaskReq.java                   #   改派任务请求
│   ├── CancelProcessReq.java                  #   撤销流程请求
│   └── TaskListReq.java                       #   任务列表请求
└── dto/resp/                                  # 响应 DTO
    ├── ProcessDefinitionResp.java
    ├── ProcessInstanceResp.java
    └── TaskResp.java

workflow-service-app/                               # 应用实现模块
├── activiti/                                  # Activiti 工作流引擎集成
│   ├── Deployment.java                        #   定时扫描 ./deployment/ 目录自动部署 BPMN
│   └── listener/
│       └── WkflTaskListener.java              #   任务监听器: create → assignment → complete 三阶段
│                                              #   complete 时根据 action 变量更新状态(pass/reject/return)
├── config/                                    # 配置类
│   ├── ActivitiConfig.java                    #   Activiti 引擎(MySQL/HistoryLevel.FULL/禁用 ACT_ID_)
│   ├── WebMvcConfig.java                      #   Web MVC 配置
│   └── SwaggerConfig.java                     #   Knife4j API 文档配置
├── controller/                                # @RestController
│   └── ProcessController.java                 #   POST /api/process/definitions  - 查询流程定义
│   │                                          #   POST /api/process/start        - 启动流程
│   │                                          #   POST /api/process/tasks        - 查询待办
│   │                                          #   POST /api/process/claim        - 认领任务
│   │                                          #   POST /api/process/complete     - 完成任务
│   │                                          #   POST /api/process/reassign     - 改派任务
│   │                                          #   POST /api/process/cancel       - 撤销流程
├── service/                                   # 服务接口
│   └── impl/
│       └── ProcessServiceImpl.java            #   业务编排(@Transactional)
│                                              #   startProcess: 防重 → 启动实例 → 写入 wkfl_process_info
│                                              #   completeTask: 校验受理人 → 完成任务(自动流转下一节点)
│                                              #   cancelProcess: 校验 maker → 删除实例 + 标记取消
├── handler/                                   # 全局异常处理、响应包装(ResponseWrapper)
├── dal/
│   ├── repo/                                  # Repository（聚合 DAO 操作）
│   │   └── WkflProcessInfoRepo.java           #   insert/updateByProcInstId/getByProcInstId/cancelByProcInstId
│   ├── dao/                                   # MyBatis-Plus BaseMapper
│   │   └── WkflProcessInfoDao.java
│   └── po/                                    # 持久化对象
│       └── WkflProcessInfoPo.java             #   @TableName("wkfl_process_info")
│                                              #   字段: procInstId/status/maker/checker/currentHandler/taskId/bizId
└── resources/
    └── processes/                             # BPMN 流程定义文件(classpath 加载)
        └── makerChecker_v1.bpmn20.xml         #   Maker-Checker 审批流
                                               #   Start → makerTask(assignee=${maker})
                                               #         → checkerTask(assignee=${checker})
                                               #         → Gateway(action=pass → End)
                                               #                  (action=reject → End)
                                               #                  (action=return → makerTask)

src/test/                                          # 测试代码
├── java/com/example/workflow/test/
│   ├── it/                                    # 集成测试(全链路)
│   │   ├── AbstractItTest.java                #   @SpringBootTest + @AutoConfigureMockMvc + @WebAppConfiguration
│   │   └── ProcessItTest.java                 #   流程: start→maker认领→maker完成→checker认领→checker通过
│   └── ut/                                    # 单元测试(单层隔离)
│       └── AbstractUtTest.java                #   @ExtendWith(MockitoExtension.class)
└── resources/                                 # 测试专用配置
    ├── application.yml
    ├── application-database.yml
    └── application-variable.properties
```

## BPMN 流程

```
Start → makerTask(assignee=${maker}) → checkerTask(assignee=${checker})
                                          ↓
                                     Gateway(action)
                                     ├── pass   → End (APPROVED)
                                     ├── reject → End (REJECTED)
                                     └── return → makerTask (RETURNED, 重新提交)
```

## 状态流转

| 操作 | 状态变化 | currentHandler |
|------|---------|---------------|
| startProcess | PENDING | maker |
| maker complete | PENDING | checker |
| checker complete(pass) | APPROVED | null |
| checker complete(reject) | REJECTED | null |
| checker complete(return) | RETURNED | maker |
| cancelProcess | CANCELLED | - |

## 测试架构

```
src/test/
├── it/   AbstractItTest → @SpringBootTest + @AutoConfigureMockMvc
│         ProcessItTest  → 全链路: start→claim→complete→claim→complete
└── ut/   AbstractUtTest → @ExtendWith(MockitoExtension)
          待补充
```

测试风格: `@Nested + @DisplayName + AssertJ`，每步操作后打印 `wkfl_process_info` 表关键字段。
