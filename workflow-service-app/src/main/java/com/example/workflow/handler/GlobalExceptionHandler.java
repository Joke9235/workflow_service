package com.example.workflow.handler;

import com.example.workflow.constant.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BindException.class)
    public ResponseWrapper<Void> handleBind(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b).orElse("参数校验失败");
        log.warn("参数异常: {}", msg);
        return ResponseWrapper.fail(ErrorCode.ERR002);
    }

    @ExceptionHandler(BizException.class)
    public ResponseWrapper<Void> handleBiz(BizException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return ResponseWrapper.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseWrapper<Void> handleIllegalArg(IllegalArgumentException e) {
        log.warn("参数异常: {}", e.getMessage());
        return ResponseWrapper.fail(ErrorCode.ERR002);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseWrapper<Void> handleDb(DataAccessException e) {
        log.error("数据库异常", e);
        return ResponseWrapper.fail(ErrorCode.ERR004);
    }

    @ExceptionHandler(Exception.class)
    public ResponseWrapper<Void> handleUnknown(Exception e) {
        log.error("未知异常", e);
        return ResponseWrapper.fail(ErrorCode.ERR001);
    }
}
