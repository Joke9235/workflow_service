package com.example.workflow.dto.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ReassignTaskReq {

    /** 任务 ID */
    @NotBlank(message = "taskId 不能为空")
    private String taskId;

    /** 当前操作人(必须是当前受理人) */
    @NotBlank(message = "operator 不能为空")
    private String operator;

    /** 转派给谁 */
    @NotBlank(message = "assignee 不能为空")
    private String assignee;
}
