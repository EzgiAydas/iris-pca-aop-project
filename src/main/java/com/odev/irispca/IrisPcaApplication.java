package com.odev.irispca;

import com.odev.irispca.aspect.LoggingAndPerfAspect;
import com.odev.irispca.model.PcaResult;
import com.odev.irispca.service.IPcaService;
import com.odev.irispca.visualization.PcaVisualization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
@EnableAspectJAutoProxy
public class IrisPcaApplication implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(IrisPcaApplication.class);

    private final IPcaService pcaService;
    private final PcaVisualization visualization;
    private final LoggingAndPerfAspect perfAspect;

    public IrisPcaApplication(IPcaService pcaService, PcaVisualization visualization, LoggingAndPerfAspect perfAspect) {
        this.pcaService = pcaService;
        this.visualization = visualization;
        this.perfAspect = perfAspect;
    }

    public static void main(String[] args) {
        new SpringApplicationBuilder(IrisPcaApplication.class)
                .headless(false)
                .run(args);
    }

    @Override
    public void run(String... args) {
        try {
            logger.info("=== IRIS PCA & AOP UYGULAMASI BAŞLATILDI ===");

            // 1. Veri Okuma
            List<String[]> rawRows = pcaService.loadDataset("iris.csv");

            // Ham sayısal verileri ve etiketleri ayırma
            double[][] originalData = new double[rawRows.size()][4];
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < rawRows.size(); i++) {
                for (int j = 0; j < 4; j++) {
                    originalData[i][j] = Double.parseDouble(rawRows.get(i)[j].trim());
                }
                labels.add(rawRows.get(i)[4].trim());
            }

            // 2. Veri Setinin Kapsamı Özeti
            long setosaCount = labels.stream().filter(l -> l.equalsIgnoreCase("Iris-setosa")).count();
            long versicolorCount = labels.stream().filter(l -> l.equalsIgnoreCase("Iris-versicolor")).count();
            long virginicaCount = labels.stream().filter(l -> l.equalsIgnoreCase("Iris-virginica")).count();

            logger.info("=== VERİ SETİ KAPSAMI ===");
            logger.info("Toplam Örnek Sayısı: {} | Özellik Sayısı: 4 (sepal_length, sepal_width, petal_length, petal_width)", rawRows.size());
            logger.info("Sınıf Dağılımı -> Iris-setosa: {}, Iris-versicolor: {}, Iris-virginica: {}", setosaCount, versicolorCount, virginicaCount);

            // 3. Veri Ön İşleme (Standardizasyon)
            double[][] standardizedData = pcaService.preprocessData(rawRows);

            // 4. PCA Uygulama (4 boyuttan 2 boyuta indirgeme)
            PcaResult pcaResult = pcaService.applyPca(standardizedData, originalData, labels, 2);

            logger.info("PC1 Açıklanan Varyans: %{}", String.format("%.2f", pcaResult.getExplainedVarianceRatio()[0]));
            logger.info("PC2 Açıklanan Varyans: %{}", String.format("%.2f", pcaResult.getExplainedVarianceRatio()[1]));

            // 5. Görselleştirme
            visualization.visualizeAll(pcaResult);

            // 6. Hata Yönetimi Testi (ExceptionAspect'in loglamasını görmek için)
            testExceptionHandling();

            // 7. Performans Metrikleri Raporu
            perfAspect.printPerformanceReport();

        } catch (Exception e) {
            logger.error("Ana akışta beklenmeyen hata: {}", e.getMessage());
        }
    }

    private void testExceptionHandling() {
        try {
            logger.info("--- Hata Yönetimi (ExceptionAspect) Test Ediliyor ---");
            pcaService.loadDataset("olmayan_dosya.csv");
        } catch (Exception ignored) {
            logger.info("--- Hata Aspect tarafından yakalanıp loglandı, uygulama güvenle devam ediyor ---");
        }
    }
}