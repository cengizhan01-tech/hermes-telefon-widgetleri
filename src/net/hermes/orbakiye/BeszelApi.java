package net.hermes.orbakiye;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Iterator;
import java.util.Locale;

/**
 * Beszel (PocketBase) salt okunur kullanici ile giris yapip sistem istatistiklerini okur ve
 * anlasilir Turkce metne cevirir. E-posta/parola yalniz uygulamanin ozel alaninda tutulur.
 */
public class BeszelApi {
    static final String PREFS = "or";
    static Context ctx;
    static String jeton = null;
    static long jetonZaman = 0;

    static class Sonuc {
        boolean girisYok, ok;
        String hata;
        String ag = "";            // "↑ 22 KB/s   ↓ 15 KB/s"
        String agArayuzler = "";   // arayuz basina satirlar
        String diskIo = "";        // "okuma 0 KB/s   yazma 129 KB/s"
        String yuk = "";           // yuk ortalamasi
        String pil = "";           // sunucu dizustu pili
        boolean pilDikkat;         // pille calisiyorsa true
        String fan = "";
        String sicakliklar = "";   // Turkce adlarla
        String smart = "";         // tek satir ozet
        String smartAyrinti = "";  // cok satirli ayrinti
        String ssdNot = "";        // "Cok saglikli" gibi yorum
        boolean ssdIyi;
        double ssdSicak = -1, ssdAsinma = -1;  // uyari motoru icin sayisal degerler
        boolean ssdGecti = true;
        String ssd1 = "", ssd2 = "", ssd3 = "";   // widget için kısa SSD satırları
        // sistem (Beszel'deki tek bir sunucu)
        String sistemId = "", sistemAd = "", durum = "", ajanSurum = "";
        long guncelMs;                       // Beszel kaydının son güncellenme anı
        double cpuY = -1, ramY = -1, diskY = -1, acikSn;
        double ramKulGb, ramTopGb, swapKulGb, swapTopGb, diskKulGb, diskTopGb;
        String hostname = "", cekirdek = "", cpuModel = "", isletim = "", mimari = "";
        int cekirdekSayi, isParcacik;
        long bellekBayt;
        // konteynerler: her satir {ad, durum, saglik, cpu%, bellek MB}
        java.util.List<String[]> konteynerler = new java.util.ArrayList<String[]>();
        int konteynerSorun;
        boolean konteynerOk; // Başarısız sorgu, sağlıklı boş liste sayılmaz.
    }

    static void ayarla(Context c) {
        if (c != null) ctx = c.getApplicationContext();
    }

    static String mail() {
        return ctx == null ? "" : ctx.getSharedPreferences(PREFS, 0).getString("bes_mail", "");
    }

    static String parola() {
        return ctx == null ? "" : ctx.getSharedPreferences(PREFS, 0).getString("bes_pass", "");
    }

    static void kaydet(Context c, String m, String p) {
        c.getSharedPreferences(PREFS, 0).edit().putString("bes_mail", m.trim()).putString("bes_pass", p).apply();
        jeton = null;
    }

    static void sil(Context c) {
        c.getSharedPreferences(PREFS, 0).edit().remove("bes_mail").remove("bes_pass").apply();
        jeton = null;
    }

    static String istek(String yol, String govde, String yetki) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(Sunucu.ip() + ":8090" + yol).openConnection();
        h.setConnectTimeout(4000);
        h.setReadTimeout(6000);
        h.setRequestProperty("Accept", "application/json");
        if (yetki != null) h.setRequestProperty("Authorization", yetki);
        if (govde != null) {
            h.setRequestMethod("POST");
            h.setDoOutput(true);
            h.setRequestProperty("Content-Type", "application/json");
            OutputStream o = h.getOutputStream();
            o.write(govde.getBytes("UTF-8"));
            o.close();
        }
        int kod = h.getResponseCode();
        if (kod >= 400) throw new Exception("HTTP " + kod);
        BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String s;
        while ((s = r.readLine()) != null) sb.append(s);
        r.close();
        return sb.toString();
    }

    static synchronized String giris() throws Exception {
        long simdi = System.currentTimeMillis();
        if (jeton != null && simdi - jetonZaman < 600000L) return jeton;
        JSONObject b = new JSONObject();
        b.put("identity", mail());
        b.put("password", parola());
        String cevap = istek("/api/collections/users/auth-with-password", b.toString(), null);
        jeton = new JSONObject(cevap).getString("token");
        jetonZaman = simdi;
        return jeton;
    }

    /** bayt/sn -> okunur hiz */
    static String hizB(double bayt) {
        if (bayt < 1024) return String.format(Locale.US, "%.0f B/s", bayt);
        if (bayt < 1048576) return String.format(Locale.US, "%.0f KB/s", bayt / 1024);
        return String.format(Locale.US, "%.1f MB/s", bayt / 1048576);
    }

    /** bayt -> okunur boyut */
    static String boyut(double bayt) {
        if (bayt < 1048576) return String.format(Locale.US, "%.0f KB", bayt / 1024);
        if (bayt < 1073741824.0) return String.format(Locale.US, "%.0f MB", bayt / 1048576);
        if (bayt < 1099511627776.0) return String.format(Locale.US, "%.1f GB", bayt / 1073741824.0);
        return String.format(Locale.US, "%.1f TB", bayt / 1099511627776.0);
    }

    static String kisalt(String s, int n) {
        return s.length() > n ? s.substring(0, n) + "…" : s;
    }

    /** Sensor adlarini anlasilir Turkceye cevirir */
    static String sensorAdi(String ad) {
        if (ad.startsWith("coretemp_core_")) return "CPU çekirdek " + ad.substring("coretemp_core_".length());
        if (ad.startsWith("coretemp_package")) return "CPU genel";
        if (ad.startsWith("nvme")) return "SSD";
        if (ad.startsWith("acpitz")) return "anakart";
        if (ad.startsWith("pch")) return "yonga seti";
        if (ad.startsWith("k10temp")) return "CPU";          // AMD Ryzen (ana-sunucu)
        if (ad.startsWith("spd5118")) return "RAM";          // DDR5 bellek modülü sensörü
        if (ad.startsWith("amdgpu")) return "GPU";
        return ad;
    }

    static String arayuzAdi(String ad) {
        if (ad.startsWith("wl")) return "Wi-Fi (" + ad + ")";
        if (ad.startsWith("tailscale")) return "Tailscale";
        if (ad.startsWith("docker") || ad.startsWith("br-") || ad.startsWith("veth")) return "Docker (" + kisalt(ad, 8) + ")";
        if (ad.startsWith("en") || ad.startsWith("eth")) return "Kablolu (" + ad + ")";
        if (ad.equals("lo")) return "yerel";
        return ad;
    }

    static double rv(JSONArray attr, String ad) {
        if (attr == null) return -1;
        for (int i = 0; i < attr.length(); i++) {
            JSONObject a = attr.optJSONObject(i);
            if (a != null && ad.equals(a.optString("n"))) return a.optDouble("rv", -1);
        }
        return -1;
    }

    /** PocketBase süzgeci; id yalnız harf/rakam olabilir (süzgece dışarıdan metin sızmasın). */
    static String suz(String id, String ek) throws Exception {
        if (!id.matches("[A-Za-z0-9]{1,40}")) throw new Exception("geçersiz sistem kimliği");
        return java.net.URLEncoder.encode("(system='" + id + "'" + (ek == null ? "" : " && " + ek) + ")", "UTF-8");
    }

    static volatile java.util.Map<String, String> makineler = new java.util.HashMap<String, String>();
    static volatile long makineZaman;

    /** Sistem kimliği → ajanın bildirdiği makine adı (system_details.hostname). 10 dk önbellek; eski Beszel'de boş kalır. */
    static java.util.Map<String, String> makineler(String t) {
        if (System.currentTimeMillis() - makineZaman < 600000L) return makineler;
        java.util.Map<String, String> m = new java.util.HashMap<String, String>();
        try {
            JSONArray d = new JSONObject(istek("/api/collections/system_details/records?perPage=50", null, t)).optJSONArray("items");
            if (d != null) for (int i = 0; i < d.length(); i++) {
                JSONObject x = d.optJSONObject(i);
                if (x != null) m.put(x.optString("system"), x.optString("hostname", ""));
            }
        } catch (Exception e) { }
        makineler = m;
        makineZaman = System.currentTimeMillis();
        return m;
    }

    /** Kaydın makine adı; yalnız bilinen iki sunucudan biriyse güvenilir (Docker ajanı konteyner kimliği bildirebilir), değilse "". */
    static String makine(JSONObject o, java.util.Map<String, String> mak) {
        String h = mak.get(o.optString("id"));
        if (h == null || h.length() == 0) {
            JSONObject inf = o.optJSONObject("info");
            h = inf == null ? "" : inf.optString("h", "");
        }
        return h.equalsIgnoreCase(SunucuVeri.YENI) || h.equalsIgnoreCase(SunucuVeri.ESKI) ? h : "";
    }

    /** tur 0: makine adı eşit; 1: makine adı bilinmiyor ve kayıt adı eşit; 2: makine adı bilinmiyor ve kayıt adında geçiyor */
    static boolean uyar(JSONObject o, String ad, java.util.Map<String, String> mak, int tur) {
        String h = makine(o, mak);
        String n = o.optString("name", "");
        if (tur == 0) return h.equalsIgnoreCase(ad);
        if (h.length() > 0) return false;   // makine adı biliniyorsa kayıt adı yanıltamaz (taşınan hub'da eski ad kalabilir)
        if (tur == 1) return n.equalsIgnoreCase(ad);
        return n.toLowerCase(Locale.US).contains(ad.toLowerCase(Locale.US));
    }

    /**
     * Sunucuya ait Beszel kaydı. Önce ajanın bildirdiği makine adı, sonra kayıt adı.
     * ilkiniAl: eşleşme yoksa öbür sunucuya AİT OLMAYAN ilk kayıt (tek sunuculu kurulumlar için).
     */
    static JSONObject sistemBul(JSONArray it, String ad, boolean ilkiniAl, java.util.Map<String, String> mak) {
        for (int tur = 0; tur < 3; tur++) {
            for (int i = 0; i < it.length(); i++) {
                JSONObject o = it.optJSONObject(i);
                if (o != null && uyar(o, ad, mak, tur)) return o;
            }
        }
        if (!ilkiniAl) return null;
        String diger = SunucuVeri.YENI.equalsIgnoreCase(ad) ? SunucuVeri.ESKI : SunucuVeri.YENI;
        for (int i = 0; i < it.length(); i++) {
            JSONObject o = it.optJSONObject(i);
            if (o != null && !uyar(o, diger, mak, 0) && !uyar(o, diger, mak, 1) && !uyar(o, diger, mak, 2)) return o;
        }
        return null;
    }

    static long pbZaman(String s) {
        try {
            java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            return f.parse(s.replace('T', ' ').substring(0, 19)).getTime();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Son n dakikalık istatistik (eskiden yeniye), grafik için. Hata olursa boş dizi. */
    static JSONArray gecmis(String id, int n) {
        JSONArray sonuc = new JSONArray();
        try {
            String t = giris();
            JSONArray it = new JSONObject(istek("/api/collections/system_stats/records?perPage=" + n + "&sort=-created&filter="
                + suz(id, "type='1m'"), null, t)).optJSONArray("items");
            if (it != null) for (int i = it.length() - 1; i >= 0; i--) {
                JSONObject x = it.optJSONObject(i).optJSONObject("stats");
                if (x != null) sonuc.put(x);
            }
        } catch (Exception e) { }
        return sonuc;
    }

    /** Canlı ekran için tek sorgu: {cpu %, ram %, kayıt zamanı ms} ya da null. */
    static double[] anlik(String ad) {
        try {
            String t = giris();
            JSONArray it = new JSONObject(istek("/api/collections/systems/records?perPage=20", null, t)).optJSONArray("items");
            JSONObject o = it == null ? null : sistemBul(it, ad, SunucuVeri.YENI.equals(ad), makineler(t));
            JSONObject inf = o == null ? null : o.optJSONObject("info");
            if (inf == null) return null;
            return new double[] { inf.optDouble("cpu", -1), inf.optDouble("mp", -1), pbZaman(o.optString("updated")),
                "up".equalsIgnoreCase(o.optString("status")) ? 1 : 0 };
        } catch (Exception e) {
            return null;
        }
    }

    /** Hermes Sunucu widget'ı: ana-sunucu; bu adla sistem yoksa ilk sistem (tek sunuculu kurulumlar için). */
    static Sonuc getir() {
        return getir(SunucuVeri.YENI, true);
    }

    static Sonuc getir(String sistemAdi, boolean ilkiniAl) {
        Sonuc s = new Sonuc();
        if (ctx == null || mail().length() < 3 || parola().length() < 3) {
            s.girisYok = true;
            return s;
        }
        if (!Sunucu.var()) {
            s.hata = "Sunucu adresi girilmemiş (uygulamayı aç)";
            return s;
        }
        String t;
        try {
            t = giris();
        } catch (Exception e) {
            s.hata = "Beszel girişi başarısız (" + e.getMessage() + "). E-posta/parolayı kontrol et.";
            jeton = null;
            return s;
        }
        try {
            JSONObject sis = new JSONObject(istek("/api/collections/systems/records?perPage=20", null, t));
            JSONArray it = sis.optJSONArray("items");
            if (it == null || it.length() == 0) {
                s.hata = "Bu kullanıcıya sistem atanmamış (PocketBase: systems → users alanı)";
                return s;
            }
            java.util.Map<String, String> mak = makineler(t);
            JSONObject o = sistemBul(it, sistemAdi, ilkiniAl, mak);
            if (o == null) {
                StringBuilder gor = new StringBuilder();
                for (int i = 0; i < it.length(); i++) {
                    JSONObject x = it.optJSONObject(i);
                    if (x == null) continue;
                    String h = mak.get(x.optString("id"));
                    gor.append(gor.length() > 0 ? ", " : "").append("'").append(x.optString("name")).append("'")
                       .append(h != null && h.length() > 0 ? " (makine " + h + ")" : "");
                }
                s.hata = "'" + sistemAdi + "' sistemi bu Beszel kullanıcısına atanmamış. Görünen: " + gor;
                return s;
            }
            s.sistemId = o.optString("id");
            s.sistemAd = o.optString("name");
            s.durum = o.optString("status");
            s.guncelMs = pbZaman(o.optString("updated"));
            JSONObject inf = o.optJSONObject("info");
            if (inf != null) {
                s.cpuY = inf.optDouble("cpu", -1);
                s.ramY = inf.optDouble("mp", -1);
                s.diskY = inf.optDouble("dp", -1);
                s.acikSn = inf.optDouble("u", 0);
                s.ajanSurum = inf.optString("v", "");
                s.hostname = inf.optString("h", "");
                s.cekirdek = inf.optString("k", "");
                s.cpuModel = inf.optString("m", "");
                s.cekirdekSayi = inf.optInt("c", 0);
                s.isParcacik = inf.optInt("t", 0);
            }
            s.ok = true;
        } catch (Exception e) {
            s.hata = "Beszel sistem sorgusu: " + e.getMessage();
            return s;
        }
        try {
            // Beszel 0.12+ donanım/yazılım ayrıntısı; eski sürümde koleksiyon yoksa sessiz geçer
            JSONArray it = new JSONObject(istek("/api/collections/system_details/records?perPage=1&filter=" + suz(s.sistemId, null), null, t)).optJSONArray("items");
            if (it != null && it.length() > 0) {
                JSONObject d = it.getJSONObject(0);
                if (d.optString("hostname").length() > 0) s.hostname = d.optString("hostname");
                if (d.optString("kernel").length() > 0) s.cekirdek = d.optString("kernel");
                if (d.optString("cpu").length() > 0) s.cpuModel = d.optString("cpu");
                if (d.optInt("cores") > 0) s.cekirdekSayi = d.optInt("cores");
                if (d.optInt("threads") > 0) s.isParcacik = d.optInt("threads");
                s.isletim = d.optString("os_name", "");
                s.mimari = d.optString("arch", "");
                s.bellekBayt = d.optLong("memory", 0);
            }
        } catch (Exception e) { }
        try {
            JSONArray it = new JSONObject(istek("/api/collections/containers/records?perPage=50&sort=name&filter=" + suz(s.sistemId, null), null, t)).optJSONArray("items");
            if (it != null) for (int i = 0; i < it.length(); i++) {
                JSONObject k = it.getJSONObject(i);
                String durum = k.optString("status", "");
                Object hs = k.opt("health");
                // shortcut: Beszel sağlık kodu 0 yok, 1 başlıyor, 2 sağlıklı, 3 sağlıksız varsayıldı; metin gelirse aynen alınır
                String saglik = hs instanceof Number ? new String[] { "", "başlıyor", "sağlıklı", "SAĞLIKSIZ" }[Math.max(0, Math.min(3, ((Number) hs).intValue()))]
                    : (hs == null ? "" : hs.toString());
                boolean sorun = saglik.equalsIgnoreCase("SAĞLIKSIZ") || saglik.equalsIgnoreCase("unhealthy")
                    || durum.toLowerCase(Locale.US).contains("exited") || durum.toLowerCase(Locale.US).contains("restarting");
                if (sorun) s.konteynerSorun++;
                s.konteynerler.add(new String[] { k.optString("name"), durum, saglik,
                    String.format(Locale.US, "%.1f", k.optDouble("cpu", 0)), String.format(Locale.US, "%.0f", k.optDouble("memory", 0)), sorun ? "1" : "0" });
            }
            s.konteynerOk = it != null;
        } catch (Exception e) { }
        try {
            JSONObject st = new JSONObject(istek("/api/collections/system_stats/records?perPage=1&sort=-created&filter=" + suz(s.sistemId, "type='1m'"), null, t));
            JSONArray it = st.optJSONArray("items");
            if (it != null && it.length() > 0) {
                JSONObject x = it.getJSONObject(0).optJSONObject("stats");
                if (x != null) {
                    // bellek/disk GB (m toplam, mu kullanilan, s/su swap, d/du disk)
                    s.ramTopGb = x.optDouble("m", 0);
                    s.ramKulGb = x.optDouble("mu", 0);
                    s.swapTopGb = x.optDouble("s", 0);
                    s.swapKulGb = x.optDouble("su", 0);
                    s.diskTopGb = x.optDouble("d", 0);
                    s.diskKulGb = x.optDouble("du", 0);
                    // genel ag (bayt/sn): b = [giden, gelen]
                    JSONArray b = x.optJSONArray("b");
                    if (b != null && b.length() >= 2) s.ag = "↑ " + hizB(b.optDouble(0)) + "   ↓ " + hizB(b.optDouble(1));
                    // arayuz basina: ni = { ad: [giden/sn, gelen/sn, toplam giden, toplam gelen] }
                    JSONObject ni = x.optJSONObject("ni");
                    if (ni != null) {
                        StringBuilder sb = new StringBuilder();
                        Iterator<String> k = ni.keys();
                        while (k.hasNext()) {
                            String ad = k.next();
                            JSONArray a = ni.optJSONArray(ad);
                            if (a == null || a.length() < 4) continue;
                            if (sb.length() > 0) sb.append("\n");
                            sb.append(arayuzAdi(ad)).append(":  ↑ ").append(hizB(a.optDouble(0))).append("  ↓ ").append(hizB(a.optDouble(1)))
                              .append("   (açılıştan beri ↑ ").append(boyut(a.optDouble(2))).append(" ↓ ").append(boyut(a.optDouble(3))).append(")");
                        }
                        s.agArayuzler = sb.toString();
                    }
                    // disk G/C (bayt/sn): dio = [okuma, yazma]
                    JSONArray dio = x.optJSONArray("dio");
                    if (dio != null && dio.length() >= 2) s.diskIo = "okuma " + hizB(dio.optDouble(0)) + "   yazma " + hizB(dio.optDouble(1));
                    else if (x.has("dw")) s.diskIo = "okuma " + hizB(x.optDouble("dr", 0) * 1048576) + "   yazma " + hizB(x.optDouble("dw", 0) * 1048576);
                    // yuk ortalamasi
                    JSONArray la = x.optJSONArray("la");
                    if (la != null && la.length() >= 3)
                        s.yuk = String.format(Locale.US, "%.2f (1 dk)  %.2f (5 dk)  %.2f (15 dk)", la.optDouble(0), la.optDouble(1), la.optDouble(2));
                    // pil: bat = [yuzde, durum]  (durum: 3 sarj, 4 pille, 5 prizde bekliyor, 2 dolu)
                    JSONArray bat = x.optJSONArray("bat");
                    if (bat != null && bat.length() >= 2) {
                        int d = bat.optInt(1);
                        String ds = d == 3 ? "şarj oluyor" : (d == 4 ? "⚠ PRİZDE DEĞİL, pille çalışıyor" : (d == 2 || d == 5 ? "prizde" : "durum bilinmiyor"));
                        s.pil = "%" + bat.optInt(0) + " · " + ds;
                        s.pilDikkat = d == 4;
                    }
                    // fan
                    JSONObject f = x.optJSONObject("f");
                    if (f != null) {
                        StringBuilder sb = new StringBuilder();
                        Iterator<String> k = f.keys();
                        while (k.hasNext()) {
                            String ad = k.next();
                            int rpm = f.optInt(ad);
                            if (sb.length() > 0) sb.append(" · ");
                            sb.append(rpm == 0 ? "fan durgun (0 devir, serin olduğu için normal)" : "fan " + rpm + " devir/dk");
                        }
                        s.fan = sb.toString();
                    }
                    // sicakliklar
                    JSONObject tm = x.optJSONObject("t");
                    if (tm != null) {
                        StringBuilder sb = new StringBuilder();
                        Iterator<String> k = tm.keys();
                        while (k.hasNext()) {
                            String ad = k.next();
                            if (sb.length() > 0) sb.append("  ·  ");
                            sb.append(sensorAdi(ad)).append(" ").append(Math.round(tm.optDouble(ad))).append("°");
                        }
                        s.sicakliklar = sb.toString();
                    }
                }
            }
        } catch (Exception e) {
            s.ag = "";
        }
        try {
            JSONObject sm = new JSONObject(istek("/api/collections/smart_devices/records?perPage=5&filter=" + suz(s.sistemId, null), null, t));
            JSONArray it = sm.optJSONArray("items");
            if (it != null && it.length() > 0) {
                StringBuilder kisa = new StringBuilder();
                StringBuilder ayr = new StringBuilder();
                for (int i = 0; i < it.length(); i++) {
                    JSONObject d = it.getJSONObject(i);
                    String model = d.optString("model", d.optString("name", "disk"));
                    String durum = d.optString("state", d.optString("status", "?"));
                    boolean gecti = "PASSED".equalsIgnoreCase(durum) || "OK".equalsIgnoreCase(durum);
                    JSONArray at = d.optJSONArray("attributes");
                    double asinma = rv(at, "PercentageUsed");
                    double yedek = rv(at, "AvailableSpare");
                    double yedekEsik = rv(at, "AvailableSpareThreshold");
                    double kritik = rv(at, "CriticalWarning");
                    double yazilan = rv(at, "DataUnitsWritten");
                    double okunan = rv(at, "DataUnitsRead");
                    int sicak = d.has("temp") ? d.optInt("temp") : (int) rv(at, "Temperature");
                    int saat = d.has("hours") ? d.optInt("hours") : (int) rv(at, "PowerOnHours");
                    int cevrim = d.has("cycles") ? d.optInt("cycles") : (int) rv(at, "PowerCycles");
                    long kap = d.optLong("capacity", 0);

                    String ad = kisalt(model, 24) + (kap > 0 ? " (" + boyut(kap) + ")" : "");
                    if (i > 0) { kisa.append("\n"); ayr.append("\n\n"); }
                    kisa.append(gecti ? "SAĞLIKLI" : "⚠ " + durum).append(" · ").append(sicak).append("°").append(asinma >= 0 ? " · yıpranma %" + Math.round(asinma) : "");
                    ayr.append(ad).append("\nGenel sağlık testi: ").append(gecti ? "GEÇTİ (SAĞLIKLI)" : durum);
                    ayr.append("\nSıcaklık: ").append(sicak).append("°C");
                    if (asinma >= 0) ayr.append("\nYıpranma: %").append(Math.round(asinma)).append(" (100'e yaklaşırsa disk ömrünü doldurmuş demektir)");
                    if (yedek >= 0) ayr.append("\nYedek hücre: %").append(Math.round(yedek)).append(yedekEsik >= 0 ? " (alt sınır %" + Math.round(yedekEsik) + ")" : "");
                    if (yazilan >= 0) ayr.append("\nToplam yazılan veri: ").append(boyut(yazilan * 512000.0));
                    if (okunan >= 0) ayr.append("\nToplam okunan veri: ").append(boyut(okunan * 512000.0));
                    if (saat > 0) ayr.append("\nÇalışma süresi: ").append(saat).append(" saat (yaklaşık ").append(saat / 24).append(" gün)");
                    if (cevrim > 0) ayr.append("\nAçılıp kapanma: ").append(cevrim).append(" kez");
                    if (kritik >= 0) ayr.append("\nKritik uyarı: ").append(kritik == 0 ? "yok" : "VAR (" + Math.round(kritik) + ")");
                    boolean iyi = gecti && (asinma < 0 || asinma < 50) && (yedek < 0 || yedekEsik < 0 || yedek > yedekEsik + 20) && kritik <= 0 && sicak < 65;
                    if (i == 0) {
                        s.ssdIyi = iyi;
                        s.ssdSicak = sicak;
                        s.ssdAsinma = asinma;
                        s.ssdGecti = gecti;
                        s.ssd1 = ad + ": " + (gecti ? "SAĞLIKLI" : "⚠ " + durum) + " · " + sicak + "°";
                        s.ssd2 = (asinma >= 0 ? "Yıpranma %" + Math.round(asinma) : "") + (yedek >= 0 ? " · yedek hücre %" + Math.round(yedek) : "")
                            + (yazilan >= 0 ? " · yazılan " + boyut(yazilan * 512000.0) : "") + (okunan >= 0 ? " · okunan " + boyut(okunan * 512000.0) : "");
                        s.ssd3 = (saat > 0 ? saat + " sa (" + (saat / 24) + " gün) çalışmış" : "") + (cevrim > 0 ? " · " + cevrim + " açılış" : "")
                            + (kritik >= 0 ? " · kritik uyarı " + (kritik == 0 ? "yok" : "VAR") : "");
                        s.ssdNot = iyi ? "Disk çok sağlıklı: testten geçti, yıpranma düşük, yedek hücre dolu, sıcaklık normal."
                            : "⚠ Diske dikkat: yıpranma, yedek hücre, sıcaklık ya da kritik uyarıyı kontrol et.";
                    }
                }
                s.smart = kisa.toString();
                s.smartAyrinti = ayr.toString();
            } else {
                s.smart = "SMART kaydı yok";
            }
        } catch (Exception e) {
            s.smart = "SMART okunamadı (" + e.getMessage() + ")";
        }
        return s;
    }
}
