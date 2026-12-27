# Bakım JSON dosyaları

Widget, bu dosyaları yalnız okur. Bu rehber canlı sistemde değişiklik yapmaz.

## Adresler

- `ana-sunucu`: Homepage üzerindeki `/images/ana-sunucu-bakim.json`
- `bulut-sunucu`: Aynı Homepage üzerindeki `/images/bulut-sunucu-bakim.json`

Dosyaları Homepage'in sunulan `images` klasörüne yerleştir. Gerçek disk yolu kuruluma göre değişir.
Uygulamadan erişilen adres `http://<özel-adres>:3000/images/<dosya>` biçimindedir.
Bu adresleri genel internete açma.

## Örnek dosyalar

- [ana-sunucu örneği](examples/ana-sunucu-bakim.json)
- [bulut-sunucu örneği](examples/bulut-sunucu-bakim.json)

Örnekler yapay veri içerir. `ornek: true` ve sıfır zaman damgaları, gerçek sağlık verisi olarak kullanılmalarını önler.
`main` dalındaki güncellik düzeltmesi örnek veriyi ayrıca işaretler; v1.2.0 APK bu yeni denetimi içermez.
Örnekleri canlı dosyaların üzerine kopyalama. Gerçek üreticiyle ölçülmüş değerler yazılmalıdır.

## Ortak alanlar

| Alan | Tür | Anlam |
|---|---|---|
| `guncellendi` | sayı | Gerçek toplama zamanı; UTC epoch saniyesi |
| `ornek` | boolean | Üretimde `false`; örneklerde `true` |
| `hata` | metin | Toplama hatası; başarılı toplamada boş |
| `bakim.apt` | sayı veya null | Bekleyen paket sayısı; bilinmiyorsa null |
| `bakim.guvenlik` | sayı veya null | Güvenlik güncellemesi sayısı; bilinmiyorsa null |
| `bakim.yeniden_baslat` | boolean veya null | Yeniden başlatma gereksinimi |
| `bakim.basarisiz_birim` | dizi veya null | Başarısız systemd birimleri; doğrulanmış sağlıklı durumda `[]` |
| `yedek.ad` | metin | Kişisel yol içermeyen yedek adı |
| `yedek.son` | sayı | Son yedek işleminin gerçek zamanı |
| `yedek.sonuc` | metin | `basarili`, `hata` veya `yok` |
| `yedek.test_son`, `test_sonuc` | sayı, metin | Varsa son geri yükleme denemesi |
| `konteyner.beklenen`, `calisan` | sayı veya null | Beklenen ve çalışan konteyner sayısı |
| `konteyner.durmus` | dizi veya null | Çalışması beklenirken durmuş konteynerlerin güvenli adları |

Donanım bilgileri için `bakim.os`, `cekirdek` ve `docker` isteğe bağlıdır.
Yedek zamanı dört günden eskiyse uygulama uyarır. Bu eşik Salı/Cuma düzeninden gelir; farklı düzende uyarlama gerekir.

## bulut-sunucu için Nextcloud alanları

`nextcloud` nesnesi aşağıdaki alanları kullanır:

| Alanlar | Anlam |
|---|---|
| `surum`, `php`, `db` | Sürüm metinleri |
| `bakim_modu` | Bakım modu açık mı? |
| `guncelleme`, `uygulama_guncelleme` | Varsa yeni sürüm; uygulama güncelleme sayısı |
| `kullanilan`, `bos` | Depolama, bayt |
| `dosya`, `kullanici`, `aktif_5dk`, `aktif_1s`, `aktif_24s`, `paylasim` | Toplam sayılar; kişi veya dosya adları içermez |
| `cron_son` | Nextcloud'un gerçek son cron zamanı; JSON yazım zamanı değildir |
| `db_yedek_son`, `db_yedek_sonuc` | Gerçek veritabanı yedek zamanı ve sonucu |

Uygulama, Nextcloud cron için 20 dakika ve veritabanı yedeği için iki gün sınırı kullanır.

## Üretim sırası

1. `ana-sunucu` bakım üreticisi, yalnız `ana-sunucu` ölçümlerini toplasın.
2. `bulut-sunucu` bakım üreticisi, yalnız `bulut-sunucu` ölçümlerini toplasın.
3. Mevcut yedek işlerinin sonuç kayıtlarını kullan. Dosyanın varlığını yedek başarısı sayma.
4. Toplanamayan alanı `null` veya açık hata olarak bırak. Bilinmeyen değeri sıfır yapma.
5. Gerçek toplama zamanı ile `guncellendi` alanını yaz. Eski ölçümleri yalnız tarih değiştirerek yenileme.
6. JSON'u önce aynı klasörde geçici dosyaya yaz.
7. `python3 -m json.tool <geçici-dosya>` ile sözdizimini denetle.
8. Başarılı dosyayı aynı dosya sisteminde atomik yeniden adlandırmayla yayımla.
9. Mevcut görev yöneticisiyle beş dakikalık üretim düzeni kur. Yinelenen görev ekleme.
10. Yetkili özel ağ istemcisinden HTTP 200 yanıtını ve alanların gerçekliğini kontrol et.

Bu sıra bir veri sözleşmesidir. Dağıtıma özel apt, yedek ve Nextcloud toplama betikleri bu depoda yoktur.
Kurulumun mevcut kayıtlarını kullanan üreticiyi ayrıca hazırlamak gerekir.

Parola, API anahtarı, erişim jetonu, e-posta, özel ağ adresi veya kişisel dosya yolu JSON'a eklenmemelidir.
