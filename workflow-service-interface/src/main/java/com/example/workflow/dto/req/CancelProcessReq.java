package com.example.workflow.dto.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CancelProcessReq {

    /** 流程实例 ID */
    @NotBlank(message = "procInstId 不能为空")
    private String procInstId;

    /** 操作人(必须是发起人) */
    @NotBlank(message = "operator 不能为空")
    private String operator;
}
