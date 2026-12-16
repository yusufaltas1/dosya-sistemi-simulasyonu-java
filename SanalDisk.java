import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Tüm işlemler bellekte yapılır. Gerçek diske dosya yazılmaz.
public class SanalDisk {
    public static final int BLOK_SAYISI = 24;
    public static final int BLOK_BOYUTU = 4; // KiB
    private static final int BOS = -2;
    private static final int SON = -1;

    static class Dosya {
        final String ad;
        final int boyut;
        int ilkBlok;

        Dosya(String ad, int boyut, int ilkBlok) {
            this.ad = ad;
            this.boyut = boyut;
            this.ilkBlok = ilkBlok;
        }
    }

    // FAT dizisindeki her hücre bir sonraki blok numarasını, BOS veya SON değerini tutar.
    private final int[] fat = new int[BLOK_SAYISI];
    private final List<Dosya> dizin = new ArrayList<>();

    public SanalDisk() {
        Arrays.fill(fat, BOS);
    }

    public int dosyaSayisi() {
        return dizin.size();
    }

    public Dosya dosya(int sira) {
        return dizin.get(sira);
    }

    public int bosAlan() {
        int sayac = 0;
        for (int deger : fat) {
            if (deger == BOS) sayac++;
        }
        return sayac * BLOK_BOYUTU;
    }

    public int veriBoyutu() {
        int toplam = 0;
        for (Dosya d : dizin) toplam += d.boyut;
        return toplam;
    }

    public int ayrilanAlan() {
        return BLOK_SAYISI * BLOK_BOYUTU - bosAlan();
    }

    public int icParcalanma() {
        return ayrilanAlan() - veriBoyutu();
    }

    // Örneğin 18 KiB için (18 + 3) / 4 = 5 blok gerekir.
    private int gerekenBlok(int boyut) {
        return (boyut + BLOK_BOYUTU - 1) / BLOK_BOYUTU;
    }

    public void olustur(String ad, int boyut) {
        if (ad == null || ad.trim().isEmpty() || ad.trim().length() > 18)
            throw new IllegalArgumentException("Ad 1 ile 18 karakter arasında olmalı.");
        ad = ad.trim();
        if (!ad.matches("[\\p{L}0-9_. -]+") || ad.equals(".") || ad.equals(".."))
            throw new IllegalArgumentException("Ad için harf, sayı, boşluk, nokta, - veya _ kullanın.");
        for (Dosya d : dizin) {
            if (d.ad.equalsIgnoreCase(ad))
                throw new IllegalArgumentException("Bu dosya adı zaten var.");
        }
        if (boyut < 1) throw new IllegalArgumentException("Boyut en az 1 KiB olmalı.");
        if (boyut > bosAlan()) throw new IllegalArgumentException("Yeterli boş alan yok.");

        int ilk = BOS;
        int onceki = BOS;
        int kalan = gerekenBlok(boyut);
        for (int i = 0; i < fat.length && kalan > 0; i++) {
            if (fat[i] == BOS) {
                if (ilk == BOS) ilk = i;
                else fat[onceki] = i;
                fat[i] = SON;
                onceki = i;
                kalan--;
            }
        }
        dizin.add(new Dosya(ad, boyut, ilk));
    }

    // Dizin kaydından başla, SON değerine kadar bağlantıları izle.
    public List<Integer> oku(int sira) {
        List<Integer> zincir = new ArrayList<>();
        int i = dosya(sira).ilkBlok;
        while (i != SON) {
            if (i < 0 || i >= fat.length || zincir.contains(i))
                throw new IllegalStateException("FAT zinciri geçersiz.");
            zincir.add(i);
            i = fat[i];
        }
        return zincir;
    }

    public void sil(int sira) {
        for (int i : oku(sira)) fat[i] = BOS;
        dizin.remove(sira);
    }

    // Gerçek veri saklanmadığı için yalnızca FAT ve ilk bloklar güncellenir.
    public void birlestir() {
        Arrays.fill(fat, BOS);
        int konum = 0;
        for (Dosya d : dizin) {
            d.ilkBlok = konum;
            int adet = gerekenBlok(d.boyut);
            for (int j = 0; j < adet; j++) {
                fat[konum] = (j == adet - 1) ? SON : konum + 1;
                konum++;
            }
        }
    }

    public static SanalDisk ornek() {
        SanalDisk disk = new SanalDisk();
        disk.olustur("notlar.txt", 10);
        disk.olustur("gecici.tmp", 8);
        disk.olustur("resim.jpg", 14);
        disk.sil(1);
        disk.olustur("sunum.pdf", 18);
        return disk;
    }
}
