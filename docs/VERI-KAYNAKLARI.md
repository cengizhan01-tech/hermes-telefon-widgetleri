# Veri kaynakları

[← README](../README.md)

Sunucu widget'ları, girdiğiniz adres üzerinde kendi hizmetlerinizden okur:

| Kaynak | Adres | Kullanan |
|---|---|---|
| Homepage kaynak API'si | `:3000/api/widgets/resources?type=cpu\|memory\|disk\|uptime\|cputemp` | Ana Sunucu |
| Hermes paneli | `:9119/api/status`, `:9119/api/model/info` | Ana Sunucu |
| Beszel (PocketBase) | `:8090/api/collections/...` (e-posta ve parola uygulamada girilir) | iki sunucu widget'ı, canlı ekran |
| Bakım JSON dosyaları | `:3000/images/ana-sunucu-bakim.json`, `:3000/images/bulut-sunucu-bakim.json` (apt, yedek, konteyner, Nextcloud; gizli bilgi YOK) | iki sunucu widget'ı, canlı ekran |
| Kota JSON dosyaları | `:3000/images/codex-kota.json`, `:3000/images/claude-limit.json` | ChatGPT Kota, Claude Limiti |
| OpenRouter | `https://openrouter.ai/api/v1/{key,credits,activity}` (anahtar uygulamada girilir) | OR Bakiye |

Bakım alanları, güvenli örnekler ve üretim adımları için [Bakım JSON rehberine](BAKIM-JSON.md) bakın.

## Kota JSON biçimi (jeton YOK, yalnız yüzde ve zaman)
Sunucunuzda 5 dakikada bir çalışan bir betikle üretip Homepage'in `images/` klasörüne yazın:

```json
{"guncellendi": 1791017716,
 "kisa":  {"kullanilan": 0.0, "yenilenme": 1791035716},
 "uzun":  {"kullanilan": 2.0, "yenilenme": 1791580475},
 "hata": ""}
```
`claude-limit.json` ayrıca `plan` ve `ekstra: {acik, harcanan, limit, para}` alanlarını taşır. Değerler yüzde, zamanlar epoch saniyesidir.
