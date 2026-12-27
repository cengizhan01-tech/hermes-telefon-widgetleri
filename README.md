# Hermes telefon widget'ları

OpenRouter bakiyenizi, Hermes sunucunuzun durumunu ve ChatGPT/Codex ile Claude limitlerini Android ana ekranında izleyin. Tek uygulamada beş ayrıntılı widget ve bir Durum Şeridi bulunur. İki sunucu ayrı ayrı izlenebilir; sunucu widget'ına iki kez dokununca canlı ekran açılır. ana-sunucu temel verileri kendi Hermes Agent + Homepage kurulumunuzdan gelir. bulut-sunucu için Beszel gerekir; ana-sunucu ayrıntıları da Beszel kullanır. Erişim için Tailscale gibi özel bir ağ kullanın. Saf Java, Gradle yok (`aapt2 + javac + d8 + apksigner`).

[Kurulum rehberi](docs/KURULUM.md) · [APK indir](https://github.com/cengizhan01-tech/hermes-telefon-widgetleri/releases/latest) · [Değişiklikler](CHANGELOG.md) · [Hata / öneri](https://github.com/cengizhan01-tech/hermes-telefon-widgetleri/issues/new/choose)

> **v1.2.1:** Yanlış kota ve servis uyarıları düzeltildi. Sunucu adları `ana-sunucu` ve `bulut-sunucu` oldu; v1.2.0'dan geçiyorsanız Beszel ve bakım JSON adlarınızı değiştirin. Ayrıntılar [değişiklik kaydında](CHANGELOG.md).

## Görünüm

İki makine ve canlı ekran için aşağıdaki çizimler, bölümlerin işlevini anlatır. **Gerçek ekran görüntüsü değildir.** Kişisel veri içermez.

<p>
  <img src="docs/images/ana-sunucu-sema.svg" alt="ana-sunucu widget bölümlerinin şeması; gerçek ekran değildir" width="280">
  <img src="docs/images/bulut-sunucu-sema.svg" alt="bulut-sunucu widget bölümlerinin şeması; gerçek ekran değildir" width="280">
  <img src="docs/images/canli-sema.svg" alt="Canlı görünüm özelliklerinin şeması; gerçek ekran değildir" width="280">
</p>

<details>
<summary>Önceki sürümden telefon önizlemeleri</summary>

Bu önizlemeler gerçek telefon ekran görüntülerinden hazırlandı ve gizlilik için yapay zekâ ile düzenlendi. Kişisel bakiye ve profil bilgileri gizlendi. Görseller tanıtım amaçlıdır; görünen değerler güncel kullanım veya teknik doğrulama kanıtı değildir.

<p>
  <a href="docs/images/kota-widgetleri-gizlenmis.png"><img src="docs/images/kota-widgetleri-gizlenmis.png" alt="ChatGPT Kota ve Claude Limiti widget'larının gizlilik için düzenlenmiş görünümü" width="360"></a>
  <a href="docs/images/bakiye-sunucu-widgetleri-gizlenmis.png"><img src="docs/images/bakiye-sunucu-widgetleri-gizlenmis.png" alt="OpenRouter Bakiye, Hermes Sunucu ve Durum Şeridi widget'larının gizlilik için düzenlenmiş görünümü" width="360"></a>
</p>

</details>

**Hızlı başlangıç:** [Son sürümden](https://github.com/cengizhan01-tech/hermes-telefon-widgetleri/releases/latest) APK'yı indirin ve uygulamayı kurun. Sonra ihtiyacınıza uygun yolu seçin:

1. **Yalnız OpenRouter bakiyesi:** Uygulamaya kendi OpenRouter anahtarınızı girin. Ana ekrana **OR Bakiye** widget'ını ekleyin. Bakiye görünüyorsa kurulum tamamdır. Sunucu adresi gerekmez.
2. **Kendi Hermes sunucum:** Uygulamaya yalnız özel ağınızdan erişilen sunucu adresini girin. **Ana Sunucu · ana-sunucu** widget'ını ekleyin. Sunucu durumu güncelleniyorsa bağlantı çalışıyor. İkinci sunucunuz (örneğin Nextcloud) varsa **Bulut Sunucu · bulut-sunucu** widget'ını da ekleyin. **ChatGPT Kota** ve **Claude Limiti** için kendi kota JSON dosyalarınız gerekir. **Durum Şeridi**, diğer widget'ların önbelleğini kullanır.

**Kurz auf Deutsch:** Diese Android-Widgets zeigen je nach Einrichtung dein OpenRouter-Guthaben oder Daten deines eigenen Hermes-Servers. Für das Guthaben genügt dein OpenRouter-Zugang. Für Server- und Limitdaten brauchst du deine eigene Einrichtung. Die App-Oberfläche ist auf Türkisch.

**Short in English:** These Android widgets can show your OpenRouter balance or data from your own Hermes server, depending on your setup. Balance needs your OpenRouter access. Server and limit data need your own setup. The app interface is in Turkish.

| Widget | Boyut | Ne gösterir | Neye ihtiyaç duyar |
|---|---|---|---|
| **OR Bakiye** (OpenRouter) | 5×8 | harcama hızı, bitiş tahmini, 12 saatlik grafik, etkin model, anahtar/limit özeti | yalnız OpenRouter API anahtarı |
| **Ana Sunucu · ana-sunucu** | 5×8 | sunucu durumu (işlemci/bellek/disk/açık kalma süresi), servisler, etkin Hermes modeli, bakım, yedek ve konteyner satırı | sunucu adresi + Homepage + Hermes paneli (+ Beszel, + bakım JSON'u) |
| **Bulut Sunucu · bulut-sunucu** | 5×8 önerilir | ikinci sunucunun donanımı, işlemci/bellek/disk, sıcaklık, Nextcloud (sürüm, depolama, kullanıcı, cron, veritabanı yedeği), bakım, yedek, konteynerler | sunucu adresi + Beszel + bakım JSON'u |
| **ChatGPT Kota** | 5×9 | 5 saatlik ve haftalık Codex kotası, geri sayım, %90 / %85 üstünde bildirim | sunucu adresi + kota JSON'u |
| **Claude Limiti** | 5×9 | 5 saatlik ve haftalık Claude planı, ek kullanım, tempo ve bitiş tahmini | sunucu adresi + kota JSON'u |
| **Durum Şeridi** | 5×1 | Hermes durumu, kota yüzdeleri, sunucu CPU bilgisi ve uyarılar | diğer widget'ların önbelleği; doğrudan ağ isteği yok |

Boyutlar öneridir. Sunucu widget tanımları başlangıçta 5×4 kullanır; tüm bölümler için 5×8’e büyütün. Başlatıcıya göre görünüm değişebilir.

## Kurulum önerisi: Obtainium (otomatik güncellemeli)
[Obtainium](https://github.com/ImranR98/Obtainium), uygulamaları doğrudan GitHub Sürümleri'nden kuran ve yeni sürüm çıkınca sizi uyaran ücretsiz bir Android uygulamasıdır. Bu depoyu bir kez eklersiniz, sonrası otomatik gider:
1. Obtainium'u telefona kurun ([Sürümler sayfası](https://github.com/ImranR98/Obtainium/releases) veya F-Droid).
2. Obtainium'da **Uygulama ekle** (+) deyip şu adresi yapıştırın, sonra **Ekle**'ye ve **Kur**'a basın:

```
https://github.com/cengizhan01-tech/hermes-telefon-widgetleri
```
Obtainium yüklüyse bu bağlantıya telefonda dokunmak da yeter: [obtainium://add/https://github.com/cengizhan01-tech/hermes-telefon-widgetleri](obtainium://add/https://github.com/cengizhan01-tech/hermes-telefon-widgetleri)

Her yeni sürüm aynı anahtarla imzalandığı için Obtainium onu mevcut uygulamanın üstüne güncelleme olarak kurar; ayarlarınız silinmez. Obtainium kullanmak istemezseniz aşağıdaki elle kurulum da çalışır.

## Elle kurulum (APK)
1. [Sürümler](../../releases/latest) sayfasından `hermes-telefon-widgetleri-vX.Y.Z.apk` dosyasını telefona indirin. Sürüm notundaki SHA-256 ile karşılaştırabilirsiniz.
2. Android 7.0 veya üstü gerekir. Dosyayı açarken telefon, tarayıcı veya dosya yöneticisi için "bu kaynaktan uygulama yüklemeye izin ver" diye sorar. İzin verin. Play Protect "tanınmayan geliştirici" uyarısı gösterebilir; APK Play Store'dan gelmediği için bu normaldir.
3. **OR Bakiye** uygulamasını açın:
   - OpenRouter anahtarınızı yapıştırıp kaydedin (yalnız bu telefonda saklanır).
   - Diğer widget'lar için **Sunucu adresi**ni girin (örnek: `100.x.y.z` ya da `sunucum.ornek.ts.net`). Port yazmayın.
   - bulut-sunucu için Beszel girişini kaydedin. ana-sunucu ayrıntıları için de salt okunur Beszel hesabı kullanın.
4. Ana ekrana uzun basın → Widget'lar → **OR Bakiye / Ana Sunucu · ana-sunucu / Bulut Sunucu · bulut-sunucu / ChatGPT Kota / Claude Limiti / Durum Şeridi**.

Beszel'de iki sistemin makine adı (hostname) `ana-sunucu` ve `bulut-sunucu` olmalıdır; widget'lar sistemi önce makine adına, sonra kayıt adına göre bulur. Eşleşme yoksa Ana Sunucu widget'ı öbür sunucunun verisini göstermez.

Sunucu adresi girilmezse sunucu widget'ları "Sunucu adresi girilmemiş" yazar; OR Bakiye anahtarla çalışmaya devam eder.

### İsteğe bağlı: bilgisayardan tek komutla kurulum (Windows + adb)
Telefon USB ile bağlıyken, "USB hata ayıklama" açıkken, depo klasöründe:

```powershell
pwsh -File tools/telefona-kur.ps1
```
Betik en son sürümü GitHub'dan indirir, SHA-256 değerini sürüm notuyla karşılaştırır, kurar ve uygulamayı açar. Eski sürüm varsa üstüne güncellenir, ayarlarınız korunur. Yerel bir APK için `-Apk dosya.apk` verin.

## Veri nereden geliyor
Sunucu widget'ları, girdiğiniz adres üzerinde kendi hizmetlerinizden okur:

| Kaynak | Adres | Kullanan |
|---|---|---|
| Homepage kaynak API'si | `:3000/api/widgets/resources?type=cpu\|memory\|disk\|uptime\|cputemp` | Ana Sunucu |
| Hermes paneli | `:9119/api/status`, `:9119/api/model/info` | Ana Sunucu |
| Beszel (PocketBase) | `:8090/api/collections/...` (e-posta ve parola uygulamada girilir) | iki sunucu widget'ı, canlı ekran |
| Bakım JSON dosyaları | `:3000/images/ana-sunucu-bakim.json`, `:3000/images/bulut-sunucu-bakim.json` (apt, yedek, konteyner, Nextcloud; gizli bilgi YOK) | iki sunucu widget'ı, canlı ekran |
| Kota JSON dosyaları | `:3000/images/codex-kota.json`, `:3000/images/claude-limit.json` | ChatGPT Kota, Claude Limiti |
| OpenRouter | `https://openrouter.ai/api/v1/{key,credits,activity}` (anahtar uygulamada girilir) | OR Bakiye |

Bakım alanları, güvenli örnekler ve üretim adımları için [Bakım JSON rehberine](docs/BAKIM-JSON.md) bakın.

### Kota JSON biçimi (jeton YOK, yalnız yüzde ve zaman)
Sunucunuzda 5 dakikada bir çalışan bir betikle üretip Homepage'in `images/` klasörüne yazın:

```json
{"guncellendi": 1791017716,
 "kisa":  {"kullanilan": 0.0, "yenilenme": 1791035716},
 "uzun":  {"kullanilan": 2.0, "yenilenme": 1791580475},
 "hata": ""}
```
`claude-limit.json` ayrıca `plan` ve `ekstra: {acik, harcanan, limit, para}` alanlarını taşır. Değerler yüzde, zamanlar epoch saniyesidir.

## Gizlilik ve güvenlik
- Yerel ve hassas dosyalar için `.gitignore` kuralları vardır. Bu kurallar gizli bilgilerin yanlışlıkla yayımlanmasını tek başına önlemez. Anahtar, parola, jeton veya imza anahtarı (keystore) paylaşmayın. OpenRouter anahtarı, Beszel girişi ve sunucu adresi **uygulamanın içinde** girilir, yalnız uygulamanın özel alanında (SharedPreferences) saklanır.
- Uygulama sunucunuza düz `http` ile bağlanır; `https://` yazsanız da `http` kullanır (`res/xml/network_security_config.xml`: sunucu adresi kullanıcıya özel olduğu için düz http bütün adreslere serbesttir; OpenRouter bağlantısında https doğrulaması aynen sürer). Bu yüzden sunucunuzu **yalnız Tailscale gibi özel ve şifreli bir ağdan erişilebilir** tutun, internete açmayın.
- APK'yı yalnız bu deponun Sürümler sayfasından indirin ve SHA-256 değerini sürüm notuyla karşılaştırın. İsterseniz aşağıdaki gibi kendiniz derleyin.

## Derleme (kendiniz derlemek isterseniz)
Gerekenler: JDK 17, Android SDK (build-tools 34.0.0, platforms/android-34), Windows, Git Bash ve Python.
Bu araçları **özel karakter içermeyen** bir klasöre koyun (örnek: `C:\android-build`; içinde `jdk-17*/` ve `sdk/` olmalı).

```bash
KEYSTORE_PASS=<kendi-parolan> TOOLS=/c/android-build bash build-orbakiye.sh
```
Çıktı: `build/orbakiye.apk`. İlk çalıştırmada `$TOOLS/orbakiye.keystore` yoksa oluşturulur. **Keystore dosyasını ve parolasını paylaşmayın, depoya eklemeyin.** Kendi anahtarınızla imzalanan APK, Sürümler'deki APK'nın üzerine "güncelleme" olarak kurulmaz (imza farklı olur). Mevcut uygulamayı kaldırmak ayarlarınızı silebilir. Güncelleme için mevcut imza korunmalıdır.

Hedefli veri denetimleri ve cihaz kontrol listesi için [test rehberine](tests/README.md) bakın.

## Klasörler
- `src/net/hermes/orbakiye/`: Java kaynakları (`*Api`, `*Widget`, `Sunucu`, `App`, `Tema`, `Uyari`, `RefreshService`, `MainActivity` / `HermesActivity` / `CanliActivity`)
- `res/`: düzenler, temalar (aurora, cyber, ice, matrix, ocean, sunset), widget tanımları
- `tools/telefona-kur.ps1`: bilgisayardan tek komutla kurulum (adb)
- `tools/claude-limit-gonder.ps1`: eski yöntem; Claude limit JSON'unu adb ile telefona iter (artık sunucudan okunuyor, yedek olarak duruyor)
- `build-orbakiye.sh`: derleme betiği
- `dagitim/`: yayına hazır imzalı APK ve sürüm notu (etiket gönderilince Sürüm buradan otomatik oluşur)
- `.github/workflows/surum.yml`: etiket (`v*`) gönderilince APK'nın SHA-256'sını sürüm notuyla doğrulayıp Sürümü kendiliğinden oluşturan iş akışı

## Sürümler

En güncel APK ve değişiklikler için [son sürüm sayfasına](https://github.com/cengizhan01-tech/hermes-telefon-widgetleri/releases/latest) bakın. Önceki notlar [tüm sürümlerde](https://github.com/cengizhan01-tech/hermes-telefon-widgetleri/releases) bulunur.

## Geri bildirim

Hata bildirmek veya öneri paylaşmak için [Issue açın](https://github.com/cengizhan01-tech/hermes-telefon-widgetleri/issues/new/choose). Telefon modelini, Android sürümünü, ilgili widget'ı ve gördüğünüz sonucu yazın. Sunucu adresi, anahtar, parola veya kota JSON dosyası paylaşmayın.

## Lisans
MIT. Bağlayıcı metin `LICENSE` dosyasındadır (İngilizce). Bilgi amaçlı Türkçe özet için `LISANS.tr.md` dosyasına bakın.
