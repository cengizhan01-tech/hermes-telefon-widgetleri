package net.hermes.orbakiye;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;

/**
 * Bir sunucunun Beszel verisi + sunucudaki bakım JSON'u (:3000/images/<ad>-bakim.json) ve
 * bunlardan Türkçe metin üreten ortak yardımcılar. İki widget ve canlı ekran bunu kullanır.
 */
class SunucuVeri {
    static final String YENI = "hermesyeni";    // Hermes + tüm servisler
    static final String ESKI = "hermesserver";  // yalnız Nextcloud

    String ad;
    BeszelApi.Sonuc bes;
    JSONObject bakim;     // null = dosya yok / okunamadı
    long zaman;

    static SunucuVeri getir(Context c, String ad) {
        SunucuVeri v = new SunucuVeri();
        v.ad = ad;
        v.zaman = System.currentTimeMillis();
        BeszelApi.ayarla(c);
        v.bes = BeszelApi.getir(ad, YENI.equals(ad));
        v.bakim = bakim(ad);
        return v;
    }

    static JSONObject bakim(String ad) {
        try {
            String s = ClaudeApi.uzaktan(ad + "-bakim.json");
            return s == null ? null : new JSONObject(s);
        } catch (Exception e) {
            return null;
        }
    }

    /** Beszel'e ulaşıldı ve sistem çevrimiçi mi */
    boolean cevrimici() {
        return bes != null && bes.ok && "up".equalsIgnoreCase(bes.durum);
    }

    /** Bayat veri asla yeşil görünmesin: zaman damgası sınırdan eskiyse true. */
    static boolean eskiMi(long ms, long sinirMs) {
        long yas = System.currentTimeMillis() - ms;
        return ms <= 0 || yas < -60000L || yas > sinirMs;
    }

    /** Boş metin: ölçüm kullanılabilir; diğer sonuçlar grafiğe eklenmez. */
    static String canliDurumu(double[] a, long sinirMs) {
        if (a == null || a.length < 4) return "⚠ Veri alınamadı";
        if (a[3] != 1) return "⚠ ÇEVRİM DIŞI";
        if (eskiMi((long) a[2], sinirMs)) return "◌ ESKİ VERİ";
        if (Double.isNaN(a[0]) || Double.isNaN(a[1]) || a[0] < 0 || a[0] > 100 || a[1] < 0 || a[1] > 100)
            return "⚠ Geçersiz ölçüm";
        return "";
    }

    boolean bakimGecerli() {
        return bakim != null && bakimEski().length() == 0;
    }

    boolean bakimBiliniyor() {
        JSONObject k = bakim == null ? null : bakim.optJSONObject("bakim");
        return k != null && k.optInt("apt", -1) >= 0 && k.optInt("guvenlik", -1) >= 0
            && k.opt("yeniden_baslat") instanceof Boolean && k.optJSONArray("basarisiz_birim") != null;
    }

    boolean yedekBiliniyor() {
        JSONObject y = bakim == null ? null : bakim.optJSONObject("yedek");
        return y != null && y.optLong("son", 0) > 0
            && ("basarili".equals(y.optString("sonuc")) || "hata".equals(y.optString("sonuc")));
    }

    boolean konteynerBiliniyor() {
        JSONObject k = bakim == null ? null : bakim.optJSONObject("konteyner");
        return k != null && k.optInt("beklenen", -1) >= 0 && k.optInt("calisan", -1) >= 0
            && k.optJSONArray("durmus") != null;
    }

    /** Bilinmeyen bakım durumu, önceki alarmı yanlışlıkla 'düzeldi' yapmasın. */
    Boolean konteynerAlarmi() {
        if (bes != null && bes.konteynerSorun > 0) return Boolean.TRUE;
        if (bakimGecerli() && konteynerSorunlu()) return Boolean.TRUE;
        if (!bakimGecerli() || !konteynerBiliniyor() || bes == null || !bes.konteynerOk) return null;
        return Boolean.FALSE;
    }

    String genelBaslik(String genel, long cekim) {
        if (eskiMi(cekim, 60000L)) return "◌ ESKİ VERİ · " + once(cekim);
        if (!"ok".equals(genel)) return "⚠ DİKKAT: " + genel.toUpperCase(new Locale("tr"));
        if ((bes != null && bes.ok && !cevrimici()) || bakimSorunlu() || yedekSorunlu() || konteynerSorunlu())
            return "⚠ DİKKAT GEREKİYOR";
        if (bes == null || !bes.ok || eskiMi(bes.guncelMs, 180000L) || !bakimGecerli()
                || !bes.konteynerOk || !bakimBiliniyor() || !yedekBiliniyor()
                || !konteynerBiliniyor()) return "◐ EKSİK VEYA ESKİ VERİ";
        return "● HER ŞEY YOLUNDA";
    }

    // ---------- metin yardımcıları ----------

    static String once(long epochMs) {
        if (epochMs <= 0) return "—";
        long sn = Math.max(0, (System.currentTimeMillis() - epochMs) / 1000);
        if (sn < 90) return sn + " sn önce";
        if (sn < 5400) return (sn / 60) + " dk önce";
        if (sn < 172800) return (sn / 3600) + " sa önce";
        return (sn / 86400) + " gün önce";
    }

    static String tarih(long epochSn) {
        if (epochSn <= 0) return "—";
        return new java.text.SimpleDateFormat("dd.MM HH:mm", new Locale("tr")).format(new java.util.Date(epochSn * 1000));
    }

    static String gb(double g) {
        return String.format(Locale.US, "%.1f GB", g);
    }

    static String sayi(JSONObject o, String k) {
        return o == null || o.isNull(k) || !o.has(k) ? "—" : o.optString(k);
    }

    static String sonucYaz(String s) {
        if ("basarili".equals(s)) return "başarılı";
        if ("hata".equals(s)) return "⚠ HATA";
        if ("yok".equals(s)) return "kayıt yok";
        return s == null || s.length() == 0 ? "—" : s;
    }

    static String liste(JSONArray a) {
        if (a == null || a.length() == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < a.length(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(a.optString(i));
        }
        return sb.toString();
    }

    /** Donanım ve yazılım (Beszel + bakım JSON) */
    String donanim() {
        StringBuilder sb = new StringBuilder();
        BeszelApi.Sonuc b = bes;
        if (b != null && b.ok) {
            if (b.cpuModel.length() > 0) sb.append(b.cpuModel);
            if (b.cekirdekSayi > 0) sb.append(sb.length() > 0 ? "  ·  " : "").append(b.cekirdekSayi).append(" çekirdek")
                .append(b.isParcacik > 0 ? " / " + b.isParcacik + " iş parçacığı" : "");
            double ram = b.bellekBayt > 0 ? b.bellekBayt / 1073741824.0 : b.ramTopGb;
            if (ram > 0) sb.append("\nRAM ").append(gb(ram)).append(b.diskTopGb > 0 ? "  ·  disk " + gb(b.diskTopGb) : "");
        }
        JSONObject k = bakim == null ? null : bakim.optJSONObject("bakim");
        String os = b != null && b.isletim.length() > 0 ? b.isletim : (k == null ? "" : k.optString("os", ""));
        String ker = b != null && b.cekirdek.length() > 0 ? b.cekirdek : (k == null ? "" : k.optString("cekirdek", ""));
        StringBuilder y = new StringBuilder();
        if (os.length() > 0) y.append(os);
        if (b != null && b.mimari.length() > 0) y.append(" (").append(b.mimari).append(")");
        if (ker.length() > 0) y.append(y.length() > 0 ? "  ·  " : "").append("çekirdek ").append(ker);
        if (k != null && k.optString("docker", "").length() > 0) y.append("  ·  Docker ").append(k.optString("docker"));
        if (b != null && b.ajanSurum.length() > 0) y.append("  ·  Beszel ajanı ").append(b.ajanSurum);
        if (y.length() > 0) sb.append(sb.length() > 0 ? "\n" : "").append(y);
        if (b != null && b.hostname.length() > 0) sb.append("\nMakine adı ").append(b.hostname)
            .append(b.acikSn > 0 ? "  ·  " + HermesApi.sure(b.acikSn) + " açık" : "");
        return sb.toString();
    }

    /** Kaynak özeti (Beszel) */
    String kaynak() {
        BeszelApi.Sonuc b = bes;
        if (b == null || !b.ok) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("RAM ").append(gb(b.ramKulGb)).append(" / ").append(gb(b.ramTopGb))
          .append("  ·  swap ").append(gb(b.swapKulGb)).append(" / ").append(gb(b.swapTopGb));
        sb.append("\nDisk ").append(gb(b.diskKulGb)).append(" dolu  ·  ").append(gb(Math.max(0, b.diskTopGb - b.diskKulGb))).append(" boş");
        if (b.yuk.length() > 0) sb.append("\nYük ").append(b.yuk);
        if (b.ag.length() > 0) sb.append("\nAğ ").append(b.ag);
        if (b.diskIo.length() > 0) sb.append("  ·  disk ").append(b.diskIo);
        return sb.toString();
    }

    /** Bakım: apt, yeniden başlatma, başarısız birim */
    String bakimMetni() {
        JSONObject k = bakim == null ? null : bakim.optJSONObject("bakim");
        if (k == null) return "Bakım verisi yok (sunucuda " + ad + "-bakim.json üretilmiyor)";
        StringBuilder sb = new StringBuilder();
        sb.append("Güncelleme ").append(sayi(k, "apt")).append(" paket");
        if (k.optInt("guvenlik", 0) > 0) sb.append(" (").append(k.optInt("guvenlik")).append(" güvenlik)");
        sb.append(k.optBoolean("yeniden_baslat", false) ? "  ·  ⚠ yeniden başlatma bekliyor" : "  ·  yeniden başlatma gerekmiyor");
        String bas = liste(k.optJSONArray("basarisiz_birim"));
        sb.append(bas.length() > 0 ? "\n⚠ Başarısız birim: " + bas : "\nBaşarısız birim yok");
        String eski = bakimEski();
        if (eski.length() > 0) sb.append("\n").append(eski);
        return sb.toString();
    }

    /** Bakım dosyası 15 dk'dan eskiyse uyarı metni */
    String bakimEski() {
        if (bakim == null) return "";
        long g = bakim.optLong("guncellendi", 0) * 1000;
        if (bakim.optBoolean("ornek", false)) return "⚠ Örnek veri; gerçek durum değil";
        if (g <= 0 || g - System.currentTimeMillis() > 60000L) return "⚠ Bakım zamanı eksik veya geçersiz";
        if (eskiMi(g, 900000L)) return "⚠ Bakım verisi eski (" + once(g) + ")";
        String h = bakim.optString("hata", "");
        return h.length() > 0 ? "⚠ " + h : "";
    }

    boolean bakimSorunlu() {
        if (bakim != null && bakimEski().length() > 0) return true;
        JSONObject k = bakim == null ? null : bakim.optJSONObject("bakim");
        if (k == null) return false;
        JSONArray bas = k.optJSONArray("basarisiz_birim");
        return k.optInt("guvenlik", 0) > 0 || k.optBoolean("yeniden_baslat", false) || (bas != null && bas.length() > 0) || bakimEski().length() > 0;
    }

    /** Yedek: ad, son yedek, sonuç, geri yükleme testi */
    String yedekMetni() {
        JSONObject y = bakim == null ? null : bakim.optJSONObject("yedek");
        if (y == null) return "Yedek verisi yok";
        StringBuilder sb = new StringBuilder();
        sb.append(y.optString("ad", "Yedek")).append(": ").append(tarih(y.optLong("son", 0))).append(" ")
          .append(sonucYaz(y.optString("sonuc", ""))).append(y.has("boyut_gb") && !y.isNull("boyut_gb") ? " (" + y.optString("boyut_gb") + " GB)" : "");
        if (y.optLong("test_son", 0) > 0) sb.append("\nGeri yükleme testi ").append(tarih(y.optLong("test_son"))).append(" ").append(sonucYaz(y.optString("test_sonuc", "")));
        return sb.toString();
    }

    boolean yedekSorunlu() {
        JSONObject y = bakim == null ? null : bakim.optJSONObject("yedek");
        if (y == null) return false;
        long son = y.optLong("son", 0) * 1000;
        // yedek 4 günden eskiyse (Salı+Cuma düzeninde en uzun ara 4 gün) ya da hata ise sorun
        return "hata".equals(y.optString("sonuc")) || "hata".equals(y.optString("test_sonuc"))
            || (son > 0 && System.currentTimeMillis() - son > 4L * 86400000L);
    }

    /** Konteynerler: Beszel listesi + bakım JSON'daki durmuş konteynerler */
    String konteynerMetni() {
        StringBuilder sb = new StringBuilder();
        JSONObject k = bakim == null ? null : bakim.optJSONObject("konteyner");
        int n = bes == null ? 0 : bes.konteynerler.size();
        if (k != null && k.has("beklenen")) sb.append(k.optInt("calisan", n)).append(" / ").append(k.optInt("beklenen")).append(" çalışıyor");
        else if (n > 0) sb.append(n).append(" konteyner çalışıyor");
        String dur = k == null ? "" : liste(k.optJSONArray("durmus"));
        if (dur.length() > 0) sb.append("  ·  ⚠ DURMUŞ: ").append(dur);
        if (bes != null) for (String[] x : bes.konteynerler) {
            sb.append(sb.length() > 0 ? "\n" : "").append("1".equals(x[5]) ? "⚠ " : "● ").append(x[0])
              .append(x[2].length() > 0 ? " (" + x[2] + ")" : "").append("  ").append(x[3]).append("% · ").append(x[4]).append(" MB");
        }
        return sb.length() == 0 ? "Konteyner verisi yok" : sb.toString();
    }

    /** Widget için tek satırlık konteyner özeti */
    String konteynerKisa() {
        if (bes == null) return "";
        StringBuilder sb = new StringBuilder();
        for (String[] x : bes.konteynerler) sb.append(sb.length() > 0 ? " · " : "").append("1".equals(x[5]) ? "⚠" : "✓").append(x[0]);
        JSONObject k = !bakimGecerli() ? null : bakim.optJSONObject("konteyner");
        String dur = k == null ? "" : liste(k.optJSONArray("durmus"));
        if (dur.length() > 0) sb.append(sb.length() > 0 ? " · " : "").append("⚠ durmuş: ").append(dur);
        return sb.toString();
    }

    boolean konteynerSorunlu() {
        JSONObject k = !bakimGecerli() ? null : bakim.optJSONObject("konteyner");
        JSONArray d = k == null ? null : k.optJSONArray("durmus");
        return (bes != null && bes.konteynerSorun > 0) || (d != null && d.length() > 0)
            || (k != null && k.optInt("beklenen", -1) > k.optInt("calisan", -1) && k.optInt("calisan", -1) >= 0);
    }

    /** Nextcloud: sürüm, depolama, kullanıcı/etkinlik, cron ve veritabanı yedeği */
    String nextcloudMetni() {
        JSONObject n = bakim == null ? null : bakim.optJSONObject("nextcloud");
        if (n == null) return "Nextcloud verisi yok (sunucuda " + ad + "-bakim.json üretilmiyor)";
        StringBuilder sb = new StringBuilder();
        sb.append("Nextcloud ").append(sayi(n, "surum")).append("  ·  PHP ").append(sayi(n, "php")).append("  ·  ").append(sayi(n, "db"));
        if (n.optBoolean("bakim_modu", false)) sb.append("  ·  ⚠ BAKIM MODU AÇIK");
        String g = n.optString("guncelleme", "");
        int ug = n.optInt("uygulama_guncelleme", 0);
        sb.append("\n").append(g.length() > 0 ? "⬆ Yeni sürüm: " + g : "Sürüm güncel")
          .append(ug > 0 ? "  ·  " + ug + " uygulama güncellemesi" : "  ·  uygulamalar güncel");
        double kul = n.optDouble("kullanilan", -1), bos = n.optDouble("bos", -1);
        sb.append("\nDepolama ").append(kul >= 0 ? BeszelApi.boyut(kul) + " kullanılıyor" : "—")
          .append(bos >= 0 ? "  ·  " + BeszelApi.boyut(bos) + " boş" : "").append("  ·  ").append(sayi(n, "dosya")).append(" dosya");
        sb.append("\nKullanıcı ").append(sayi(n, "kullanici")).append("  ·  etkin 5 dk ").append(sayi(n, "aktif_5dk"))
          .append(" · 1 sa ").append(sayi(n, "aktif_1s")).append(" · 24 sa ").append(sayi(n, "aktif_24s"))
          .append("  ·  paylaşım ").append(sayi(n, "paylasim"));
        sb.append("\nCron ").append(once(n.optLong("cron_son", 0) * 1000))
          .append("  ·  veritabanı yedeği ").append(tarih(n.optLong("db_yedek_son", 0))).append(" ").append(sonucYaz(n.optString("db_yedek_sonuc", "")));
        return sb.toString();
    }

    boolean nextcloudSorunlu() {
        JSONObject n = bakim == null ? null : bakim.optJSONObject("nextcloud");
        if (n == null) return false;
        long cron = n.optLong("cron_son", 0) * 1000, db = n.optLong("db_yedek_son", 0) * 1000;
        // cron 5 dk'da bir çalışır: 20 dk sessizlik sorun. Veritabanı yedeği her gece: 2 gün sessizlik sorun.
        return n.optBoolean("bakim_modu", false) || "hata".equals(n.optString("db_yedek_sonuc"))
            || (cron > 0 && System.currentTimeMillis() - cron > 1200000L)
            || (db > 0 && System.currentTimeMillis() - db > 2L * 86400000L);
    }
}
