# Iris PCA & AOP Analiz Projesi

Bu proje, **Iris** veri seti üzerinde Temel Bileşenler Analizi (**PCA**) uygulayan ve **Spring AOP** (Aspect-Oriented Programming) kullanarak loglama, performans ölçümü, veri doğrulama ve hata yönetimini ayrıştıran bir Java uygulamasıdır.

## Klasör Yapısı
- `com.odev.irispca.aspect`: `LoggingAndPerfAspect`, `ValidationAspect`, `ExceptionAspect`
- `com.odev.irispca.model`: `PcaResult`
- `com.odev.irispca.service`: `IPcaService`, `IrisPcaServiceImpl`
- `com.odev.irispca.visualization`: `PcaVisualization` (JFreeChart grafikleri)
- `logs/`: Çalışma zamanı log kayıtları (`application.log`)
- `results/`: Oluşturulan PNG grafik çıktıları
