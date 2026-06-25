package com.example.workflow.constant;

import lombok.Getter;

/**
 * 通用错误码，code 为 3 位序号，运行时自动拼接模块ID。
 */
@Getter
public enum ErrorCode implements ErrorCodeDict {

    ERR001("001", "系统异常"),
    ERR002("002", "参数校验失败"),
    ERR003("003", "数据不存在"),
    ERR004("004", "数据库异常"),
    ERR005("005", "远程调用失败"),
    ERR999("999", "未知异常");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
