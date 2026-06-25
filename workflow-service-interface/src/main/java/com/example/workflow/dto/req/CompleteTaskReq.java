package com.example.workflow.dto.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;

@Data
public class CompleteTaskReq {

    /** 任务 ID */
    @NotBlank(message = "taskId 不能为空")
    private String taskId;

    /** 操作人(需是当前任务受理人) */
    @NotBlank(message = "assignee 不能为空")
    private String assignee;

    /** 审批变量(如 action=pass/reject/return) */
    private Map<String, Object> variables;

    /** 退回后更新业务数据(可选，仅 maker 重新提交时使用) */
    private String bizData;
}
