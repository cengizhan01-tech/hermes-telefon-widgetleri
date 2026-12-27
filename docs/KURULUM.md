# Kurulum: ihtiyacına göre başla

## 1. Yalnız OpenRouter bakiyesi

1. [Son yayımlanmış APK'yı](https://github.com/cengizhan01-tech/hermes-telefon-widgetleri/releases/latest) indir.
2. OR Bakiye uygulamasına kendi OpenRouter anahtarını gir.
3. Ana ekrana OR Bakiye widget'ını ekle.
4. Yenilemeye dokun. Bakiye ve güncelleme zamanını kontrol et.

Bu kullanımda Hermes, Homepage ve Beszel gerekmez. Anahtarı Issue'ya veya ekran görüntüsüne koyma.

## 2. Makine verilerini göster

Bu sürüm, belirli bir kişisel kurulumdan geliştirilmiştir. Genel amaçlı, otomatik sunucu keşfi yapmaz.

| Kullanım | Gerekli bileşenler |
|---|---|
| ana-sunucu temel göstergeleri | Özel ağ, Homepage `:3000`, Hermes paneli `:9119` |
| ana-sunucu ayrıntıları ve tam sağlık durumu | Beszel `:8090` ve `ana-sunucu-bakim.json` |
| bulut-sunucu widget'ı | Beszel `:8090` ve `bulut-sunucu-bakim.json` |
| Kota widget'ları | `codex-kota.json` veya `claude-limit.json` |

Uygulamadaki tek adres, ortak veri merkezidir. Homepage, Beszel ve JSON dosyalarına bu adres üzerinden erişilir.
bulut-sunucu verisi, aynı Beszel merkezi ve Homepage üzerinden okunur. Uygulamaya ikinci bir adres girilmez.
Portlar ve `ana-sunucu` / `bulut-sunucu` eşleştirme adları bu sürümde sabittir.

1. Veri merkezini yalnız Tailscale gibi özel ve şifreli ağda erişilebilir tut.
2. Uygulamadaki **Sunucu adresi** alanına veri merkezinin adresini gir. Port ekleme. Bağlantı http ile kurulur; https desteklenmez.
3. Beszel'de uygulama için salt okuma kullanıcısı oluştur.
4. Beszel'de `ana-sunucu` kaydını bu kullanıcıya ata.
5. Kullanıyorsan `bulut-sunucu` kaydını da aynı kullanıcıya ata.
6. Uygulamadaki **Beszel girişi** denemesini çalıştır.
7. Sonuçta `ana-sunucu` ve `bulut-sunucu` eşleştirmelerini kontrol et.
8. İlgili widget'ı ekle. İlk görünümü büyüterek tüm bölümleri incele.

Beszel'e yönetici hesabıyla bağlanma. Makine adı biliniyorsa kayıt adını değiştirmek eşleştirmeyi değiştirmez.
Kayıt görünmüyorsa önce kullanıcıya sistem atamasını kontrol et. Makine adını rastgele değiştirme.

## 3. Bakım verisini hazırla

Dosya biçimi ve üretim adımları için [Bakım JSON rehberini](BAKIM-JSON.md) kullan.
Uygulama bu dosyaları üretmez. APK'yı kurmak, bakım veri kaynağını otomatik kurmaz.

## 4. Bağlantıyı kontrol et

| Görünen sonuç | Kontrol |
|---|---|
| Beszel girişi başarısız | Adres, özel ağ bağlantısı ve salt okuma hesabı |
| Sistem kullanıcıya atanmamış | Beszel sistem paylaşımı ve makine eşleştirmesi |
| Bakım verisi yok | Homepage dosya yolu ve JSON üretimi |
| Eski veya eksik veri | Kaynak zamanı, zorunlu alanlar ve üretim görevi |
| Widget yenilenmiyor | Android pil kısıtlaması ve otomatik başlatma izni |

Xiaomi cihazlarda uygulamadaki pil/otomatik başlatma yönlendirmesini kullan. Sonuç cihazın Android sürümüne bağlıdır.

## 5. Güvenli güncelleme

Yayımlanmış APK, mevcut uygulamayla aynı imzayı taşımalıdır. Farklı anahtarla derlediğin APK'yı doğrudan güncelleme sayma.
Mevcut uygulamayı kaldırmak yerel ayarları silebilir. Bunu bir güncelleme çözümü olarak otomatik uygulama.
`main` dalındaki kaynak değişiklikleri, son APK'ya henüz girmemiş olabilir. [Değişiklik kaydını](../CHANGELOG.md) kontrol et.
