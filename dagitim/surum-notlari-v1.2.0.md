## OR Bakiye: Hermes telefon widget'ları v1.2.0

**İndir:** aşağıdaki `hermes-telefon-widgetleri-v1.2.0.apk` dosyasını telefona indirin (Android 7.0 ve üzeri).

**SHA-256:** `76b39e5e13b22c352b3d35c3afc7db721293adaa632bb648ab465adb555de4c6`

### Bu sürümde değişen
- **İki sunucu, iki ayrı widget:** "Ana Sunucu · ana-sunucu" (Hermes ve tüm servisler) ve yeni "Bulut Sunucu · bulut-sunucu" (Nextcloud). Her widget yalnız kendi sunucusunun verisini gösterir.
- **Bulut Sunucu widget'ı:** donanım (CPU modeli, çekirdek, RAM, işletim sistemi), CPU/RAM/disk çubukları, sıcaklık ve SSD sağlığı, Nextcloud (depolama, kullanıcı ve etkinlik, sürüm ve güncelleme, cron, veritabanı yedeği), bakım, yedek ve konteyner durumu. Sorun varsa başlık "DİKKAT GEREKİYOR" olur.
- **Ana Sunucu widget'ı:** yeni "Bakım, yedek ve konteyner" bölümü. Activepieces servis listesinden çıktı.
- **Canlı ekran:** widget'a iki kez dokunun. CPU ve RAM 3 saniyede bir yenilenir; son 5 dakika ve son 1 saat (CPU, RAM, ağ) grafik olarak görünür.
- Bakım bilgisi sunucudaki `:3000/images/<sunucu>-bakim.json` dosyasından okunur. Dosya yoksa bu bölüm "veri yok" gösterir; diğer bölümler çalışır.
- **Eski veri yeşil görünmez:** veri Ana Sunucu'da 1 dk'dan, Bulut Sunucu'da 3 dk'dan eskiyse başlık "◌ ESKİ VERİ" olur. Bakım verisi hiç yoksa başlık "bakım verisi yok" der.
- **Yeni bildirimler (iki sunucu için):** çevrim dışı, konteyner sorunu, yedek hatası veya eski yedek, başarısız systemd birimi, Nextcloud bakım modu, eski cron, veritabanı yedeği hatası. Eski bakım verisi yanlış alarm üretmez.
- **Daha az ağ isteği:** servis, Beszel ve bakım verisi 50 sn önbellekte tutulur; 10 sn döngüde yalnız hızlı değişen değerler çekilir.
- **Ekran açılınca hemen yenileme.** Ayarlarda yeni "Xiaomi: otomatik başlatma ve pil ayarı" düğmesi (HyperOS widget'ları durdurmasın).
- **Doğru makine:** Beszel kaydı, ajanın bildirdiği makine adıyla (hostname) seçilir; kayıt adı yanıltamaz. Eşleşme yoksa Hermes widget'ı öbür sunucunun verisini asla göstermez. Uygulamadaki "Beszel girişi" denemesi hangi kaydın hangi widget'a gittiğini yazar. AMD işlemci sıcaklıkları Türkçe adla görünür.
- **Önem sırası:** iki widget'ta bakım, yedek, konteyner ve Nextcloud bölümleri üstte; kaynak ayrıntısı, sıcaklık ve donanım altta. Widget küçültülünce önce ayrıntı kesilir.
- v1.1.16'daki her şey aynen duruyor.

### Güncelleme
Önceki sürümün üzerine kurun; ayarlarınız silinmez. Obtainium kullanıyorsanız güncelleme kendiliğinden gelir. Yeni widget'ı eklemek için ana ekrana uzun basıp Araçlar'dan "Bulut Sunucu · bulut-sunucu"ı seçin. Widget'lar Beszel sistemini önce makine adına (ana-sunucu, bulut-sunucu), sonra kayıt adına göre bulur. Tek sunuculu kurulumda Hermes widget'ı öbür sunucuya ait olmayan ilk sisteme düşer.

### Güvenlik
APK'da anahtar, parola veya kişisel adres yoktur. Sunucunuza düz `http` ile bağlanır; sunucunuzu yalnız Tailscale gibi özel ve şifreli bir ağdan erişilebilir tutun. Beszel için salt okuma kullanıcısı kullanın. SHA-256 değerini yukarıdakiyle karşılaştırın.
