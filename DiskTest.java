import java.util.Arrays;
import java.util.List;

public class DiskTest {
    static int sayac;

    static void kontrol(boolean sonuc, String test) {
        if (!sonuc) throw new AssertionError(test);
        System.out.println("OK  " + test);
        sayac++;
    }

    static boolean reddedildi(SanalDisk d, String ad, int boyut) {
        try {
            d.olustur(ad, boyut);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        SanalDisk disk = new SanalDisk();
        kontrol(disk.bosAlan() == 96 && disk.dosyaSayisi() == 0, "Yeni disk");
        disk.olustur("deneme.txt", 1);
        kontrol(disk.oku(0).equals(Arrays.asList(0)) && disk.icParcalanma() == 3, "Tek blok");
        kontrol(reddedildi(disk, "deneme.txt", 2), "Aynı ad");
        kontrol(reddedildi(disk, " ", 1) && reddedildi(disk, "a", 0), "Geçersiz ad ve boyut");
        disk.sil(0);
        disk.olustur("tam", 96);
        kontrol(disk.oku(0).size() == 24 && disk.bosAlan() == 0, "Tam kapasite");
        kontrol(reddedildi(disk, "ek", 1) && disk.veriBoyutu() == 96, "Yetersiz alan");
        disk.sil(0);
        kontrol(disk.bosAlan() == 96, "Blokların serbest kalması");

        disk = SanalDisk.ornek();
        List<Integer> zincir = Arrays.asList(3, 4, 9, 10, 11);
        kontrol(disk.oku(2).equals(zincir), "Silinen dosyanın bloklarının yeniden kullanımı");
        kontrol(disk.ayrilanAlan() == 48 && disk.veriBoyutu() == 42
                && disk.icParcalanma() == 6, "Örnek alan hesabı");
        kontrol(reddedildi(disk, "fazla", 49) && disk.oku(2).equals(zincir),
                "Başarısız işlem mevcut zinciri korur");
        disk.birlestir();
        kontrol(disk.oku(2).equals(Arrays.asList(7, 8, 9, 10, 11)), "Birleştirme");
        kontrol(disk.veriBoyutu() == 42 && disk.icParcalanma() == 6 && disk.bosAlan() == 48,
                "Birleştirme sonrası alan hesabı");
        System.out.println(sayac + " test başarılı.");
    }
}
