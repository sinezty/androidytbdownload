# AndroidYoutubeMp3Downloader

<p align="center">
  <img src="docs/icon.svg" width="96" height="96" alt="AndroidYoutubeMp3Downloader Logo" />
</p>

<p align="center">
  <b>Android İçin Yüksek Hızlı YouTube MP3 İndirici & Araç USB OTG Eşitleyici</b><br>
  <i>Jetpack Compose, Material 3, gömülü yt-dlp ve yerel 64-bit FFmpeg ile geliştirildi.</i>
</p>

<p align="center">
  <a href="README.tr.md">🇹🇷 Türkçe</a> &nbsp;|&nbsp;
  <a href="README.md">🇬🇧 English</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Versiyon-v2.0.0-E50914?style=flat-square" alt="Version" />
  <img src="https://img.shields.io/badge/Platform-Android_10+-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Platform" />
  <img src="https://img.shields.io/badge/Dil-Kotlin_2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Aray%C3%BCz-Jetpack_Compose_Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Compose" />
  <img src="https://img.shields.io/badge/Motor-yt--dlp_+_FFmpeg-FF0000?style=flat-square&logo=youtube&logoColor=white" alt="Engine" />
  <img src="https://img.shields.io/badge/Lisans-MIT-blue?style=flat-square" alt="Lisans" />
</p>

---

## 📸 Ekran Görüntüleri

<table align="center">
  <tr>
    <td align="center" width="25%">
      <b>Kütüphane & İndirme Durumu</b><br><br>
      <img src="docs/screenshots/01_playlist_view.png" width="220" alt="Parça Listesi" />
    </td>
    <td align="center" width="25%">
      <b>Dahili ExoPlayer Oynatıcı</b><br><br>
      <img src="docs/screenshots/02_mini_player.png" width="220" alt="Medya Oynatıcı" />
    </td>
    <td align="center" width="25%">
      <b>Gelişmiş / Gizli Ayarlar</b><br><br>
      <img src="docs/screenshots/03_settings.png" width="220" alt="Gizli Ayarlar" />
    </td>
    <td align="center" width="25%">
      <b>Sade Başlangıç Ekranı</b><br><br>
      <img src="docs/screenshots/04_empty_state.png" width="220" alt="Başlangıç" />
    </td>
  </tr>
</table>

---

## 📖 Genel Bakış

**AndroidYoutubeMp3Downloader**, YouTube üzerinden parça ve çalma listelerini en yüksek hızda 320 kbps MP3 formatına dönüştüren ve araç ses sistemlerinde (oto teyp, multimedya ekranı) sorunsuz dinlenebilmesi için **USB OTG belleklere otomatik aktaran** modern bir Android uygulamasıdır.

Kullanıcıyı hiçbir karmaşık ayarla uğraştırmaz: YouTube uygulamasından **Paylaş ➔ Müzik İndirici**'ye dokunmanız yeterlidir. İndirme arka planda tamamlanır, otomobiller için etiketleri temizlenir ve takılı bir USB bellek varsa doğrudan ana dizinine kopyalanır.

---

## 🚀 Öne Çıkan Özellikler

### ⚡ Sıfır Eforla Hızlı İndirme
* **Sistem Paylaşım Menüsü (Share Sheet):** YouTube uygulamasında herhangi bir video veya çalma listesindeyken doğrudan paylaşım menüsü üzerinden indirmeyi başlatın.
* **YouTube Hız Sınırlaması Koruması (Bypass):** YouTube'un mobil araçlara uyguladığı yavaş indirme limitlerini aşmak için çoklu istemci motoru (`android, ios, web`) ve 4 kanallı paralel parça indirme (`--concurrent-fragments 4`) kullanılır. Parçalar saniyeler içinde iner.
* **Toplu Çalma Listesi (Playlist) Desteği:** Çalma listesi linklerini otomatik algılar ve tek onayla tüm listeyi sıraya ekler.
* **Arka Plan Servisi (Foreground Service):** Telefon kilitliyken veya başka bir uygulamadayken indirmeler duraksamadan devam eder.

### 🚗 Araç Teypleri İçin %100 Uyumluluk
* **Otomatik ASCII Normalizasyonu:** Eski nesil araç teyplerinde, yat ekranlarında ve oto multimedya sistemlerinde karakter bozulmalarını (`?`, `_`, bozuk harfler) engellemek için Türkçe karakterler standart ASCII eşdeğerlerine dönüştürülür (`Ş ➔ S`, `ı ➔ i`, `ğ ➔ g`, `ü ➔ u`, `ö ➔ o`, `ç ➔ c`).
* **ID3v2.3 ISO-8859-1 Standardı:** Tüm MP3 etiketleri, otomobil teyplerinin evrensel standardı olan ID3v2.3 formatında yazılır. Sanatçı, parça ve albüm bilgileri ekranda eksiksiz görünür.
* **Gömülü 300x300 Albüm Kapağı:** Video kapak görselleri yerel FFmpeg motoru ile merkezden kare kırpılarak doğrudan MP3 dosyasına gömülür.

### 💾 Akıllı USB OTG Senkronizasyonu
* **Doğrudan Kök Dizine Yazma:** Şarkılar araç teyplerinin klasör gezinmesini zorlaştırmamak adına belleğin doğrudan ana dizinine (`/`) aktarılır.
* **Otomatik Arka Plan Senkronizasyonu:** USB bellek takılı ve izinliyse, yeni inen parçalar kullanıcıdan buton beklemeden arka planda anında belleğe kopyalanır.
* **Anlık Donanım Algılama:** Donanım yayınları (`BroadcastReceiver`) ve `StorageVolumeCallback` ile USB belleğin takıldığı veya çıkarıldığı an ekranda anında güncellenir.
* **Kopya & Yarım Dosya Koruması:** Bellekte zaten eksiksiz bulunan parçalar yeniden yazılmaz; önceki bağlantı kopması nedeniyle yarım kalan dosyalar tespit edilerek temizlenir.
* **Eşzamanlılık Kilidi (`Mutex`):** Arka plan indirme servisi ile kullanıcı manuel aktarımının çakışarak belleği bozması engellenir.

### 🎨 Modern, Kompakt ve Ergonomik Arayüz
* **Jetpack Compose & Material 3:** Gece ve gündüz gözü yormayan yüksek kontrastlı koyu tema.
* **Dahili Mini Medya Oynatıcı:** AndroidX Media3 ExoPlayer motoru ile indirilen şarkıları uygulama içerisinden anında dinleme, duraklatma ve sarma.
* **Çift Dil Desteği:** Sistem diline göre otomatik Türkçe ve İngilizce arayüz geçişi.
* **Kompakt Durum Çubuğu:** Yüksek DPI ekranlarda alanı işgal etmeyen minimal USB bildirim kartı.

---

## 🛠️ Teknik Mimari

| Katman | Teknoloji | Açıklama |
|---|---|---|
| **Arayüz (UI)** | Jetpack Compose + Material 3 | Bildirime dayalı modern arayüz bileşenleri |
| **Görsel Yükleme** | Coil Compose 2.7.0 | Resim önbellekleme ve asenkron yükleme |
| **İndirme Motoru** | `youtubedl-android` 0.18.1 | Gömülü Python 3.8 + yt-dlp çalışma ortamı |
| **Medya Kodlama** | Native FFmpeg (`arm64-v8a`) | 64-bit yerel derlenmiş ses işleme ve ID3 etiketleme |
| **Veritabanı** | Room 2.6.1 + KSP | SQLite tabanlı şarkı ve USB bellek geçmişi |
| **Ayarlar** | DataStore Preferences 1.1.1 | Tip güvenli kullanıcı tercihleri |
| **Medya Oynatma** | AndroidX Media3 ExoPlayer 1.5.0 | Düşük gecikmeli yerel ses oynatma motoru |
| **Arka Plan Görevleri** | WorkManager 2.10.0 | Günlük yt-dlp sessiz güncelleme denetimi |
| **Eşzamanlılık** | Kotlin Coroutines + StateFlow | Asenkron ve reaktif veri akışları |
| **Optimizasyon** | ProGuard / R8 Shrinkage | 118 MB'tan ~58 MB'a küçültülmüş, sıfır çökme garantili çalışma |

---

## 📲 Kurulum

### Hazır APK İle Yükleme (Önerilen)
1. [Releases](../../releases) sekmesinden en son kararlı sürümü indirin:
   - **`MuzikIndirici-v2.0.0-release.apk`**
2. Cihazınızda dosyaya dokunarak kurun veya ADB ile yükleyin:
   ```bash
   adb install -r MuzikIndirici-v2.0.0-release.apk
   ```
3. Uygulamayı ilk açtığınızda bildirim iznini verin ve arka plan indirmelerinin uyku moduna girmemesi için pil tasarrufundan muaf tutun.

---

## 💻 Kaynak Koddan Derleme

### Gereksinimler
* Android Studio Ladybug (2024.2+) veya üzeri
* JDK 17
* Android SDK Platform 35
* `arm64-v8a` mimarisine sahip hedef cihaz veya emülatör

```bash
# Depoyu klonlayın
git clone https://github.com/sinezty/androidytbdownload.git
cd androidytbdownload

# Debug derlemesi:
./gradlew assembleDebug

# Optimize edilmiş imzalı Release derlemesi:
./gradlew assembleRelease
```

Derlenen APK `app/build/outputs/apk/release/app-release.apk` konumunda oluşturulacaktır.

---

## 👨‍💻 Geliştirici

**BarışY**
* GitHub: [@sinezty](https://github.com/sinezty)
* Proje Deposu: [androidytbdownload](https://github.com/sinezty/androidytbdownload)

Görüş, öneri veya hata bildirimleriniz için [Issues](../../issues) bölümünden iletişime geçebilirsiniz.

---

## 📄 Lisans

Bu proje **MIT Lisansı** ile lisanslanmıştır. Ayrıntılar için [LICENSE](LICENSE) dosyasına göz atabilirsiniz.
