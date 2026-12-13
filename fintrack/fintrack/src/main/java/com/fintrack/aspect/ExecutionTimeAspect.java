package com.fintrack.aspect;

import com.fintrack.aspect.annotation.TrackExecutionTime;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExecutionTimeAspect {

    private static final Logger logger = LoggerFactory.getLogger(ExecutionTimeAspect.class);

    @Pointcut("@annotation(com.fintrack.aspect.annotation.TrackExecutionTime)")
    public void trackExecutionTimePointcut() {
    }

    @Around("trackExecutionTimePointcut()")
    public Object trackExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        TrackExecutionTime annotation = getAnnotation(joinPoint);

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            String methodName = joinPoint.getSignature().toShortString();
            String className = joinPoint.getTarget().getClass().getSimpleName();
            String logValue = annotation.value().isEmpty() ? methodName : annotation.value();

            logger.info("ExecutionTime | class={} | method={} | duration={}ms | status=SUCCESS",
                    className, logValue, duration);

            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;

            String methodName = joinPoint.getSignature().toShortString();
            String className = joinPoint.getTarget().getClass().getSimpleName();
            String logValue = annotation.value().isEmpty() ? methodName : annotation.value();

            logger.error("ExecutionTime | class={} | method={} | duration={}ms | status=FAILURE | error={}",
                    className, logValue, duration, ex.getMessage());

            throw ex;
        }
    }

    private TrackExecutionTime getAnnotation(ProceedingJoinPoint joinPoint) {
        try {
            var method = joinPoint.getTarget().getClass()
                    .getMethod(joinPoint.getSignature().getName(),
                            getParameterTypes(joinPoint.getArgs()));
            return method.getAnnotation(TrackExecutionTime.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private Class<?>[] getParameterTypes(Object[] args) {
        Class<?>[] types = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            types[i] = args[i] != null ? args[i].getClass() : Object.class;
        }
        return types;
    }
}
