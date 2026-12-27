## OR Bakiye: Hermes telefon widget'ları v1.2.1

**İndir:** aşağıdaki `hermes-telefon-widgetleri-v1.2.1.apk` dosyasını telefona indirin (Android 7.0 ve üzeri).

**SHA-256:** `d72210d7d98423c8da7f956f5769f0a57544ba95f707fcdd62b360abb884f7a0`

### Bu sürümde değişen
- **Eski ChatGPT/Codex kotası uyarı üretmez.** Veri 30 dakikadan eskiyse, zaman damgası yoksa veya pencerenin yenilenme anı geçtiyse bildirim gelmez.
- **Kurulu olmayan servis "kapandı" uyarısı üretmez.** Uygulama bir servisi, girdiğiniz adreste en az bir kez çalışırken gördükten sonra izler.
- **https açıkça bildirilir.** Uygulama sunucunuza her zaman `http` ile bağlanır. Ayar ekranı bunu yazar; `https://` girerseniz kayıttan sonra uyarır.
- **Bakım ve canlı ekran düzeltmeleri:** eski veya eksik bakım verisi sağlıklı sayılmaz ve yanlış alarm üretmez. Canlı ekran eski ölçümleri grafiğe eklemez.
- **Yeni sunucu adları:** widget'ların adı "Ana Sunucu · ana-sunucu" ve "Bulut Sunucu · bulut-sunucu" oldu.

### Güncellemeden önce
Sunucu widget'larını kullanıyorsanız kendi kurulumunuzdaki adları değiştirin:
1. Beszel'de sistemlerin makine veya kayıt adını `ana-sunucu` ve `bulut-sunucu` yapın.
2. Bakım dosyalarını `ana-sunucu-bakim.json` ve `bulut-sunucu-bakim.json` adıyla yayımlayın.

Yalnız OpenRouter bakiyesini kullanıyorsanız bu adımlar gerekmez. Önceki sürümün üzerine kurun; ayarlarınız silinmez.

### Güvenlik
APK'da anahtar, parola veya kişisel adres yoktur. Sunucunuzu yalnız Tailscale gibi özel ve şifreli bir ağdan erişilebilir tutun. Beszel için salt okuma kullanıcısı kullanın. SHA-256 değerini yukarıdakiyle karşılaştırın.
