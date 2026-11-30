# Iris Veri Seti Üzerinde PCA Analizi ve AOP Tabanlı İzleme Sistemi

Bu proje, **Nesneye Yönelik Programlama (OOP)** dersi kapsamında makine öğrenmesinde yaygın olarak kullanılan **Iris veri seti** üzerinde **Temel Bileşenler Analizi (PCA)** gerçekleştirmekte ve tüm uygulama yaşam döngüsünü **Aspect-Oriented Programming (AOP)** yaklaşımı ile izlemekte, loglamakta ve performans analizini yapmaktadır.

---

## Sistem Mimarisi Karşılaştırması: Geleneksel Yaklaşım vs. Katmanlı OOP + AOP Mimarisi

Projede, iş mantığı ile sistem gereksinimlerinin iç içe geçtiği monolitik yapı yerine **Tek Sorumluluk İlkesi (SRP)** ve **AOP** tabanlı modüler bir mimari tercih edilmiştir:

| Değerlendirme Kriteri | Geleneksel Monolitik Yaklaşım | Bu Projede Uygulanan Katmanlı OOP + AOP Mimarisi |
| :--- | :--- | :--- |
| **Kod Organizasyonu** | Veri okuma, PCA hesabı, loglama ve grafik çizimi tek sınıfta toplanır. | `model`, `service`, `visualization` ve `aspect` paketleri ile sorumluluklar ayrılmıştır. |
| **Loglama ve Performans** | Her metodun içine `System.out.println` ve `System.nanoTime()` kodları yazılır. | `LoggingAndPerfAspect` sınıfı ile iş mantığına tek satır eklenmeden otomatik ölçülür. |
| **Veri Doğrulama** | Her metodun başında tekrarlayan `if (data == null)` kontrolleri yer alır. | `ValidationAspect` (`@Before`) tüm servis girdilerini merkezi olarak denetler. |
| **Hata Yönetimi** | Her metodun içine dağınık `try-catch` blokları eklenir. | `ExceptionAspect` (`@AfterThrowing`) hataları merkezi yakalayıp log dosyasına yazar. |
| **Görselleştirme** | Hesaplama sınıfının içinde grafik çizim kodları bulunur. | `PcaVisualization` sınıfı grafik üretimini tamamen izole bir katmanda yürütür. |
| **Bakım ve Genişletilebilirlik** | Yeni bir analiz veya log kuralı eklemek tüm sınıfları değiştirmeyi gerektirir. | `IPcaService` arayüzü ve Pointcut tanımları sayesinde mevcut kod bozulmadan genişletilir. |

---

## Kullanılan Teknolojiler ve Kütüphaneler

* **Java 17+:** Modern Java dil özellikleri ve tip güvenliği için.
* **Spring Boot (v3.2.5) & Spring AOP:** Dependency Injection (Bağımlılık Enjeksiyonu) ve `@Aspect`, `@Pointcut`, `@Before`, `@Around`, `@AfterReturning`, `@AfterThrowing` yapıları için.
* **Smile ML (v3.1.1):** Z-Score standardizasyonu (`Standardizer`) ve Temel Bileşenler Analizi (`PCA`) matematiksel hesaplamaları için.
* **XChart (v3.8.8):** PCA öncesi ham veri dağılımı, PCA sonrası 2D kümeleme ve açıklanan varyans oranları grafiklerinin üretimi için.
* **SLF4J & Logback:** `logback.xml` yapılandırması üzerinden konsol ve dosya (`logs/application.log`) tabanlı log yönetimi için.

---

## Proje Klasör Yapısı

* `pom.xml` — Maven bağımlılık ve derleme yapılandırması
* `README.md` — Proje dokümantasyonu
* `logs/`
  * `application.log` — AOP tarafından üretilen işlem, performans ve hata kayıtları
* `results/`
  * `1_pca_oncesi.png` — Ham veri dağılım grafiği (*Sepal Length vs Sepal Width*)
  * `2_pca_sonrasi_2d.png` — 2 boyutlu PCA projeksiyon grafiği (*PC1 vs PC2*)
  * `3_aciklanan_varyans.png` — Temel bileşenlerin açıkladığı varyans oranları grafiği
* `src/main/`
  * `java/com/odev/irispca/`
    * `IrisPcaApplication.java` — Ana uygulama giriş noktası, iş akışı ve hata test senaryosu
    * `aspect/`
      * `ExceptionAspect.java` — Merkezi hata yakalama (`@AfterThrowing`) ve istisna loglama katmanı
      * `LoggingAndPerfAspect.java` — Metot yaşam döngüsü loglama, süre (`ms`) ve bellek (`KB`) ölçüm katmanı
      * `ValidationAspect.java` — Girdi verisi doğrulama (`null`, boş veri, `NaN`/`Infinite` kontrolü) katmanı
    * `model/`
      * `PcaResult.java` — PCA çıktılarını kapsülleyen (*Encapsulation*) değişmez veri modeli
    * `service/`
      * `IPcaService.java` — Soyutlama (*Abstraction*) sağlayan servis arayüzü
      * `IrisPcaServiceImpl.java` — Veri yükleme, Z-Score ön işleme ve PCA iş mantığı uygulaması
    * `visualization/`
      * `PcaVisualization.java` — Analiz grafiklerini oluşturan ve `results/` klasörüne kaydeden sınıf
  * `resources/`
    * `application.properties` — Uygulama konfigürasyon ayarları
    * `iris.csv` — 150 örnek ve 4 özellikten oluşan Iris veri seti
    * `logback.xml` — Log formatı ve `logs/application.log` çıktı yapılandırması

---

## Uygulanan OOP ve AOP Yaklaşımları

### Nesneye Yönelik Programlama (OOP) İlkeleri
1. **Abstraction (Soyutlama):** `IPcaService` arayüzü ile veri yükleme, ön işleme ve PCA adımlarının sözleşmesi tanımlanmış; uygulama detayları arayüz arkasında gizlenmiştir.
2. **Encapsulation (Kapsülleme):** `PcaResult` sınıfı ile projeksiyon matrisi (`projectedData`), sınıf etiketleri (`labels`) ve açıklanan varyans oranları (`varianceRatios`) tek bir güvenli nesne altında kapsüllenmiştir.
3. **Single Responsibility Principle (Tek Sorumluluk İlkesi):** Matematiksel PCA analizi (`service`), grafik üretimi (`visualization`) ve kesişen ilgiler (`aspect`) birbirinden tamamen bağımsız sınıflara bölünmüştür.
4. **Dependency Injection (Bağımlılık Enjeksiyonu):** `IrisPcaApplication` içerisinde servis bağımlılıkları Spring IoC konteyneri ve Constructor Injection aracılığıyla yönetilmektedir.

### Aspect-Oriented Programming (AOP) Katmanları
* **`ValidationAspect` (`@Before`):** `com.odev.irispca.service` paketindeki metotlar çalışmadan önce devreye girerek girdi parametrelerinin `null`, boş dizi/tablo veya geçersiz sayısal değer (`Double.NaN`, `Double.isInfinite`) içerip içermediğini kontrol eder; hatalı veriyi iş mantığına ulaşmadan engeller.
* **`LoggingAndPerfAspect` (`@Before`, `@Around`, `@AfterReturning`):** Servis metotlarının başlangıç ve tamamlanma anlarını loglar; `@Around` tavsiyesi ile her metodun çalışma süresini milisaniye (`ms`) cinsinden ve bellek tüketim farkını kilobayt (`KB`) cinsinden hesaplayarak performans özet raporunu oluşturur.
* **`ExceptionAspect` (`@AfterThrowing`):** Çalışma zamanında fırlatılan tüm istisnaları metot içine `try-catch` yazılmasına gerek kalmadan yakalar; sınıf adı, istisna türü ve hata mesajı ile birlikte `logs/application.log` dosyasına kaydeder.

---

## Kurulum ve Çalıştırma

1. Projeyi **IntelliJ IDEA** veya Maven destekli bir IDE ile açın.
2. `pom.xml` üzerindeki Maven bağımlılıklarının yüklenmesini tamamlayın (`mvn clean install`).
3. `src/main/java/com/odev/irispca/IrisPcaApplication.java` sınıfını çalıştırın.
4. Uygulama tamamlandığında üretilen çıktıları kontrol edin:
   * **Görsel Çıktılar:** `results/` klasörü altında oluşan `1_pca_oncesi.png`, `2_pca_sonrasi_2d.png` ve `3_aciklanan_varyans.png` dosyaları.
   * **Log ve Performans Kayıtları:** `logs/application.log` dosyası içerisindeki `[AOP-DOĞRULAMA]`, `[AOP-LOG]`, `[AOP-PERF]` ve `[AOP-HATA]` kayıtları.

---

## PCA Analiz Bulguları ve Yorumu

* **Veri Ön İşleme:** Farklı ölçeklerdeki 4 morfolojik özellik (`sepal_length`, `sepal_width`, `petal_length`, `petal_width`), Z-Score standardizasyonu ile ortalaması `0`, standart sapması `1` olacak şekilde ölçeklendirilmiştir.
* **PC1 (Birinci Temel Bileşen):** Toplam veri varyansının **%72,96**'sını tek başına açıklamaktadır.
* **PC2 (İkinci Temel Bileşen):** Toplam veri varyansının **%22,85**'ini açıklamaktadır.
* **Sonuç:** 4 boyutlu Iris veri seti 2 boyuta indirgendiğinde toplam bilginin **%95,81**'i korunmuştur. Üretilen `2_pca_sonrasi_2d.png` grafiğinde **Setosa** türünün diğer türlerden doğrusal olarak tamamen ayrıştığı, **Versicolor** ve **Virginica** türlerinin ise kendi içlerinde tutarlı kümeler oluşturduğu gözlemlenmiştir.
