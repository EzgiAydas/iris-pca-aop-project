package com.odev.irispca.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Aspect
@Component
@Order(1)
public class ValidationAspect {
    private static final Logger logger = LoggerFactory.getLogger(ValidationAspect.class);

    @Before("execution(* com.odev.irispca.service.IPcaService.preprocessData(..)) && args(rawRows)")
    public void validateRawData(JoinPoint joinPoint, List<String[]> rawRows) {
        logger.info("[VALIDATION] Ham veri kontrol ediliyor...");
        if (rawRows == null || rawRows.isEmpty()) {
            throw new IllegalArgumentException("Veri seti boş olamaz!");
        }
        for (String[] row : rawRows) {
            if (row.length < 5) {
                throw new IllegalArgumentException("Eksik sütun tespit edildi! En az 5 sütun bekleniyor.");
            }
        }
        logger.info("[VALIDATION] Veri doğrulama başarılı. Toplam satır: {}", rawRows.size());
    }

    @Before("execution(* com.odev.irispca.service.IPcaService.applyPca(..)) && args(standardizedData, originalData, labels, targetComponents)")
    public void validatePcaInputs(double[][] standardizedData, double[][] originalData, List<String> labels, int targetComponents) {
        if (standardizedData == null || standardizedData.length == 0) {
            throw new IllegalArgumentException("Standardize edilmiş veri matrisi boş!");
        }
        if (targetComponents < 1 || targetComponents > standardizedData[0].length) {
            throw new IllegalArgumentException("Hedef bileşen sayısı (k) 1 ile " + standardizedData[0].length + " arasında olmalıdır.");
        }
    }
}
