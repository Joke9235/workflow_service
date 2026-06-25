package com.example.workflow.handler;

import com.example.workflow.constant.ErrorCodeDict;
import com.example.workflow.constant.SysInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseWrapper<T> {

    private String code;
    private String message;
    private T data;

    public static <T> ResponseWrapper<T> ok(T data) {
        return ResponseWrapper.<T>builder()
                .code("0000")
                .message("成功")
                .data(data)
                .build();
    }

    public static <T> ResponseWrapper<T> ok() {
        return ok(null);
    }

    public static <T> ResponseWrapper<T> fail(String code, String message) {
        return ResponseWrapper.<T>builder().code(code).message(message).build();
    }

    public static <T> ResponseWrapper<T> fail(ErrorCodeDict dict) {
        return ResponseWrapper.<T>builder()
                .code(SysInfo.getModuleId() + dict.getCode())
                .message(dict.getMessage())
                .build();
    }
}
