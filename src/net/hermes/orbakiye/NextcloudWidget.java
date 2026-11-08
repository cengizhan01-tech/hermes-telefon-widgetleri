package net.hermes.orbakiye;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Nextcloud Sunucu · hermesserver: Beszel (donanım, kaynak, konteyner) + hermesserver-bakim.json (Nextcloud, bakım, yedek). */
public class NextcloudWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH = "net.hermes.orbakiye.NEXTCLOUD_REFRESH";
    static volatile SunucuVeri son;

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        RefreshService.baslat(c);
        cizVeGuncelle(c, m, ids, goAsync());
    }

    @Override
    public void onEnabled(Context c) {
        RefreshService.baslat(c);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        if (ACTION_REFRESH.equals(i.getAction())) {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            RefreshService.baslat(c);
            cizVeGuncelle(c, m, m.getAppWidgetIds(new ComponentName(c, NextcloudWidget.class)), goAsync());
        } else {
            super.onReceive(c, i);
        }
    }

    static void cizVeGuncelle(final Context c, final AppWidgetManager m, final int[] ids, final BroadcastReceiver.PendingResult pr) {
        gor(c, m, ids, son, true);
        new Thread(new Runnable() {
            public void run() {
                try {
                    guncelle(c, m, ids);
                } catch (Throwable t) {
                    // sessiz geç
                } finally {
                    if (pr != null) pr.finish();
                }
            }
        }).start();
    }

    /** Veriyi çek, widget'ı çiz (RefreshService de bunu çağırır). */
    static void guncelle(Context c, AppWidgetManager m, int[] ids) {
        SunucuVeri v = SunucuVeri.getir(c.getApplicationContext(), SunucuVeri.ESKI);
        if (v.bes != null && v.bes.ok) son = v;
        gor(c, m, ids, v.bes != null && v.bes.ok ? v : (son != null ? son : v), false);
    }

    static void gor(Context c, AppWidgetManager m, int[] ids, SunucuVeri d, boolean yukleniyor) {
        if (ids == null || ids.length == 0) return;
        Tema t = Tema.mevcut(c);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.nextcloud_widget);
            v.setInt(R.id.root, "setBackgroundResource", t.bg);
            v.setTextViewText(R.id.n_title, t.mono ? "▌ NEXTCLOUD SUNUCU // hermesserver" : "☁  NEXTCLOUD SUNUCU · hermesserver");
            v.setTextColor(R.id.n_title, t.baslik);
            v.setTextColor(R.id.n_refresh, t.ayar);
            for (int x : new int[] { R.id.n_sec_nc, R.id.n_sec_bakim, R.id.n_sec_kont }) v.setTextColor(x, t.baslik);
            for (int x : new int[] { R.id.n_donanim, R.id.n_detay, R.id.n_nc, R.id.n_bakim, R.id.n_kont }) v.setTextColor(x, t.aciklama);
            for (int x : new int[] { R.id.n_cpu_t, R.id.n_ram_t, R.id.n_disk_t }) v.setTextColor(x, t.chipYazi);
            v.setTextColor(R.id.n_updated, t.guncel);

            BeszelApi.Sonuc b = d == null ? null : d.bes;
            if (b == null || !b.ok) {
                v.setTextViewText(R.id.n_overall, b != null && (b.hata != null || b.girisYok) ? "⚠ VERİ YOK" : "…");
                v.setTextColor(R.id.n_overall, t.dusuk);
                v.setTextViewText(R.id.n_donanim, b == null ? "Yükleniyor…"
                    : (b.girisYok ? "Beszel girişi gerekli (uygulama → Beszel girişi)." : b.hata));
                for (int x : new int[] { R.id.n_detay, R.id.n_nc, R.id.n_bakim, R.id.n_kont }) v.setTextViewText(x, "");
            } else {
                boolean acik = d.cevrimici();
                boolean sorun = d.bakimSorunlu() || d.yedekSorunlu() || d.konteynerSorunlu() || d.nextcloudSorunlu();
                v.setTextViewText(R.id.n_overall, !acik ? "⚠ ÇEVRİM DIŞI (" + b.durum + ")" : (sorun ? "⚠ DİKKAT GEREKİYOR" : "● HER ŞEY YOLUNDA"));
                v.setTextColor(R.id.n_overall, !acik || sorun ? t.dusuk : t.tamam);
                v.setTextViewText(R.id.n_donanim, d.donanim());

                v.setTextViewText(R.id.n_cpu_t, String.format(Locale.US, "CPU %.0f%%", Math.max(0, b.cpuY)));
                v.setTextViewText(R.id.n_ram_t, String.format(Locale.US, "RAM %.0f%%", Math.max(0, b.ramY)));
                v.setTextViewText(R.id.n_disk_t, String.format(Locale.US, "Disk %.0f%%", Math.max(0, b.diskY)));
                HermesWidget.bar(v, R.id.n_cpu, b.cpuY, HermesWidget.renkYuzde(t, b.cpuY));
                HermesWidget.bar(v, R.id.n_ram, b.ramY, HermesWidget.renkYuzde(t, b.ramY));
                HermesWidget.bar(v, R.id.n_disk, b.diskY, HermesWidget.renkYuzde(t, b.diskY));

                String kay = d.kaynak();
                if (b.sicakliklar.length() > 0) kay += "\n🌡 " + b.sicakliklar;
                if (b.ssd1.length() > 0) kay += "\nSSD " + b.ssd1;
                v.setTextViewText(R.id.n_detay, kay);

                v.setTextViewText(R.id.n_nc, d.nextcloudMetni());
                v.setTextColor(R.id.n_nc, d.nextcloudSorunlu() ? t.dusuk : t.aciklama);
                v.setTextViewText(R.id.n_bakim, d.bakimMetni() + "\n" + d.yedekMetni());
                v.setTextColor(R.id.n_bakim, d.bakimSorunlu() || d.yedekSorunlu() ? t.dusuk : t.aciklama);
                v.setTextViewText(R.id.n_kont, d.konteynerMetni());
                v.setTextColor(R.id.n_kont, d.konteynerSorunlu() ? t.dusuk : t.aciklama);
            }
            String z = d != null ? new SimpleDateFormat("HH:mm:ss", new Locale("tr")).format(new Date(d.zaman)) : "-";
            String bes = b != null && b.guncelMs > 0 ? "  ·  Beszel " + SunucuVeri.once(b.guncelMs) : "";
            v.setTextViewText(R.id.n_updated, (yukleniyor ? "↻ yenileniyor…  " : "") + z + bes + "  ·  1 dk'da bir  ·  çift dokun: canlı ekran");

            v.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(c, 55,
                new Intent(c, TapActivity.class).putExtra("tur", "nextcloud"), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            v.setOnClickPendingIntent(R.id.n_refresh, PendingIntent.getBroadcast(c, 51,
                new Intent(c, NextcloudWidget.class).setAction(ACTION_REFRESH), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            m.updateAppWidget(id, v);
        }
    }
}
