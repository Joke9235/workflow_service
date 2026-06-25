package com.example.workflow.constant;

import lombok.Getter;

/**
 * 工作流类型，映射 Activiti processDefinitionKey。
 */
@Getter
public enum ProcessType {

    /** Maker-Checker 审批流 */
    MAKER_CHECKER("makerChecker", "Maker-Checker审批流");

    /** Activiti processDefinitionKey */
    private final String procKey;

    /** 描述 */
    private final String desc;

    ProcessType(String procKey, String desc) {
        this.procKey = procKey;
        this.desc = desc;
    }
}
