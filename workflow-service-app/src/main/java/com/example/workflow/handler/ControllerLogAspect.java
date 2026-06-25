package com.example.workflow.handler;

import com.example.workflow.constant.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

@Aspect
@Component
public class ControllerLogAspect {

    private static final Logger log = LoggerFactory.getLogger(ControllerLogAspect.class);

    @Autowired
    private ObjectMapper objectMapper;

    @Pointcut("execution(public * com.example.workflow.controller..*.*(..))")
    public void controllerMethod() {
    }

    @Around("controllerMethod()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        HttpServletRequest request = null;
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            request = attributes.getRequest();
        }

        String url = request != null ? request.getRequestURI() : "unknown";
        String queryString = request != null ? request.getQueryString() : null;
        if (queryString != null && !queryString.isEmpty()) {
            url += "?" + queryString;
        }
        String ip = request != null ? getClientIp(request) : "unknown";
        Object reqBody = extractRequestArg(joinPoint.getArgs());

        Map<String, Object> reqEntry = new LinkedHashMap<>();
        reqEntry.put("action", "request");
        reqEntry.put("url", url);
        reqEntry.put("ip", ip);
        reqEntry.put("body", reqBody);
        log.info("[REQ] {}", objectMapper.writeValueAsString(reqEntry));

        Object result;
        try {
            result = joinPoint.proceed();
            Object respBody = extractResponseBody(result);
            logResponse(url, ip, respBody, System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            Object respBody = buildErrorResponse(e);
            logResponse(url, ip, respBody, System.currentTimeMillis() - start);
            log.error("[RES] {} 异常堆栈:", url, e);
            throw e;
        }
    }

    private void logResponse(String url, String ip, Object body, long elapsed) throws Exception {
        Map<String, Object> resEntry = new LinkedHashMap<>();
        resEntry.put("action", "response");
        resEntry.put("url", url);
        resEntry.put("ip", ip);
        resEntry.put("body", body);
        resEntry.put("elapsed", elapsed);
        log.info("[RES] {}", objectMapper.writeValueAsString(resEntry));
    }

    private Object extractRequestArg(Object[] args) {
        if (args == null || args.length == 0) return null;
        return Arrays.stream(args)
                .filter(a -> !(a instanceof HttpServletRequest)
                        && !(a instanceof HttpServletResponse))
                .findFirst().orElse(null);
    }

    private Object extractResponseBody(Object result) {
        if (result == null) return null;
        if (result instanceof ResponseEntity) {
            Object body = ((ResponseEntity<?>) result).getBody();
            if (body instanceof byte[]) {
                Map<String, Object> info = new LinkedHashMap<>();
                info.put("_type", "binary");
                info.put("_size", ((byte[]) body).length);
                return info;
            }
            return body;
        }
        return result;
    }

    private ResponseWrapper<Void> buildErrorResponse(Exception e) {
        if (e instanceof BizException) {
            BizException be = (BizException) e;
            return ResponseWrapper.fail(be.getCode(), be.getMessage());
        }
        if (e instanceof BindException || e instanceof IllegalArgumentException) {
            return ResponseWrapper.fail(ErrorCode.ERR002);
        }
        if (e instanceof DataAccessException) {
            return ResponseWrapper.fail(ErrorCode.ERR004);
        }
        return ResponseWrapper.fail(ErrorCode.ERR001);
    }

    // ---- IP 获取 ----

    private static final String[] HEADERS_TO_TRY = {
            "X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR", "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR", "HTTP_FORWARDED",
            "HTTP_VIA", "REMOTE_ADDR"};

    private static String firstIp(String ipAddress) {
        String[] ips = StringUtils.split(ipAddress, ",");
        if (ips != null && ips.length > 0) {
            return ips[0];
        }
        return null;
    }

    public static String getClientIp(HttpServletRequest request) {
        for (String header : HEADERS_TO_TRY) {
            String ip = request.getHeader(header);
            if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
                return firstIp(ip);
            }
        }
        String ipAddress = request.getRemoteAddr();
        if ("127.0.0.1".equals(ipAddress) || "0:0:0:0:0:0:0:1".equals(ipAddress)) {
            try {
                InetAddress inet = InetAddress.getLocalHost();
                if (inet != null) {
                    ipAddress = inet.getHostAddress();
                }
            } catch (UnknownHostException e) {
                // ignore
            }
        }
        return firstIp(ipAddress);
    }
}
