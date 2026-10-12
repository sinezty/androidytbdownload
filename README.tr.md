# androidytbdownload

<p align="center">
  <img src="app/src/main/res/drawable/ic_launcher_music.xml" width="96" height="96" alt="androidytbdownload Logo" />
</p>

<p align="center">
  <b>Android İçin Yüksek Performanslı YouTube MP3 İndirici ve Araç USB OTG Eşitleyici</b><br>
  <i>Jetpack Compose, Material 3, yt-dlp ve yerel FFmpeg ile geliştirildi.</i>
</p>

<p align="center">
  <a href="README.tr.md">🇹🇷 Türkçe Dokümantasyon</a> &nbsp;|&nbsp;
  <a href="README.md">🇬🇧 English Documentation</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android_10+-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Platform" />
  <img src="https://img.shields.io/badge/Dil-Kotlin_2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Aray%C3%BCz-Jetpack_Compose_Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Compose" />
  <img src="https://img.shields.io/badge/Motor-yt--dlp_+_FFmpeg-FF0000?style=flat-square&logo=youtube&logoColor=white" alt="Motor" />
  <img src="https://img.shields.io/badge/Lisans-MIT-blue?style=flat-square" alt="Lisans" />
</p>

---

## Genel Bakış

**AndroidYoutubeMp3Downloader**, YouTube üzerinden kesintisiz ses dönüştürme ve otomobil ses sistemleri için doğrudan USB OTG aktarımı sağlayan yerel bir Android uygulamasıdır. Kullanıcıyı teknik detaylarla uğraştırmadan; doğrudan sistem paylaşım menüsü üzerinden indirme, ID3 etiketleme ve USB belleğe güvenli kopyalama süreçlerini otomatikleştirir.

---

## Öne Çıkan Yetenekler

### ⚡ Sıfır Eforla İndirme Hattı
* **Sistem Paylaşım Menüsü Entegrasyonu:** YouTube uygulamasında herhangi bir şarkı veya çalma listesinde **Paylaş ➔ Müzik İndirici** seçeneğine dokunarak indirmeyi anında başlatın.
* **Kesintisiz Arka Plan İndirmesi:** Android Foreground Service altyapısı sayesinde ekran kilitliyken veya farklı uygulamalardayken indirmeler duraksamadan tamamlanır.
* **Toplu Çalma Listesi Desteği:** Çalma listesi bağlantılarını otomatik tanır ve listeyi tek onay ile sıraya alır.

### 🚗 Araç Ses Sistemleri Uyumluluğu
* **Otomatik ASCII Karakter Dönüşümü:** Eski veya gömülü araç teyplerinde karakter bozulmalarını önlemek amacıyla dosya adları ve etiketler standart ASCII karakter kümesine uyarlanır (`Ş ➔ S`, `ı ➔ i`, vb.).
* **ID3v2.3 Standardı:** Etiketler ISO-8859-1 uyumlu ID3v2.3 standardında yazılır; böylece multimedya ekranlarında parça ve sanatçı bilgileri hatasız görüntülenir.
* **Gömülü Albüm Kapağı:** Video kapakları yerel FFmpeg ile merkezden kare kırpılarak doğrudan MP3 dosyasına gömülür.

### 💾 USB OTG Bellek Yönetimi
* **Otomatik Sürücü Algılama:** Storage Access Framework (SAF) aracılığıyla telefona takılan USB OTG bellekleri anında tanır.
* **Dosya Sistemi Doğrulama:** Takılan belleğin FAT32 uyumluluğunu kontrol eder ve araç teypleri için biçimlendirme önerisinde bulunur.
* **Toplu ve Tekil Aktarım:** Tüm kütüphaneyi tek tıkla veya istenen parçaları tek tek USB belleğe kopyalama imkanı sunar; mükerrer dosyaları güvenle atlar.

### 🎨 Modern ve Erişilebilir Arayüz
* **Jetpack Compose & Material 3:** Okunabilirliği yüksek, sade ve karanlık tema mimarisi.
* **Dahili Medya Oynatıcı:** AndroidX Media3 ExoPlayer motoru ile indirilen şarkıları uygulama içerisinden anında dinleme.
* **Çift Dil Desteği:** Telefonun sistem diline göre otomatik Türkçe ve İngilizce dil seçimi.

---

## Teknik Mimari ve Kullanılan Teknolojiler

* **Arayüz Katmanı:** Jetpack Compose, Material 3, Coil Compose
* **Ses İndirme Motoru:** [youtubedl-android](https://github.com/junkfood02/youtubedl-android) (Gömülü Python 3.8 + yt-dlp)
* **Medya Kodlama:** Yerel FFmpeg 64-bit (`arm64-v8a`)
* **Veritabanı ve Depolama:** Android Room 2.6.1 & DataStore Preferences
* **Oynatma:** AndroidX Media3 ExoPlayer
* **Eşzamanlılık:** Kotlin Coroutines & StateFlow

---

## Kurulum ve Kullanım

### Gereksinimler
* Android 10 (API düzeyi 29) veya üzeri
* `arm64-v8a` mimarisine sahip Android cihaz

### APK Kurulumu
1. Derlenmiş ve optimize edilmiş release APK dosyasını edinin:
   - `MuzikIndirici-v1.0.0-release.apk`
2. ADB ile doğrudan yükleyin:
   ```bash
   adb install -r MuzikIndirici-v1.0.0-release.apk
   ```
3. Uygulama açılışında bildirim iznini verin ve arka plan indirmelerinin kısıtlanmaması için pil tasarrufundan muaf tutun.

---

## Kaynak Koddan Derleme

```bash
git clone https://github.com/sinezty/androidytbdownload.git
cd androidytbdownload
```

* **Debug Sürümü:**
  ```bash
  ./gradlew assembleDebug
  ```
* **Optimize Release Sürümü (R8 / ProGuard):**
  ```bash
  ./gradlew assembleRelease
  ```

---

## Geliştirici

**BarışY** tarafından geliştirilmiştir:
* GitHub: [@sinezty](https://github.com/sinezty)
* Proje Bağlantısı: [androidytbdownload](https://github.com/sinezty/androidytbdownload)

---

## Lisans

Bu proje MIT Lisansı ile lisanslanmıştır - ayrıntılar için [LICENSE](LICENSE) dosyasına göz atabilirsiniz.
