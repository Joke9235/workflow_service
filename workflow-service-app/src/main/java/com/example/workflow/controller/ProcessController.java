package com.example.workflow.controller;

import com.example.workflow.dto.req.CancelProcessReq;
import com.example.workflow.dto.req.ClaimTaskReq;
import com.example.workflow.dto.req.CompleteTaskReq;
import com.example.workflow.dto.req.ReassignTaskReq;
import com.example.workflow.dto.req.StartProcessReq;
import com.example.workflow.dto.req.TaskListReq;
import com.example.workflow.dto.resp.ProcessDefinitionResp;
import com.example.workflow.dto.resp.ProcessInstanceResp;
import com.example.workflow.dto.resp.TaskResp;
import com.example.workflow.handler.ResponseWrapper;
import com.example.workflow.service.ProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@Tag(name = "工作流")
@RestController
@RequestMapping("/api/process")
public class ProcessController {

    @Autowired
    private ProcessService processService;

    @Operation(summary = "查询已部署的流程定义")
    @PostMapping("/definitions")
    public ResponseWrapper<List<ProcessDefinitionResp>> listDefinitions() {
        return ResponseWrapper.ok(processService.listDefinitions());
    }

    @Operation(summary = "启动流程实例")
    @PostMapping("/start")
    public ResponseWrapper<ProcessInstanceResp> startProcess(@Valid @RequestBody StartProcessReq req) {
        return ResponseWrapper.ok(processService.startProcess(req));
    }

    @Operation(summary = "查询待办任务")
    @PostMapping("/tasks")
    public ResponseWrapper<List<TaskResp>> listTasks(@RequestBody TaskListReq req) {
        return ResponseWrapper.ok(processService.listTasks(req));
    }

    @Operation(summary = "认领任务")
    @PostMapping("/claim")
    public ResponseWrapper<String> claimTask(@Valid @RequestBody ClaimTaskReq req) {
        processService.claimTask(req);
        return ResponseWrapper.ok("任务已认领");
    }

    @Operation(summary = "改派任务(只有当前受理人能改派)")
    @PostMapping("/reassign")
    public ResponseWrapper<String> reassignTask(@Valid @RequestBody ReassignTaskReq req) {
        processService.reassignTask(req);
        return ResponseWrapper.ok("改派成功");
    }

    @Operation(summary = "maker撤销流程")
    @PostMapping("/cancel")
    public ResponseWrapper<String> cancelProcess(@Valid @RequestBody CancelProcessReq req) {
        processService.cancelProcess(req);
        return ResponseWrapper.ok("流程已撤销");
    }

    @Operation(summary = "完成任务(自动流转到下一节点)")
    @PostMapping("/complete")
    public ResponseWrapper<String> completeTask(@Valid @RequestBody CompleteTaskReq req) {
        processService.completeTask(req);
        return ResponseWrapper.ok("任务已完成");
    }
}
