package com.example.workflow.test.it;

import com.example.workflow.constant.ProcessStatus;
import com.example.workflow.constant.ProcessType;
import com.example.workflow.dal.po.WkflProcessInfoPo;
import com.example.workflow.dal.repo.WkflProcessInfoRepo;
import com.example.workflow.dto.req.CancelProcessReq;
import com.example.workflow.dto.req.ClaimTaskReq;
import com.example.workflow.dto.req.CompleteTaskReq;
import com.example.workflow.dto.req.ReassignTaskReq;
import com.example.workflow.dto.req.StartProcessReq;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("maker checker工作流 集成测试")
public class ProcessItTest extends AbstractItTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private WkflProcessInfoRepo wkflProcessInfoRepo;

    @Autowired
    private ObjectMapper objectMapper;

    private static final Logger log = LoggerFactory.getLogger(ProcessItTest.class);
    private static final String MAKER = "maker01";
    private static final String MAKER2 = "maker02";
    private static final String CHECKER = "checker01";
    private static final String CHECKER2 = "checker02";
    private static final String BIZ_DATA_V1 = "{\"amount\": 1000, \"reason\": \"初始申请\"}";
    private static final String BIZ_DATA_V2 = "{\"amount\": 2000, \"reason\": \"更新后申请\"}";

    // ==================== 工具方法 ====================

    private String newBizId() {
        return "IT-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private void printTableState(String procInstId, String step) {
        WkflProcessInfoPo po = wkflProcessInfoRepo.getByProcInstId(procInstId);
        log.info("=== [{}] wkfl_process_info ===", step);
        if (po == null) {
            log.info("  (记录不存在)");
        } else {
            // 查询 ACT_RU_TASK 当前任务的 assignee
            List<Task> tasks = taskService.createTaskQuery()
                    .processInstanceId(procInstId).list();
            String actAssignee = tasks.isEmpty() ? null : tasks.get(0).getAssignee();

            log.info("  procInstId     : {}", po.getProcInstId());
            log.info("  maker          : {}", po.getMaker());
            log.info("  checker        : {}", po.getChecker());
            log.info("  currentHandler : {}", po.getCurrentHandler());
            log.info("  actAssignee    : {} (ACT_RU_TASK.assignee_)", actAssignee);
            log.info("  match          : {}",
                    (po.getCurrentHandler() == null && actAssignee == null)
                    || (po.getCurrentHandler() != null && po.getCurrentHandler().equals(actAssignee)));
            log.info("  status         : {} ({})", po.getStatus(), po.getStatus().getDesc());
            log.info("  taskId         : {}", po.getTaskId());
            log.info("  bizId          : {}", po.getBizId());
        }
        log.info("=======================================");
    }

    private List<Task> queryTasks(String procInstId) {
        return taskService.createTaskQuery()
                .processInstanceId(procInstId)
                .list();
    }

    private String startProcess(String bizId) throws Exception {
        return startProcess(bizId, "{\"amount\": 1000, \"reason\": \"测试审批\"}");
    }

    private String startProcess(String bizId, String bizData) throws Exception {
        StartProcessReq req = new StartProcessReq();
        req.setProcessType(ProcessType.MAKER_CHECKER);
        req.setBizId(bizId);
        req.setMaker(MAKER);
        req.setChecker(null);   // 发起时不指定 checker，后续由用户自己认领
        req.setBizData(bizData);

        MvcResult result = mockMvc.perform(post("/api/process/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"))
                .andExpect(jsonPath("$.data.id").isNotEmpty())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("id").asText();
    }

    private void claimTask(String taskId, String assignee) throws Exception {
        ClaimTaskReq req = new ClaimTaskReq();
        req.setTaskId(taskId);
        req.setAssignee(assignee);

        mockMvc.perform(post("/api/process/claim")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"));
    }

    private void completeTask(String taskId, String assignee, Map<String, Object> variables) throws Exception {
        completeTask(taskId, assignee, variables, null);
    }

    private void completeTask(String taskId, String assignee, Map<String, Object> variables, String bizData) throws Exception {
        CompleteTaskReq req = new CompleteTaskReq();
        req.setTaskId(taskId);
        req.setAssignee(assignee);
        req.setVariables(variables);
        req.setBizData(bizData);

        mockMvc.perform(post("/api/process/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"));
    }

    private void reassignTask(String taskId, String operator, String assignee) throws Exception {
        ReassignTaskReq req = new ReassignTaskReq();
        req.setTaskId(taskId);
        req.setOperator(operator);
        req.setAssignee(assignee);

        mockMvc.perform(post("/api/process/reassign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"));
    }

    private void cancelProcess(String procInstId, String operator) throws Exception {
        CancelProcessReq req = new CancelProcessReq();
        req.setProcInstId(procInstId);
        req.setOperator(operator);

        mockMvc.perform(post("/api/process/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"));
    }

    // ==================== 测试用例 ====================

    @Nested
    @DisplayName("审批通过")
    class ApproveFlow {

        @Test
        @DisplayName("1.发起流程(makerTask自动分配) → 2.maker提交 → 3.checker认领 → 4.checker审批通过")
        void makerSubmitCheckerPass() throws Exception {
            String bizId = newBizId();

            // Step1: 发起流程(makerTask 自动分配，无需认领)
            String procInstId = startProcess(bizId);
            printTableState(procInstId, "Step1-发起流程");
            WkflProcessInfoPo po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.SAVE);
            assertThat(po.getMaker()).isEqualTo(MAKER);
            assertThat(po.getCurrentHandler()).isEqualTo(MAKER);
            assertThat(po.getChecker()).isNull();

            // Step2: maker 提交
            Task makerTask = queryTasks(procInstId).get(0);
            completeTask(makerTask.getId(), MAKER, null);
            printTableState(procInstId, "Step2-maker提交");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.PENDING);
            assertThat(po.getCurrentHandler()).isNull();
            assertThat(queryTasks(procInstId)).isNotEmpty();

            // Step3: checker 认领(checkerTask 未分配)
            Task checkerTask = queryTasks(procInstId).get(0);
            claimTask(checkerTask.getId(), CHECKER);
            printTableState(procInstId, "Step3-checker认领");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getCurrentHandler()).isEqualTo(CHECKER);
            assertThat(po.getChecker()).isEqualTo(CHECKER);

            // Step4: checker 审批通过
            Map<String, Object> vars = new HashMap<>();
            vars.put("action", "pass");
            completeTask(checkerTask.getId(), CHECKER, vars);
            printTableState(procInstId, "Step4-checker审批通过");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.APPROVED);
            assertThat(po.getCurrentHandler()).isNull();
            assertThat(queryTasks(procInstId)).isEmpty();
        }
    }

    @Nested
    @DisplayName("转派")
    class ReassignFlow {

        @Test
        @DisplayName("1.发起流程 → 2.maker01转派maker02 → 3.maker02提交 → 4.checker01认领并转派checker02 → 5.checker02审批通过")
        void makerReassignCheckerReassignPass() throws Exception {
            String bizId = newBizId();

            // Step1: 发起流程(makerTask 自动分配给 maker01)
            String procInstId = startProcess(bizId);
            printTableState(procInstId, "Step1-发起流程");
            WkflProcessInfoPo po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getCurrentHandler()).isEqualTo(MAKER);

            // Step2: maker 转派 maker01 → maker02
            Task makerTask = queryTasks(procInstId).get(0);
            reassignTask(makerTask.getId(), MAKER, MAKER2);
            printTableState(procInstId, "Step2-maker转派");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getCurrentHandler()).isEqualTo(MAKER2);

            // Step3: maker02 提交
            completeTask(makerTask.getId(), MAKER2, null);
            printTableState(procInstId, "Step3-maker02提交");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.PENDING);
            assertThat(po.getCurrentHandler()).isNull();

            // Step4: checker01 认领 → 转派 checker02
            Task checkerTask = queryTasks(procInstId).get(0);
            claimTask(checkerTask.getId(), CHECKER);
            printTableState(procInstId, "Step4-checker01认领");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getCurrentHandler()).isEqualTo(CHECKER);

            reassignTask(checkerTask.getId(), CHECKER, CHECKER2);
            printTableState(procInstId, "Step4-checker转派");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getCurrentHandler()).isEqualTo(CHECKER2);

            // Step5: checker02 审批通过
            Map<String, Object> vars = new HashMap<>();
            vars.put("action", "pass");
            completeTask(checkerTask.getId(), CHECKER2, vars);
            printTableState(procInstId, "Step5-checker02审批通过");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.APPROVED);
            assertThat(po.getCurrentHandler()).isNull();
            assertThat(queryTasks(procInstId)).isEmpty();
        }
    }

    @Nested
    @DisplayName("退回重提")
    class ReturnFlow {

        @Test
        @DisplayName("1.发起流程(v1) → 2.maker提交 → 3.checker退回 → 4.maker更新数据(v2)重提 → 5.checker审批通过")
        void checkerReturnMakerResubmit() throws Exception {
            String bizId = newBizId();

            // Step1: 发起流程(bizData=v1)
            String procInstId = startProcess(bizId, BIZ_DATA_V1);
            printTableState(procInstId, "Step1-发起流程(v1)");
            WkflProcessInfoPo po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getBizData()).isEqualTo(BIZ_DATA_V1);

            // Step2: maker 提交
            Task makerTask = queryTasks(procInstId).get(0);
            completeTask(makerTask.getId(), MAKER, null);
            printTableState(procInstId, "Step2-maker提交");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.PENDING);

            // Step3: checker 认领 → 退回
            Task checkerTask = queryTasks(procInstId).get(0);
            claimTask(checkerTask.getId(), CHECKER);
            Map<String, Object> returnVars = new HashMap<>();
            returnVars.put("action", "return");
            completeTask(checkerTask.getId(), CHECKER, returnVars);
            printTableState(procInstId, "Step3-checker退回");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.RETURNED);
            assertThat(po.getCurrentHandler()).isEqualTo(MAKER); // 退回后 makerTask 自动分配

            // Step4: maker 更新业务数据并重新提交
            makerTask = queryTasks(procInstId).get(0);
            completeTask(makerTask.getId(), MAKER, null, BIZ_DATA_V2);
            printTableState(procInstId, "Step4-maker重提(v2)");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.PENDING);
            assertThat(po.getChecker()).isNull();        // 上一轮 checker 已清空
            assertThat(po.getCurrentHandler()).isNull();  // checkerTask 未分配
            assertThat(po.getBizData()).isEqualTo(BIZ_DATA_V2);

            // Step5: checker 认领 → 审批通过
            checkerTask = queryTasks(procInstId).get(0);
            claimTask(checkerTask.getId(), CHECKER);
            Map<String, Object> passVars = new HashMap<>();
            passVars.put("action", "pass");
            completeTask(checkerTask.getId(), CHECKER, passVars);
            printTableState(procInstId, "Step5-checker审批通过");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.APPROVED);
            assertThat(po.getBizData()).isEqualTo(BIZ_DATA_V2);
            assertThat(po.getCurrentHandler()).isNull();
            assertThat(queryTasks(procInstId)).isEmpty();
        }
    }

    @Nested
    @DisplayName("退回后撤销")
    class CancelAfterReturnFlow {

        @Test
        @DisplayName("1.发起流程 → 2.maker提交 → 3.checker退回 → 4.maker撤销")
        void checkerReturnMakerCancel() throws Exception {
            String bizId = newBizId();

            // Step1: 发起流程
            String procInstId = startProcess(bizId);
            printTableState(procInstId, "Step1-发起流程");
            WkflProcessInfoPo po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.SAVE);

            // Step2: maker 提交
            Task makerTask = queryTasks(procInstId).get(0);
            completeTask(makerTask.getId(), MAKER, null);
            printTableState(procInstId, "Step2-maker提交");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.PENDING);

            // Step3: checker 认领 → 退回
            Task checkerTask = queryTasks(procInstId).get(0);
            claimTask(checkerTask.getId(), CHECKER);
            Map<String, Object> returnVars = new HashMap<>();
            returnVars.put("action", "return");
            completeTask(checkerTask.getId(), CHECKER, returnVars);
            printTableState(procInstId, "Step3-checker退回");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po.getStatus()).isEqualTo(ProcessStatus.RETURNED);

            // Step4: maker 撤销(逻辑删除，@TableLogic 自动过滤)
            cancelProcess(procInstId, MAKER);
            printTableState(procInstId, "Step4-maker撤销");
            po = wkflProcessInfoRepo.getByProcInstId(procInstId);
            assertThat(po).isNull();  // @TableLogic 过滤 deleteFlag='Y' 的记录
            assertThat(queryTasks(procInstId)).isEmpty();
        }
    }
}
