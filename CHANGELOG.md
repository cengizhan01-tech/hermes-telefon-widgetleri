# Değişiklik kaydı

## v1.2.1 — Aralık 2026

- Eski, zaman damgasız veya yenilenme anı geçmiş ChatGPT/Codex kotası bildirim üretmiyor.
- Girilen adreste hiç çalışırken görülmemiş servis "kapandı" bildirimi üretmiyor.
- Ayar ekranı bağlantının http olduğunu yazıyor; `https://` girişinde ayrıca uyarıyor.
- Sunucu adları `ana-sunucu` ve `bulut-sunucu` oldu. **Kendi kurulumunuzda Beszel adlarını ve bakım JSON dosya adlarını buna göre değiştirin.**
- Kota, servis ve https kuralları için `tests/UyariTest.java` eklendi.
- Eski bakım dosyasının konteyner alarmına katılması engellendi.
- Bilinmeyen veri, önceki alarmı otomatik olarak düzelmiş saymıyor.
- ana-sunucu başlığı bakım, yedek ve konteyner durumunu birlikte değerlendiriyor.
- Eksik bakım alanları ve başarısız Beszel konteyner sorgusu sağlıklı sayılmıyor.
- bulut-sunucu canlı ekranı eski ve çevrim dışı ölçümleri grafiğe eklemiyor.
- Canlı ekran aynı anda tek sorgu yürütüyor; önceki ekran oturumunun sonuçlarını yok sayıyor.
- Kurulum rehberi, anonim JSON örnekleri ve regresyon kontrolleri eklendi.
- Şematik tanıtım görselleri eklendi. Gerçek telefon ekranı olarak sunulmuyor.

Bu düzeltmeler v1.2.0 APK'da bulunmaz.

## v1.2.0 — 9 Kasım 2026

İki ayrı makine widget'ı, canlı grafik ekranı, bakım ve yedek bilgileri.
[Yayımlanan APK ve sürüm notları](https://github.com/cengizhan01-tech/hermes-telefon-widgetleri/releases/tag/v1.2.0)
