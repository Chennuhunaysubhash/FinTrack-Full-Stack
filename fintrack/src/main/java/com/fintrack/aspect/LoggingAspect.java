package com.fintrack.aspect;

import com.fintrack.aspect.annotation.LogExecution;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("@annotation(com.fintrack.aspect.annotation.LogExecution)")
    public void logExecutionPointcut() {
    }

    @Around("logExecutionPointcut()")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String correlationId = MDC.get("correlation.id");
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        long startTime = System.currentTimeMillis();

        logger.info("Service entry | class={} | method={} | correlationId={}",
                className, methodName, correlationId);

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            logger.info("Service exit | class={} | method={} | duration={}ms | correlationId={} | status=SUCCESS",
                    className, methodName, duration, correlationId);

            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;

            logger.error("Service error | class={} | method={} | duration={}ms | correlationId={} | status=FAILURE | error={}",
                    className, methodName, duration, correlationId, ex.getMessage());

            throw ex;
        }
    }
}
