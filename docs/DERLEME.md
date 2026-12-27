# Derleme ve klasör yapısı

[← README](../README.md)

## Derleme (kendiniz derlemek isterseniz)
Gerekenler: JDK 17, Android SDK (build-tools 34.0.0, platforms/android-34), Windows, Git Bash ve Python.
Bu araçları **özel karakter içermeyen** bir klasöre koyun (örnek: `C:\android-build`; içinde `jdk-17*/` ve `sdk/` olmalı).

```bash
KEYSTORE_PASS=<kendi-parolan> TOOLS=/c/android-build bash build-orbakiye.sh
```
Çıktı: `build/orbakiye.apk`. İlk çalıştırmada `$TOOLS/orbakiye.keystore` yoksa oluşturulur. **Keystore dosyasını ve parolasını paylaşmayın, depoya eklemeyin.** Kendi anahtarınızla imzalanan APK, Sürümler'deki APK'nın üzerine "güncelleme" olarak kurulmaz (imza farklı olur). Mevcut uygulamayı kaldırmak ayarlarınızı silebilir. Güncelleme için mevcut imza korunmalıdır.

Hedefli veri denetimleri ve cihaz kontrol listesi için [test rehberine](../tests/README.md) bakın.

## Klasörler
- `src/net/hermes/orbakiye/`: Java kaynakları (`*Api`, `*Widget`, `Sunucu`, `App`, `Tema`, `Uyari`, `RefreshService`, `MainActivity` / `HermesActivity` / `CanliActivity`)
- `res/`: düzenler, temalar (aurora, cyber, ice, matrix, ocean, sunset), widget tanımları
- `tools/telefona-kur.ps1`: bilgisayardan tek komutla kurulum (adb)
- `tools/claude-limit-gonder.ps1`: eski yöntem; Claude limit JSON'unu adb ile telefona iter (artık sunucudan okunuyor, yedek olarak duruyor)
- `build-orbakiye.sh`: derleme betiği
- `dagitim/`: yayına hazır imzalı APK ve sürüm notu (etiket gönderilince Sürüm buradan otomatik oluşur)
- `.github/workflows/surum.yml`: etiket (`v*`) gönderilince APK'nın SHA-256'sını sürüm notuyla doğrulayıp Sürümü kendiliğinden oluşturan iş akışı
