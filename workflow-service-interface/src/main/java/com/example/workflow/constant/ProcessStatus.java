package com.example.workflow.constant;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 工作流实例状态。
 */
@Getter
public enum ProcessStatus {

    /** maker 暂存(待提交) */
    SAVE(0, "save", "待提交"),

    /** 待审批 */
    PENDING(1, "pending", "待审批"),

    /** 审批通过 */
    APPROVED(2, "pass", "审批通过"),

    /** 审批拒绝 */
    REJECTED(3, "reject", "审批拒绝"),

    /** 复核退回 */
    RETURNED(4, "return", "复核退回"),

    /** 已取消(maker 撤销) */
    CANCELLED(5, "cancel", "已取消");

    /** 存入数据库的数字编码 */
    @EnumValue
    private final int code;

    /** BPMN action 值 */
    private final String key;

    /** 展示用中文描述 */
    private final String desc;

    ProcessStatus(int code, String key, String desc) {
        this.code = code;
        this.key = key;
        this.desc = desc;
    }

    /** 根据 BPMN action 值匹配状态 */
    public static ProcessStatus fromAction(String action) {
        for (ProcessStatus s : values()) {
            if (s.key.equals(action)) {
                return s;
            }
        }
        throw new IllegalArgumentException("未知的 action: " + action);
    }
}
