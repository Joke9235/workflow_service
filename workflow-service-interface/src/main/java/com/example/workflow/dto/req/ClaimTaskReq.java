package com.example.workflow.dto.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ClaimTaskReq {

    /** 任务 ID */
    @NotBlank(message = "taskId 不能为空")
    private String taskId;

    /** 认领人 */
    @NotBlank(message = "assignee 不能为空")
    private String assignee;
}
