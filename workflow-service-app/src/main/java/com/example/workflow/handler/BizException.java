package com.example.workflow.handler;

import com.example.workflow.constant.ErrorCodeDict;
import com.example.workflow.constant.SysInfo;
import lombok.Getter;

@Getter
public class BizException extends RuntimeException {

    private ExpType expType;

    private String code;

    /**
     * 仅指定分类，错误码使用分类默认值。
     */
    public BizException(ExpType expType, String message) {
        super(message);
        this.code = getDefaultCode(expType);
        this.expType = expType;
    }

    /**
     * 指定分类 + 自定义错误码。<br>
     * code 为 3 位时自动拼接模块ID；超过 3 位直接使用。
     */
    public BizException(ExpType expType, String code, String message) {
        super(message);
        if (code.length() == 3) {
            this.code = SysInfo.getModuleId() + code;
        } else {
            this.code = code;
        }
        this.expType = expType;
    }

    /**
     * 使用 ErrorCodeDict 枚举，code 自动拼接模块ID。
     */
    public BizException(ExpType expType, ErrorCodeDict dict) {
        super(dict.getMessage());
        this.code = SysInfo.getModuleId() + dict.getCode();
        this.expType = expType;
    }

    /**
     * 使用 ErrorCodeDict 枚举 + 自定义消息。
     */
    public BizException(ExpType expType, ErrorCodeDict dict, String message) {
        super(message);
        this.code = SysInfo.getModuleId() + dict.getCode();
        this.expType = expType;
    }

    public BizException(ExpType expType, ErrorCodeDict dict, Throwable cause) {
        super(dict.getMessage(), cause);
        this.code = SysInfo.getModuleId() + dict.getCode();
        this.expType = expType;
    }

    private static String getDefaultCode(ExpType expType) {
        switch (expType) {
            case SYSTEM:   return SysInfo.getModuleId() + "999";
            case REMOTE:   return SysInfo.getModuleId() + "998";
            case BIZ:      return SysInfo.getModuleId() + "997";
            case PARAM:    return SysInfo.getModuleId() + "996";
            case DATABASE: return SysInfo.getModuleId() + "994";
            default:       return SysInfo.getModuleId() + "990";
        }
    }
}
