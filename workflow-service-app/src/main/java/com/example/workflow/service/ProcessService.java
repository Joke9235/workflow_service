package com.example.workflow.service;

import com.example.workflow.dto.req.CancelProcessReq;
import com.example.workflow.dto.req.ClaimTaskReq;
import com.example.workflow.dto.req.CompleteTaskReq;
import com.example.workflow.dto.req.StartProcessReq;
import com.example.workflow.dto.req.TaskListReq;
import com.example.workflow.dto.req.ReassignTaskReq;
import com.example.workflow.dto.resp.ProcessDefinitionResp;
import com.example.workflow.dto.resp.ProcessInstanceResp;
import com.example.workflow.dto.resp.TaskResp;

import java.util.List;

public interface ProcessService {

    /** 部署流程定义 */
    List<ProcessDefinitionResp> listDefinitions();

    /** 启动流程 */
    ProcessInstanceResp startProcess(StartProcessReq req);

    /** 查询待办 */
    List<TaskResp> listTasks(TaskListReq req);

    /** 认领任务 */
    void claimTask(ClaimTaskReq req);

    /** 转派任务 */
    void reassignTask(ReassignTaskReq req);

    /** 完成任务 */
    void completeTask(CompleteTaskReq req);

    /** maker 撤销流程 */
    void cancelProcess(CancelProcessReq req);
}
