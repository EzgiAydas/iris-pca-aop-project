package com.odev.irispca.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(3)
public class ExceptionAspect {
    private static final Logger logger = LoggerFactory.getLogger(ExceptionAspect.class);

    // 1. Aşama: Hatanın türünü ve mesajını log dosyasına kaydetme
    @AfterThrowing(pointcut = "execution(* com.odev.irispca..*(..))", throwing = "ex")
    public void logExceptionDetails(JoinPoint joinPoint, Throwable ex) {
        String methodName = joinPoint.getSignature().toShortString();
        String exceptionType = ex.getClass().getName();
        String exceptionMessage = ex.getMessage();

        logger.error("[EXCEPTION LOG] Metot: {} | Hata Türü: {} | Mesaj: {}",
                methodName, exceptionType, exceptionMessage);
    }

    // 2. Aşama: Hatanın uygulama seviyesinde ele alınması (Graceful Degradation)
    @Around("execution(* com.odev.irispca.visualization.*.*(..))")
    public Object handleVisualizationException(ProceedingJoinPoint joinPoint) {
        try {
            return joinPoint.proceed();
        } catch (Throwable ex) {
            logger.warn("[EXCEPTION HANDLED] Görselleştirme sırasında hata oluştu ancak ana akış korunuyor. Sebep: {}", ex.getMessage());
            return null;
        }
    }
}
