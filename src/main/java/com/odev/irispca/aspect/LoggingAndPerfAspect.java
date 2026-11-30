package com.odev.irispca.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Aspect
@Component
@Order(2)
public class LoggingAndPerfAspect {
    private static final Logger logger = LoggerFactory.getLogger(LoggingAndPerfAspect.class);

    private final Map<String, AtomicLong> totalTimeMap = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> methodCountMap = new ConcurrentHashMap<>();

    @Around("execution(* com.odev.irispca.service.*.*(..)) || execution(* com.odev.irispca.visualization.*.*(..))")
    public Object measurePerformanceAndLog(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        logger.info("[START] Metot çalışmaya başladı: {}", methodName);

        long startTime = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            long executionTimeNs = System.nanoTime() - startTime;
            double executionTimeMs = executionTimeNs / 1_000_000.0;

            totalTimeMap.computeIfAbsent(methodName, k -> new AtomicLong(0)).addAndGet(executionTimeNs);
            int count = methodCountMap.computeIfAbsent(methodName, k -> new AtomicInteger(0)).incrementAndGet();

            logger.info("[END] Metot tamamlandı: {} | Execution Time: {} ms", methodName, String.format("%.3f", executionTimeMs));
            return result;
        } catch (Throwable ex) {
            long executionTimeNs = System.nanoTime() - startTime;
            logger.error("[ABORT] Metot hata ile sonlandı: {} | Geçen Süre: {} ms", methodName, String.format("%.3f", executionTimeNs / 1_000_000.0));
            throw ex;
        }
    }

    public void printPerformanceReport() {
        StringBuilder report = new StringBuilder("\n==================== PERFORMANS METRİKLERİ RAPORU ====================\n");
        report.append(String.format("%-45s | %-10s | %-15s | %-15s\n", "Metot Adı", "Count", "Total Time (ms)", "Avg Time (ms)"));
        report.append("-----------------------------------------------------------------------------------------------\n");

        for (String method : methodCountMap.keySet()) {
            int count = methodCountMap.get(method).get();
            double totalMs = totalTimeMap.get(method).get() / 1_000_000.0;
            double avgMs = totalMs / count;

            report.append(String.format("%-45s | %-10d | %-15.3f | %-15.3f\n", method, count, totalMs, avgMs));
        }
        report.append("===============================================================================================\n");
        logger.info(report.toString());
    }
}
