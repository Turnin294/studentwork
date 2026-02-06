package com.xmy.studentwork.common.aspect;

import com.alibaba.fastjson2.JSON;
import com.xmy.studentwork.common.annotation.Log;
import com.xmy.studentwork.common.enums.BusinessType;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.SysOperLog;
import com.xmy.studentwork.mapper.SysOperLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class LogAspect {

    private final SysOperLogMapper operLogMapper;
    private final JwtUtils jwtUtils;

    private static final ThreadLocal<Long> START_TIME_THREAD_LOCAL = new ThreadLocal<>();

    @Before("@annotation(controllerLog)")
    public void doBefore(JoinPoint point, Log controllerLog) {
        START_TIME_THREAD_LOCAL.set(System.currentTimeMillis());
    }

    /**
     * 处理完请求后执行
     */
    @AfterReturning(pointcut = "@annotation(controllerLog)", returning = "jsonResult")
    public void doAfterReturning(JoinPoint joinPoint, Log controllerLog, Object jsonResult) {
        handleLog(joinPoint, controllerLog, null, jsonResult);
    }

    /**
     * 拦截异常操作
     */
    @AfterThrowing(value = "@annotation(controllerLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Log controllerLog, Exception e) {
        handleLog(joinPoint, controllerLog, e, null);
    }

    protected void handleLog(final JoinPoint joinPoint, Log controllerLog, final Exception e, Object jsonResult) {
        try {
            Long startTime = START_TIME_THREAD_LOCAL.get();
            if (startTime == null)
                startTime = System.currentTimeMillis();

            SysOperLog operLog = new SysOperLog();
            operLog.setStatus(0);

            // IP & URL
            try {
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder
                        .getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
                    operLog.setOperIp(getClientIp(request));
                    operLog.setOperUrl(request.getRequestURI());
                    operLog.setRequestMethod(request.getMethod());

                    // Get Username from Token
                    String authHeader = request.getHeader("Authorization");
                    if (authHeader != null && authHeader.startsWith("Bearer ")) {
                        String token = authHeader.substring(7);
                        try {
                            String username = jwtUtils.getUsername(token);
                            operLog.setOperName(username);
                        } catch (Exception ignored) {
                        }
                    }
                }
            } catch (Exception ignored) {
            }

            if (e != null) {
                operLog.setStatus(1);
                operLog.setErrorMsg(e.getMessage());
            }

            // Method implementation class/method
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = joinPoint.getSignature().getName();
            operLog.setMethod(className + "." + methodName + "()");

            // Annotation params
            if (controllerLog != null) {
                operLog.setTitle(controllerLog.title());
                operLog.setBusinessType(controllerLog.businessType().ordinal());

                if (controllerLog.isSaveRequestData()) {
                    setRequestValue(joinPoint, operLog);
                }

                if (controllerLog.isSaveResponseData() && jsonResult != null) {
                    operLog.setJsonResult(JSON.toJSONString(jsonResult));
                }
            }

            operLog.setOperTime(LocalDateTime.now());
            operLog.setCostTime(System.currentTimeMillis() - startTime);

            // Save to DB (Async normally, but here simple sync or injecting a service)
            // Ideally should be async, but for simplicity sync
            operLogMapper.insert(operLog);

        } catch (Exception exp) {
            log.error("==前置通知异常==");
            log.error("异常信息:{}", exp.getMessage());
        } finally {
            START_TIME_THREAD_LOCAL.remove();
        }
    }

    private void setRequestValue(JoinPoint joinPoint, SysOperLog operLog) {
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            try {
                String params = JSON.toJSONString(args);
                // Truncate if too long
                if (params.length() > 2000) {
                    params = params.substring(0, 2000);
                }
                operLog.setOperParam(params);
            } catch (Exception e) {
                // Ignore unserializable args
            }
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
