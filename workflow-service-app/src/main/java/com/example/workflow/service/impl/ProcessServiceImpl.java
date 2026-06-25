package com.example.workflow.service.impl;

import com.example.workflow.constant.ProcessStatus;
import com.example.workflow.dal.po.WkflProcessInfoPo;
import com.example.workflow.dal.repo.WkflProcessInfoRepo;
import com.example.workflow.dto.req.CancelProcessReq;
import com.example.workflow.dto.req.ClaimTaskReq;
import com.example.workflow.dto.req.CompleteTaskReq;
import com.example.workflow.dto.req.ReassignTaskReq;
import com.example.workflow.dto.req.StartProcessReq;
import com.example.workflow.dto.req.TaskListReq;
import com.example.workflow.dto.resp.ProcessDefinitionResp;
import com.example.workflow.dto.resp.ProcessInstanceResp;
import com.example.workflow.dto.resp.TaskResp;
import com.example.workflow.handler.BizException;
import com.example.workflow.handler.ExpType;
import com.example.workflow.service.ProcessService;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProcessServiceImpl implements ProcessService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private WkflProcessInfoRepo wkflProcessInfoRepo;

    @Override
    public List<ProcessDefinitionResp> listDefinitions() {
        List<ProcessDefinition> list = repositoryService.createProcessDefinitionQuery()
                .latestVersion()
                .orderByDeploymentId().desc()
                .list();
        return list.stream().map(pd ->
                ProcessDefinitionResp.builder()
                        .id(pd.getId())
                        .key(pd.getKey())
                        .name(pd.getName())
                        .version(pd.getVersion())
                        .deploymentId(pd.getDeploymentId())
                        .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessInstanceResp startProcess(StartProcessReq req) {
        // 防重
        if (wkflProcessInfoRepo.countByBizId(req.getBizId()) > 0) {
            throw new BizException(ExpType.BIZ, "该业务已发起过流程,业务id:{}", req.getBizId());
        }

        // 流程变量
        Map<String, Object> variables = req.getVariables() != null ? req.getVariables() : new HashMap<>();
        variables.putIfAbsent("maker", req.getMaker());
        variables.putIfAbsent("checker", req.getChecker());

        String procKey = req.getProcessType().getProcKey();
        ProcessInstance pi = runtimeService.startProcessInstanceByKey(procKey, variables);

        // 第一个任务
        Task firstTask = taskService.createTaskQuery()
                .processInstanceId(pi.getId())
                .singleResult();

        // 写自定义表
        WkflProcessInfoPo po = new WkflProcessInfoPo();
        po.setProcInstId(pi.getId());
        po.setProcKey(procKey);
        po.setStatus(ProcessStatus.SAVE);
        po.setTaskId(firstTask != null ? firstTask.getId() : null);
        po.setBizData(req.getBizData());
        po.setBizId(req.getBizId());
        po.setMaker(req.getMaker());
        po.setChecker(req.getChecker());
        po.setCurrentHandler(firstTask != null ? firstTask.getAssignee() : null);
        po.setCreateTime(LocalDateTime.now());
        po.setModifyTime(LocalDateTime.now());
        po.setCreateBy(req.getMaker());
        po.setModifyBy(req.getMaker());
        wkflProcessInfoRepo.insert(po);

        log.info("流程启动: procInstId={}, bizId={}, type={}", pi.getId(), req.getBizId(), req.getProcessType());
        return ProcessInstanceResp.builder()
                .id(pi.getId())
                .processDefinitionId(pi.getProcessDefinitionId())
                .processDefinitionKey(pi.getProcessDefinitionKey())
                .build();
    }

    @Override
    public List<TaskResp> listTasks(TaskListReq req) {
        List<Task> tasks;
        if (req.getAssignee() != null && !req.getAssignee().isEmpty()) {
            tasks = taskService.createTaskQuery().taskAssignee(req.getAssignee()).list();
        } else {
            tasks = taskService.createTaskQuery().list();
        }
        return tasks.stream().map(t ->
                TaskResp.builder()
                        .id(t.getId())
                        .name(t.getName())
                        .assignee(t.getAssignee())
                        .processInstanceId(t.getProcessInstanceId())
                        .createTime(t.getCreateTime().toInstant()
                                .atZone(ZoneId.systemDefault()).toLocalDateTime())
                        .build()
        ).collect(Collectors.toList());
    }

    @Override
    public void claimTask(ClaimTaskReq req) {
        taskService.claim(req.getTaskId(), req.getAssignee());
        log.info("任务认领: taskId={}, assignee={}", req.getTaskId(), req.getAssignee());
    }

    @Override
    public void reassignTask(ReassignTaskReq req) {
        Task task = taskService.createTaskQuery().taskId(req.getTaskId()).singleResult();
        if (task == null) {
            throw new BizException(ExpType.BIZ, "任务不存在");
        }
        if (task.getAssignee() == null) {
            throw new BizException(ExpType.BIZ, "任务未被认领，无法转派");
        }
        if (!task.getAssignee().equals(req.getOperator())) {
            throw new BizException(ExpType.BIZ, "只有当前受理人才能转派");
        }
        taskService.setAssignee(req.getTaskId(), req.getAssignee());
        log.info("任务改派: taskId={}, {} -> {}", req.getTaskId(), req.getOperator(), req.getAssignee());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(CompleteTaskReq req) {
        Task task = taskService.createTaskQuery().taskId(req.getTaskId()).singleResult();
        if (task == null) {
            throw new BizException(ExpType.BIZ, "任务不存在");
        }
        if (task.getAssignee() == null) {
            throw new BizException(ExpType.BIZ, "任务未被认领，请先认领");
        }
        if (!task.getAssignee().equals(req.getAssignee())) {
            throw new BizException(ExpType.BIZ, "当前操作人不是任务受理人");
        }

        // 更新业务数据(maker 退回后重新提交时使用)
        if (req.getBizData() != null) {
            WkflProcessInfoPo po = wkflProcessInfoRepo.getByProcInstId(task.getProcessInstanceId());
            if (po != null) {
                po.setBizData(req.getBizData());
                wkflProcessInfoRepo.updateByProcInstId(po);
            }
        }

        if (req.getVariables() != null && !req.getVariables().isEmpty()) {
            taskService.complete(req.getTaskId(), req.getVariables());
        } else {
            taskService.complete(req.getTaskId());
        }
        log.info("任务完成: taskId={}, taskName={}, assignee={}", req.getTaskId(), task.getName(), req.getAssignee());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelProcess(CancelProcessReq req) {
        WkflProcessInfoPo po = wkflProcessInfoRepo.getByProcInstId(req.getProcInstId());
        if (po == null) {
            throw new BizException(ExpType.BIZ, "流程实例不存在");
        }
        if (!req.getOperator().equals(po.getMaker())) {
            throw new BizException(ExpType.BIZ, "只有发起人才能撤销流程");
        }

        runtimeService.deleteProcessInstance(req.getProcInstId(), "maker撤销");
        wkflProcessInfoRepo.cancelByProcInstId(req.getProcInstId(), req.getOperator());
        log.info("流程撤销: procInstId={}, operator={}", req.getProcInstId(), req.getOperator());
    }

}
