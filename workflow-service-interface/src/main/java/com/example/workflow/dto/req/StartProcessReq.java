package com.example.workflow.dto.req;

import com.example.workflow.constant.ProcessType;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
public class StartProcessReq {

    /** 工作流类型 */
    @NotNull(message = "processType 不能为空")
    private ProcessType processType;

    /** 业务发起 ID(防重) */
    @NotBlank(message = "bizId 不能为空")
    private String bizId;

    /** 发起人(maker) */
    @NotBlank(message = "maker 不能为空")
    private String maker;

    /** 审批人(可为空，后续认领) */
    private String checker;

    /** 业务数据(JSON) */
    private String bizData;

    /** 流程变量 */
    private Map<String, Object> variables;
}
