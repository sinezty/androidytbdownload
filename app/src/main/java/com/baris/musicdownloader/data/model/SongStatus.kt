package com.baris.musicdownloader.data.model

enum class SongStatus {
    QUEUED,
    WAITING_WIFI,
    DOWNLOADING,
    PROCESSING,
    DONE,
    FAILED;

    fun toTurkishText(progress: Int = 0): String {
        return when (this) {
            QUEUED -> "Sırada bekliyor"
            WAITING_WIFI -> "Wi-Fi bekleniyor"
            DOWNLOADING -> "İndiriliyor (%$progress)"
            PROCESSING -> "Hazırlanıyor..."
            DONE -> "İndirildi"
            FAILED -> "İndirilemedi"
        }
    }
}
