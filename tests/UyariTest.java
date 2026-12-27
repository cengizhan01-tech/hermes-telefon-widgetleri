package net.hermes.orbakiye;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/** Gerçek Uyari sınıfını sahte Context ile çalıştırır. Bildirim servisi yoktur; alarm durumu tercihlerden okunur. */
public class UyariTest {
    static int hata;
    static final Map<String, Object> KAYIT = new HashMap<String, Object>();

    static void kontrol(boolean dogru, String ad) {
        System.out.println((dogru ? "GEÇTİ: " : "KALDI: ") + ad);
        if (!dogru) hata++;
    }

    static final InvocationHandler TERCIH = new InvocationHandler() {
        public Object invoke(Object p, Method m, Object[] a) {
            String ad = m.getName();
            if (ad.equals("edit")) return Proxy.newProxyInstance(UyariTest.class.getClassLoader(), new Class<?>[] { SharedPreferences.Editor.class }, this);
            if (ad.startsWith("put")) { KAYIT.put((String) a[0], a[1]); return p; }
            if (ad.startsWith("get")) return KAYIT.containsKey(a[0]) ? KAYIT.get(a[0]) : a[1];
            if (ad.equals("apply")) return null;
            throw new UnsupportedOperationException(ad);
        }
    };

    static class SahteContext extends ContextWrapper {
        SahteContext() { super(null); }
        @Override public SharedPreferences getSharedPreferences(String ad, int mod) {
            return (SharedPreferences) Proxy.newProxyInstance(UyariTest.class.getClassLoader(), new Class<?>[] { SharedPreferences.class }, TERCIH);
        }
        @Override public Object getSystemService(String ad) { return null; }
    }

    static boolean alarm(String anahtar) { return Boolean.TRUE.equals(KAYIT.get("a_" + anahtar)); }

    static CodexApi.Veri kota(long yasSn, long kalanSn) {
        long simdi = System.currentTimeMillis() / 1000;
        CodexApi.Veri k = new CodexApi.Veri();
        k.var = true;
        k.kisaYuzde = k.uzunYuzde = 99;
        k.guncellendi = yasSn < 0 ? 0 : simdi - yasSn;
        k.kisaYenilenme = k.uzunYenilenme = simdi + kalanSn;
        return k;
    }

    static void servis(Context c, String kisa, boolean ok, int kez) {
        HermesApi.Veri v = new HermesApi.Veri();
        v.ulasildi = true;
        HermesApi.Svc s = new HermesApi.Svc();
        s.ad = s.kisa = kisa;
        s.ok = ok;
        v.servisler.add(s);
        for (int i = 0; i < kez; i++) Uyari.kontrol(c, v);
    }

    public static void main(String[] args) throws Exception {
        // android.jar kurucuları "Stub!" atar; nesne kurucusuz oluşturulur.
        Field f = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        f.setAccessible(true);
        Context c = (Context) ((sun.misc.Unsafe) f.get(null)).allocateInstance(SahteContext.class);

        Uyari.kotaKontrol(c, kota(7200, 3600));
        kontrol(!alarm("kota_kisa") && !alarm("kota_uzun"), "Bayat Codex verisi alarm üretmez");
        Uyari.kotaKontrol(c, kota(-1, 3600));
        kontrol(!alarm("kota_kisa") && !alarm("kota_uzun"), "Zaman damgası olmayan Codex verisi alarm üretmez");
        Uyari.kotaKontrol(c, kota(60, -60));
        kontrol(!alarm("kota_kisa") && !alarm("kota_uzun"), "Yenilenme anı geçmiş Codex penceresi alarm üretmez");
        Uyari.kotaKontrol(c, kota(60, 3600));
        kontrol(alarm("kota_kisa") && alarm("kota_uzun"), "Güncel ve dolu Codex kotası alarm üretir");
        Uyari.kotaKontrol(c, kota(7200, 3600));
        kontrol(alarm("kota_kisa"), "Bayat veri açık alarmı düzeldi saymaz");

        servis(c, "Yok", false, 5);
        kontrol(!alarm("svc_Yok"), "Hiç ayakta görülmemiş servis alarm üretmez");
        servis(c, "Var", true, 1);
        servis(c, "Var", false, 2);
        kontrol(alarm("svc_Var"), "Ayakta görülmüş servis kapanınca alarm üretir");
        servis(c, "Var", true, 1);
        kontrol(!alarm("svc_Var"), "Servis geri gelince alarm kapanır");

        Sunucu.ctx = c;
        Sunucu.kaydet(c, "100.64.0.9");
        servis(c, "Var", false, 5);
        kontrol(!alarm("svc_Var"), "Sunucu adresi değişince eski sunucunun servisi alarm üretmez");
        kontrol(!Sunucu.https(), "http adresi https uyarısı üretmez");
        Sunucu.kaydet(c, " HTTPS://sunucum.ornek.ts.net:8443/yol ");
        kontrol(Sunucu.https() && Sunucu.ip().equals("http://sunucum.ornek.ts.net"), "https girişi algılanır; bağlantı http kalır");

        if (hata > 0) throw new AssertionError(hata + " kontrol başarısız");
    }
}
