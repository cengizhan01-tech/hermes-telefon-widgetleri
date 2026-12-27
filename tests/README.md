# Regresyon kontrolleri

`VeriDurumuTest.java`, uygulamanın gerçek `SunucuVeri` sınıfını kullanır. Android cihaz gerektirmeyen durum kurallarını denetler.
`UyariTest.java`, gerçek `Uyari` sınıfını sahte bir Context ile çalıştırır; kota, servis ve https kurallarını denetler.
Derlenmiş uygulama sınıfları, Android 34 `android.jar`, JDK 17 ve JVM için `org.json:json:20240303` gerekir.
JSON kitaplığı yalnız test içindir; APK'ya eklenmez. [Maven Central dosyası](https://repo.maven.apache.org/maven2/org/json/json/20240303/json-20240303.jar).

PowerShell; değişkenleri kendi yollarına ayarla:

```powershell
$cp = "$classes;$jsonJar;$androidJar"
New-Item -ItemType Directory -Path build/test -Force | Out-Null
javac -encoding UTF-8 -cp $cp -d build/test tests/VeriDurumuTest.java tests/UyariTest.java
if ($LASTEXITCODE -ne 0) { throw 'Test derlenemedi' }
java -Dfile.encoding=UTF-8 -cp "build/test;$cp" net.hermes.orbakiye.VeriDurumuTest
if ($LASTEXITCODE -ne 0) { throw 'Regresyon kontrolü başarısız' }
java -Dfile.encoding=UTF-8 -cp "build/test;$cp" net.hermes.orbakiye.UyariTest
if ($LASTEXITCODE -ne 0) { throw 'Uyarı kontrolü başarısız' }
```

`$classes`, kaynak derlemesinin sınıf klasörüdür; imzalama anahtarı gerekmez. Bu test APK kurmaz ve gerçek hesaplara bağlanmaz.

## Cihazda ayrıca kontrol et

1. ana-sunucu için sağlıklı, eksik bakım ve yedek hatası durumlarında başlığı kontrol et.
2. bulut-sunucu ajanı durunca canlı grafiğin eski veriyi ilerletmediğini kontrol et.
3. Yavaş bağlantıda canlı ekranı arka plana alıp geri aç. Eski sonuç yeni ekranı değiştirmemeli.
4. Ekranı döndürüp geri dön. Önceki Activity isteği zaman aşımına kadar sürebilir; yeni görünümü değiştirmemeli.
5. Yarım ve tam boy widget görünümünü ayrı kontrol et.
6. OpenRouter-only yolunu, sunucu adresi girmeden kontrol et.

JVM kontrolleri; Android yaşam döngüsü, gerçek ağ, pil kullanımı veya imza uyumluluğunu kanıtlamaz.
