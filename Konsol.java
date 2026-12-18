import java.util.StringJoiner;

// SanalDisk.java ile aynı klasörde derleyin.
public class Konsol {
    static String zincir(SanalDisk disk, int sira) {
        StringJoiner yol = new StringJoiner(" → ");
        for (int blok : disk.oku(sira)) yol.add(String.valueOf(blok));
        return yol.add("SON").toString();
    }

    public static void main(String[] args) {
        SanalDisk disk = SanalDisk.ornek();
        System.out.printf("%-13s%-10s%-11s%s%n","Dosya", "Boyut", "Ayrılan", "FAT zinciri");
        for (int i = 0; i < disk.dosyaSayisi(); i++) {
            SanalDisk.Dosya d = disk.dosya(i);
            int alan = disk.oku(i).size() * SanalDisk.BLOK_BOYUTU;
            System.out.printf("%-13s%-10s%-11s%s%n", d.ad, d.boyut+" KiB", alan+" KiB", zincir(disk,i));
        }
        System.out.printf("Veri %d KiB   Ayrılan %d KiB   Boş %d KiB   İç parçalanma %d KiB%n",
            disk.veriBoyutu(), disk.ayrilanAlan(), disk.bosAlan(), disk.icParcalanma());
        disk.birlestir();
        System.out.println("Birleştirme sonrası sunum.pdf     " + zincir(disk,2));
    }
}
