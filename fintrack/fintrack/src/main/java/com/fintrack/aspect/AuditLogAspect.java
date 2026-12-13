package com.fintrack.aspect;

import com.fintrack.audit.document.AuditLog;
import com.fintrack.audit.repository.AuditLogRepository;
import com.fintrack.security.SecurityUser;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditLogAspect {

    private final AuditLogRepository auditLogRepository;

    public AuditLogAspect(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Pointcut("@annotation(com.fintrack.aspect.annotation.AuditLog)")
    public void auditLogPointcut() {
    }

    @Around("auditLogPointcut()")
    public Object auditLog(ProceedingJoinPoint joinPoint) throws Throwable {
        com.fintrack.aspect.annotation.AuditLog annotation = getAnnotation(joinPoint);

        String action = annotation.action().isEmpty()
                ? joinPoint.getSignature().getName()
                : annotation.action();
        String resourceType = annotation.resourceType();
        String userId = getCurrentUserId();

        AuditLog auditLog = new AuditLog(
                userId,
                action,
                resourceType,
                null,
                buildDetails(joinPoint),
                true,
                null
        );

        try {
            Object result = joinPoint.proceed();

            if (annotation.logResult() && result != null) {
                auditLog.setDetails(auditLog.getDetails() + " | result=" + result.toString());
            }

            auditLogRepository.save(auditLog);
            return result;
        } catch (Throwable ex) {
            auditLog.setSuccess(false);
            auditLog.setErrorMessage(ex.getMessage());
            auditLogRepository.save(auditLog);
            throw ex;
        }
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof SecurityUser) {
            return ((SecurityUser) authentication.getPrincipal()).getId();
        }
        return "system";
    }

    private String buildDetails(ProceedingJoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        return String.format("class=%s | method=%s", className, methodName);
    }

    private com.fintrack.aspect.annotation.AuditLog getAnnotation(ProceedingJoinPoint joinPoint) {
        try {
            var method = joinPoint.getTarget().getClass()
                    .getMethod(joinPoint.getSignature().getName(),
                            getParameterTypes(joinPoint.getArgs()));
            return method.getAnnotation(com.fintrack.aspect.annotation.AuditLog.class);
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
