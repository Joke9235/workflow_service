package com.example.workflow.constant;

import lombok.Getter;

/**
 * BPMN userTask 的 id，对应 taskDefinitionKey。
 */
@Getter
public enum TaskDefKey {

    MAKER("makerTask"),
    CHECKER("checkerTask");

    private final String key;

    TaskDefKey(String key) {
        this.key = key;
    }
}
