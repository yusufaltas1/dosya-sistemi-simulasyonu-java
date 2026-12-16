# UYB207 – Dosya Sistemi Simülasyonu

Java ve Swing ile hazırlanan bu uygulama, bir dosyaya ait disk bloklarının FAT (dosya ayırma tablosu) ile nasıl bağlandığını gösterir. Sanal disk 4 KiB boyutunda 24 bloktan oluşur. Toplam kapasite 96 KiB'dir.

![Dosya Sistemi Simülasyonu](ekran.png)

## Çalıştırma

Java kurulu bir bilgisayarda klasörü açıp **DosyaSistemi.jar** dosyasına çift tıklayın. Windows'ta pencere açılmazsa aynı klasörde terminal açıp şu komutu çalıştırın.

```shell
java -jar DosyaSistemi.jar
```

Ek kütüphane gerekmez. Uygulama JDK 21 ile test edildi. Simülasyon, dosya içeriklerini saklamaz. Dosya adı, boyut ve blok bağlantıları bellekte tutulur. Silme ve birleştirme işlemleri yalnızca sanal diski etkiler.

## İlk deneme

1. **Örneği yükle** düğmesine basın. Seçili sunum.pdf dosyasının zinciri 3 → 4 → 9 → 10 → 11 → SON şeklindedir.
2. **Blokları birleştir** düğmesine basın. Zincir 7 → 8 → 9 → 10 → 11 → SON olur. İç parçalanma yine 6 KiB'dir.
3. **Seçileni sil** ile 5 bloğu serbest bırakın. Boş alan 48 KiB'den 68 KiB'ye çıkar.
4. **Yeni dosya** düğmesine basıp deneme.txt adını ve 5 KiB boyutunu girin. Yeni dosyaya 2 blok ayrılır. Dizin satırına veya dolu bir bloğa tıklayarak ilgili dosyanın okuma sırasını görebilirsiniz.

## Rapor örneğini sıfırdan oluşturma

**Boş disk** düğmesiyle başlayın. Her satırda verilen işlemi uygulayın.

| İşlem | Dosya | Boyut | Etkilenen bloklar |
| --- | --- | ---: | --- |
| Oluştur | notlar.txt | 10 KiB | 0, 1, 2 |
| Oluştur | gecici.tmp | 8 KiB | 3, 4 |
| Oluştur | resim.jpg | 14 KiB | 5, 6, 7, 8 |
| Sil | gecici.tmp | 8 KiB | 3 ve 4 boşalır |
| Oluştur | sunum.pdf | 18 KiB | 3, 4, 9, 10, 11 |

## Kodun işleyişi

**SanalDisk.java** disk yönetimini, **DosyaSistemi.java** Swing arayüzünü, **DiskTest.java** ise testleri içerir.

- Dizin, bir dosyanın adını, boyutunu ve ilk blok numarasını saklar.
- Bir tam sayı dizisi olan `fat`, her bloğun ardından okunacak blok numarasını tutar. −2 boş bloğu, −1 dosyanın sonunu belirtir. 0 geçerli bir blok numarasıdır.
- `olustur` gereken blok sayısını hesaplar ve küçük numaradan başlayarak ilk boş blokları bağlar. Yeterli yer yoksa işlem iptal edilir.
- `oku` ilk bloktan başlar ve zinciri sonuna kadar izler. `sil` bu zincirdeki blokları boşaltır.
- `birlestir` dosyaları dizin sırasına göre ardışık bloklara yerleştirir. Dosyaların boyutu aynı kalır.

**Neden 42 KiB veri 48 KiB yer kaplıyor?** 10 KiB, 14 KiB ve 18 KiB boyutundaki dosyalara sırasıyla 12 KiB, 16 KiB ve 20 KiB ayrılır. Son bloklarda kalan 2 + 2 + 2 = 6 KiB iç parçalanmadır. Blokları yan yana taşımak son bloklardaki boşlukları ortadan kaldırmaz. Bu modelde dizin ve FAT için harcanan alan hesaba katılmaz.

## Kaynak koddan derleme ve test

JDK kuruluysa proje klasöründe şu komutları çalıştırabilirsiniz.

```shell
javac -encoding UTF-8 SanalDisk.java DosyaSistemi.java DiskTest.java
java DiskTest
java DosyaSistemi
```

Grafik penceresini açmadan örnek ekranı kaydetmek için aşağıdaki komutu kullanın.

```shell
java -jar DosyaSistemi.jar --kaydet ornek.png
```
