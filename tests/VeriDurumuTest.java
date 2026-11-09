package net.hermes.orbakiye;
import org.json.JSONObject;

public class VeriDurumuTest {
    static int hata;
    static void kontrol(boolean dogru, String ad) {
        System.out.println((dogru ? "GEÇTİ: " : "KALDI: ") + ad);
        if (!dogru) hata++;
    }
    public static void main(String[] args) throws Exception {
        SunucuVeri v = new SunucuVeri();
        v.ad = SunucuVeri.YENI;
        v.bes = new BeszelApi.Sonuc();
        v.bes.ok = true;
        v.bes.durum = "up";
        v.bakim = new JSONObject("{\"bakim\":{},\"konteyner\":{\"durmus\":[\"demo\"]}}");
        v.bakim.put("guncellendi", System.currentTimeMillis()/1000 - 3600);
        kontrol(!v.konteynerSorunlu(), "Eski bakım dosyası konteyner alarmı üretmez");
        v.bes.konteynerSorun = 1;
        kontrol(v.konteynerSorunlu(), "Eski bakım dosyası güncel Beszel sorununu susturmaz");
        v.bes.konteynerSorun = 0;
        v.bakim.put("guncellendi", System.currentTimeMillis()/1000);
        kontrol(v.konteynerSorunlu(), "Güncel bakım dosyası durmuş konteyneri gösterir");
        v.bakim.remove("guncellendi");
        kontrol(!v.bakimEski().isEmpty(), "Zaman damgası olmayan bakım güvenilir sayılmaz");
        v.bakim.put("guncellendi", System.currentTimeMillis()/1000 + 3600);
        kontrol(!v.bakimEski().isEmpty(), "Gelecek tarihli bakım güvenilir sayılmaz");
        kontrol(v.konteynerAlarmi() == null, "Bilinmeyen bakım alarmı düzeldi sayılmaz");
        v.bes.konteynerSorun = 1;
        kontrol(Boolean.TRUE.equals(v.konteynerAlarmi()), "Beszel alarmı eski bakım dosyasından bağımsızdır");
        v.bes.konteynerSorun = 0;
        long simdi = System.currentTimeMillis();
        v.bes.guncelMs = simdi;
        v.bes.konteynerOk = true;
        v.bakim = new JSONObject("{\"bakim\":{},\"yedek\":{\"sonuc\":\"hata\"},\"konteyner\":{\"durmus\":[]}}");
        v.bakim.put("guncellendi", simdi/1000);
        kontrol(v.genelBaslik("ok", simdi).startsWith("⚠"), "Yedek hatası genel başlığı değiştirir");
        v.bakim.getJSONObject("yedek").put("sonuc", "basarili");
        kontrol(!v.genelBaslik("ok", simdi).startsWith("●"), "Eksik alt alanlar yeşil başlık üretmez");
        v.bakim.getJSONObject("bakim").put("apt",0).put("guvenlik",0).put("yeniden_baslat",false).put("basarisiz_birim",new org.json.JSONArray());
        v.bakim.getJSONObject("yedek").put("son",simdi/1000);
        v.bakim.getJSONObject("konteyner").put("beklenen",2).put("calisan",2);
        kontrol(v.genelBaslik("ok", simdi).startsWith("●"), "Tüm kontroller tam ve sağlıklıysa başlık yeşildir");
        v.bes.konteynerOk = false;
        kontrol(v.konteynerAlarmi() == null, "Başarısız Beszel sorgusu düzeldi bildirimi üretmez");
        v.bes.konteynerOk = true;
        kontrol(Boolean.FALSE.equals(v.konteynerAlarmi()), "İki güncel sağlıklı kaynak alarmı kapatır");
        v.bakim.put("ornek", true);
        kontrol(!v.bakimGecerli(), "Örnek dosya gerçek sağlık verisi sayılmaz");
        v.bakim = null;
        kontrol(!v.genelBaslik("ok", simdi).startsWith("●"), "Bakım yokken her şey yolunda denmez");
        kontrol(v.genelBaslik("ok", simdi-120000).startsWith("◌"), "Eski çekim başlıkta belirtilir");
        kontrol(SunucuVeri.canliDurumu(new double[]{20,40,simdi,1},180000).isEmpty(), "Güncel canlı ölçüm kabul edilir");
        kontrol(!SunucuVeri.canliDurumu(new double[]{20,40,simdi-3600000,1},180000).isEmpty(), "Eski canlı ölçüm reddedilir");
        kontrol(!SunucuVeri.canliDurumu(new double[]{20,40,simdi,0},180000).isEmpty(), "Çevrim dışı ajan ölçümü reddedilir");
        kontrol(!SunucuVeri.canliDurumu(new double[]{-1,40,simdi,1},180000).isEmpty(), "Eksik CPU sıfır gibi çizilmez");
        if (hata > 0) throw new AssertionError(hata + " kontrol başarısız");
    }
}
