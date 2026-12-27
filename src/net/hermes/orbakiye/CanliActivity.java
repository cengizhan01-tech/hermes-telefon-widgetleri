package net.hermes.orbakiye;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Bir sunucunun canlı ekranı (extra "sunucu" = ana-sunucu | bulut-sunucu).
 * 3 sn'de bir CPU/RAM (ana-sunucu: Homepage, gerçek anlık; bulut-sunucu: Beszel, dakikada bir değişir),
 * 60 sn'de bir tam veri (Beszel + bakım JSON) ve son 1 saatin grafiği. Ekran kapanınca sorgu durur.
 */
public class CanliActivity extends Activity {
    static final long CANLI_MS = 3000L, TAM_MS = 60000L;
    static final int CANLI_NOKTA = 100;

    String sunucu;
    Tema t;
    Handler h = new Handler(Looper.getMainLooper());
    volatile boolean gorunur;
    boolean sorguSuruyor;  // Yalnız ana iş parçacığı değiştirir.
    int oturum;
    long sonTam;
    final List<float[]> canli = new ArrayList<float[]>();   // {cpu, ram}
    final List<Long> canliZaman = new ArrayList<Long>();

    TextView deger, durum, donanim, kaynak, isi, nc, bakim, yedek, kont, ssd;
    Grafik gCanli, gSaat, gAg;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        sunucu = SunucuVeri.ESKI.equals(getIntent().getStringExtra("sunucu")) ? SunucuVeri.ESKI : SunucuVeri.YENI;
        t = Tema.mevcut(this);
        boolean yeni = SunucuVeri.YENI.equals(sunucu);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundResource(t.bg);
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        k.setPadding(pad, pad * 2, pad, pad * 2);
        sv.addView(k);
        setContentView(sv);

        TextView bas = yazi(yeni ? "✦ ANA SUNUCU · ana-sunucu" : "☁ BULUT SUNUCU · bulut-sunucu", 22, t.baslik);
        bas.setTypeface(t.mono ? Typeface.MONOSPACE : Typeface.DEFAULT_BOLD, Typeface.BOLD);
        k.addView(bas);
        k.addView(deger = yazi("Yükleniyor…", 26, t.tamam));
        deger.setTypeface(Typeface.DEFAULT_BOLD);
        k.addView(durum = yazi("", 12, t.guncel));

        k.addView(baslik(yeni ? "CANLI · 3 SN · SON 5 DK" : "CANLI · 3 SN · SON 5 DK (Beszel dakikada bir günceller)"));
        k.addView(gCanli = new Grafik(this));
        k.addView(baslik("SON 1 SAAT · CPU VE RAM (BESZEL)"));
        k.addView(gSaat = new Grafik(this));
        k.addView(baslik("SON 1 SAAT · AĞ (BESZEL)"));
        k.addView(gAg = new Grafik(this));

        k.addView(baslik("DONANIM VE YAZILIM"));
        k.addView(donanim = yazi("", 15, t.chipYazi));
        k.addView(baslik("KAYNAKLAR"));
        k.addView(kaynak = yazi("", 15, t.chipYazi));
        k.addView(baslik("SICAKLIK, FAN VE GÜÇ"));
        k.addView(isi = yazi("", 15, t.chipYazi));
        if (!yeni) {
            k.addView(baslik("NEXTCLOUD"));
            k.addView(nc = yazi("", 15, t.chipYazi));
        }
        k.addView(baslik("BAKIM"));
        k.addView(bakim = yazi("", 15, t.chipYazi));
        k.addView(baslik("YEDEK"));
        k.addView(yedek = yazi("", 15, t.chipYazi));
        k.addView(baslik("KONTEYNERLER"));
        k.addView(kont = yazi("", 15, t.chipYazi));
        k.addView(baslik("DİSK SAĞLIĞI"));
        k.addView(ssd = yazi("", 15, t.chipYazi));
        if (yeni) {
            Button d = new Button(this);
            d.setText("Hermes ayrıntı paneli (gateway, model, servisler)");
            d.setAllCaps(false);
            d.setOnClickListener(new View.OnClickListener() {
                public void onClick(View x) {
                    startActivity(new Intent(CanliActivity.this, HermesActivity.class));
                }
            });
            k.addView(d);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        gorunur = true;
        oturum++;
        canli.clear();
        canliZaman.clear();
        sonTam = 0;
        dongu();
    }

    @Override
    protected void onPause() {
        gorunur = false;
        oturum++;
        h.removeCallbacksAndMessages(null);
        super.onPause();
    }

    void dongu() {
        if (!gorunur || sorguSuruyor) return;
        sorguSuruyor = true;
        final int baslangicOturumu = oturum;
        final boolean tam = System.currentTimeMillis() - sonTam >= TAM_MS;
        if (tam) sonTam = System.currentTimeMillis();
        final Context c = getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                double[] olcum = null;
                SunucuVeri veri = null;
                JSONArray gecmis = null;
                try {
                    // Tam sorgu uzun sürerse anlık ölçüm çizilmeden önce eskimesin.
                    veri = tam ? SunucuVeri.getir(c, sunucu) : null;
                    gecmis = veri != null && veri.bes != null && veri.bes.ok ? BeszelApi.gecmis(veri.bes.sistemId, 60) : null;
                    olcum = anlik(c);
                } catch (Exception e) {
                    // Başarısız ölçüm 'veri alınamadı' olarak çizilir; döngü durmaz.
                }
                final double[] a = olcum;
                final SunucuVeri v = veri;
                final JSONArray gec = gecmis;
                runOnUiThread(new Runnable() {
                    public void run() {
                        sorguSuruyor = false;
                        if (!gorunur) return;
                        if (baslangicOturumu == oturum) {
                            canliCiz(a);
                            if (v != null) tamCiz(v, gec);
                        }
                        // Önceki istek bitti; sonraki tur artık başlayabilir.
                        h.postDelayed(new Runnable() {
                            public void run() { dongu(); }
                        }, CANLI_MS);
                    }
                });
            }
        }).start();
    }

    /** {cpu, ram, kaynak zamanı ms, çevrimiçi=1} */
    double[] anlik(Context c) {
        if (!Sunucu.var()) return null;
        if (SunucuVeri.YENI.equals(sunucu)) {
            try {
                JSONObject cpu = new JSONObject(HermesApi.get(HermesApi.hp() + "/api/widgets/resources?type=cpu", 2500)).getJSONObject("cpu");
                JSONObject m = new JSONObject(HermesApi.get(HermesApi.hp() + "/api/widgets/resources?type=memory", 2500)).getJSONObject("memory");
                double top = m.optDouble("total", 0);
                double ram = top > 0 && m.has("available") ? (top - m.optDouble("available", 0)) * 100 / top : -1;
                return new double[] { cpu.optDouble("usage", -1), ram, System.currentTimeMillis(), 1 };
            } catch (Exception e) {
                return null;
            }
        }
        BeszelApi.ayarla(c);
        return BeszelApi.anlik(sunucu);
    }

    void canliCiz(double[] a) {
        String z = new SimpleDateFormat("HH:mm:ss", new Locale("tr")).format(new Date());
        String sorun = SunucuVeri.canliDurumu(a, SunucuVeri.YENI.equals(sunucu) ? 60000L : 180000L);
        if (sorun.length() > 0) {
            deger.setText(sorun);
            deger.setTextColor(t.dusuk);
            durum.setText(z + (a == null ? "  ·  Tailscale açık mı? Beszel girişi yapıldı mı?" : "  ·  kaynak " + SunucuVeri.once((long) a[2])));
            canli.clear();
            canliZaman.clear();
            gCanli.ayarla(new float[0][], new int[0], new String[0], 100, "%");
            return;
        }
        canli.add(new float[] { (float) a[0], (float) a[1] });
        long simdi = System.currentTimeMillis();
        canliZaman.add(simdi);
        while (canli.size() > CANLI_NOKTA || simdi - canliZaman.get(0) > 300000L) {
            canli.remove(0);
            canliZaman.remove(0);
        }
        deger.setText(String.format(Locale.US, "CPU %.0f%%   RAM %.0f%%", a[0], a[1]));
        deger.setTextColor(HermesWidget.renkYuzde(t, Math.max(a[0], a[1])));
        durum.setText(z + "  ·  sorgu sonrası 3 sn" + (SunucuVeri.YENI.equals(sunucu) ? "  ·  kaynak Homepage (anlık)"
            : "  ·  Beszel kaydı " + SunucuVeri.once((long) a[2])) + "  ·  tema: " + t.ad);
        float[][] s = new float[2][canli.size()];
        for (int i = 0; i < canli.size(); i++) { s[0][i] = canli.get(i)[0]; s[1][i] = canli.get(i)[1]; }
        gCanli.ayarla(s, new int[] { t.baslik, t.orta }, new String[] { "CPU", "RAM" }, 100, "%");
    }

    void tamCiz(SunucuVeri v, JSONArray gec) {
        BeszelApi.Sonuc b = v.bes;
        if (b == null || !b.ok) {
            donanim.setText(b == null ? "—" : (b.girisYok ? "Beszel girişi gerekli (uygulama → Beszel girişi)." : "⚠ " + b.hata));
            donanim.setTextColor(t.dusuk);
            kaynak.setText("Veri alınamadı");
            isi.setText("Veri alınamadı");
            ssd.setText("Veri alınamadı");
        } else {
            donanim.setText((v.cevrimici() ? "" : "⚠ Beszel durumu: " + b.durum + "\n") + v.donanim());
            donanim.setTextColor(v.cevrimici() ? t.chipYazi : t.dusuk);
            kaynak.setText(v.kaynak() + (b.agArayuzler.length() > 0 ? "\n" + b.agArayuzler : ""));
            isi.setText((b.sicakliklar.length() > 0 ? "🌡 " + b.sicakliklar : "Sıcaklık verisi yok")
                + (b.fan.length() > 0 ? "\n" + b.fan : "") + (b.pil.length() > 0 ? "\nSunucu pili: " + b.pil : ""));
            isi.setTextColor(b.pilDikkat ? t.dusuk : t.chipYazi);
            ssd.setText(b.smartAyrinti.length() > 0 ? b.smartAyrinti + (b.ssdNot.length() > 0 ? "\n" + b.ssdNot : "") : b.smart);
            ssd.setTextColor(b.smartAyrinti.length() > 0 && !b.ssdIyi ? t.dusuk : t.chipYazi);
        }
        if (nc != null) { nc.setText(v.nextcloudMetni()); nc.setTextColor(v.nextcloudSorunlu() ? t.dusuk : t.chipYazi); }
        bakim.setText(v.bakimMetni());
        bakim.setTextColor(v.bakimSorunlu() ? t.dusuk : t.chipYazi);
        yedek.setText(v.yedekMetni());
        yedek.setTextColor(v.yedekSorunlu() ? t.dusuk : t.chipYazi);
        kont.setText(v.konteynerMetni());
        kont.setTextColor(v.konteynerSorunlu() ? t.dusuk : t.chipYazi);

        if (gec != null && gec.length() > 0) {
            int n = gec.length();
            float[][] s = new float[2][n], ag = new float[2][n];
            for (int i = 0; i < n; i++) {
                JSONObject x = gec.optJSONObject(i);
                s[0][i] = (float) x.optDouble("cpu", 0);
                s[1][i] = (float) x.optDouble("mp", 0);
                JSONArray bb = x.optJSONArray("b");
                ag[0][i] = bb == null ? 0 : (float) bb.optDouble(0, 0);
                ag[1][i] = bb == null ? 0 : (float) bb.optDouble(1, 0);
            }
            gSaat.ayarla(s, new int[] { t.baslik, t.orta }, new String[] { "CPU", "RAM" }, 100, "%");
            gAg.ayarla(ag, new int[] { t.tamam, t.dusuk }, new String[] { "↑ giden", "↓ gelen" }, 0, "B/s");
        } else {
            gSaat.ayarla(new float[0][], new int[0], new String[0], 100, "%");
            gAg.ayarla(new float[0][], new int[0], new String[0], 0, "B/s");
        }
    }

    int dp(int x) {
        return (int) (x * getResources().getDisplayMetrics().density);
    }

    TextView yazi(String s, int sp, int renk) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(sp);
        v.setTextColor(renk);
        if (t.mono) v.setTypeface(Typeface.MONOSPACE);
        v.setPadding(0, 5, 0, 5);
        return v;
    }

    TextView baslik(String s) {
        TextView v = yazi(s, 13, t.baslik);
        v.setTypeface(t.mono ? Typeface.MONOSPACE : Typeface.DEFAULT_BOLD, Typeface.BOLD);
        v.setLetterSpacing(0.12f);
        v.setPadding(0, 28, 0, 8);
        return v;
    }

    /** Basit çizgi grafik: her seri kendi rengiyle; ust <= 0 ise ölçek en büyük değere göre. */
    static class Grafik extends View {
        float[][] seri = new float[0][];
        int[] renk = new int[0];
        String[] ad = new String[0];
        float ust;
        String birim = "";
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final float yog;

        Grafik(Context c) {
            super(c);
            yog = c.getResources().getDisplayMetrics().density;
            setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int) (140 * yog)));
        }

        void ayarla(float[][] s, int[] r, String[] a, float ust, String birim) {
            seri = s;
            renk = r;
            ad = a;
            this.ust = ust;
            this.birim = birim;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), ust2 = ust;
            if (ust2 <= 0) {
                for (float[] s : seri) for (float x : s) ust2 = Math.max(ust2, x);
                ust2 = Math.max(ust2 * 1.15f, 1);
            }
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(yog);
            p.setColor(0x33FFFFFF);
            for (int i = 0; i <= 4; i++) c.drawLine(0, h * i / 4, w, h * i / 4, p);
            p.setStrokeWidth(2 * yog);
            for (int k = 0; k < seri.length; k++) {
                float[] s = seri[k];
                if (s.length < 2) continue;
                Path yol = new Path();
                for (int i = 0; i < s.length; i++) {
                    float x = w * i / (s.length - 1), y = h - Math.min(1f, s[i] / ust2) * h;
                    if (i == 0) yol.moveTo(x, y); else yol.lineTo(x, y);
                }
                p.setColor(renk[k]);
                c.drawPath(yol, p);
            }
            p.setStyle(Paint.Style.FILL);
            p.setTextSize(12 * yog);
            float x = 4 * yog;
            for (int k = 0; k < ad.length; k++) {
                p.setColor(renk[k]);
                String son = seri[k].length > 0 ? " " + deger(seri[k][seri[k].length - 1]) : "";
                c.drawText(ad[k] + son, x, 14 * yog, p);
                x += p.measureText(ad[k] + son) + 12 * yog;
            }
            p.setColor(0x99FFFFFF);
            String tepe = "üst " + deger(ust2);
            c.drawText(tepe, w - p.measureText(tepe) - 4 * yog, 14 * yog, p);
        }

        String deger(float v) {
            return "%".equals(birim) ? String.format(Locale.US, "%.0f%%", v) : BeszelApi.hizB(v);
        }
    }
}
