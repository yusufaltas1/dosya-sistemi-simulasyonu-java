import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Kullanıcı arayüzü. Bloklarla ilgili işlemler SanalDisk sınıfındadır.
public class DosyaSistemi extends JPanel {
    private static final Color LACIVERT = new Color(0x102944);
    private static final Color MAVI = new Color(0x265BC9);
    private static final Color ACIK = new Color(0xEFF4FA);
    private static final Color GRI = new Color(0x475F79);
    private static final Color NANE = new Color(0x7EE6D2);
    private static final Color[] RENK = {MAVI, new Color(0x7742B7), new Color(0x007B71),
        new Color(0xAD521B), new Color(0xA83260), new Color(0x375B88)};

    private SanalDisk disk = SanalDisk.ornek();
    private int secili = 2;
    private final JPanel bloklar = panel(new GridLayout(4, 6, 9, 9), Color.WHITE);
    private final JPanel liste = panel(null, Color.WHITE);
    private final JScrollPane kaydir = new JScrollPane(liste);
    private final JPanel ozet = panel(new BorderLayout(10, 0), LACIVERT);
    private final JButton silDugmesi = dugme("Seçileni sil", Color.WHITE, new Color(0xAD3544));
    private String mesaj = "";

    private static JPanel panel(LayoutManager duzen, Color renk) {
        JPanel p = new JPanel(duzen);
        p.setBackground(renk);
        return p;
    }

    private static JLabel yazi(String metin, int boy, Color renk) {
        JLabel etiket = new JLabel(metin);
        etiket.setForeground(renk);
        etiket.setFont(new Font("SansSerif", Font.BOLD, boy));
        return etiket;
    }

    private static JButton dugme(String metin, Color zemin, Color renk) {
        JButton b = new JButton(metin);
        b.setForeground(renk);
        b.setBackground(zemin);
        b.setFont(new Font("SansSerif", Font.BOLD, 18));
        b.setBorder(new EmptyBorder(12, 11, 12, 11));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public DosyaSistemi() {
        setLayout(new BorderLayout());
        setBackground(ACIK);
        setPreferredSize(new Dimension(1160, 630));

        JPanel baslik = panel(new BorderLayout(), LACIVERT);
        baslik.setBorder(new EmptyBorder(18, 26, 18, 26));
        baslik.add(yazi("Dosya Sistemi Simülasyonu", 28, Color.WHITE), BorderLayout.WEST);
        baslik.add(yazi("UYB207   /   İşletim Sistemleri", 18, NANE), BorderLayout.EAST);
        add(baslik, BorderLayout.NORTH);

        JPanel govde = panel(new BorderLayout(0, 16), ACIK);
        govde.setBorder(new EmptyBorder(18, 22, 20, 22));
        add(govde, BorderLayout.CENTER);
        JPanel menu = panel(new GridLayout(1, 5, 12, 0), ACIK);
        JButton yeni = dugme("+  Yeni dosya", MAVI, Color.WHITE);
        JButton birlestir = dugme("Blokları birleştir", Color.WHITE, LACIVERT);
        JButton ornek = dugme("Örneği yükle", Color.WHITE, LACIVERT);
        JButton bos = dugme("Boş disk", Color.WHITE, LACIVERT);
        yeni.addActionListener(e -> yeniDosya());
        silDugmesi.addActionListener(e -> sil());
        birlestir.addActionListener(e -> {
            disk.birlestir();
            mesaj = "Bloklar birleştirildi.";
            yenile();
        });
        ornek.addActionListener(e -> {
            disk = SanalDisk.ornek();
            sec(2);
        });
        bos.addActionListener(e -> {
            disk = new SanalDisk();
            secili = -1;
            mesaj = "Sanal disk boş.";
            yenile();
        });
        menu.add(yeni);
        menu.add(silDugmesi);
        menu.add(birlestir);
        menu.add(ornek);
        menu.add(bos);
        govde.add(menu, BorderLayout.NORTH);

        JPanel orta = panel(new GridLayout(1, 2, 16, 0), ACIK);
        JPanel sol = panel(new BorderLayout(0, 18), Color.WHITE);
        sol.setBorder(new EmptyBorder(18, 18, 18, 18));
        JPanel bilgi = panel(new BorderLayout(), Color.WHITE);
        bilgi.add(yazi("Disk haritası", 23, LACIVERT), BorderLayout.WEST);
        bilgi.add(yazi("24 blok × 4 KiB  ", 18, GRI), BorderLayout.EAST);
        sol.add(bilgi, BorderLayout.NORTH);
        sol.add(bloklar, BorderLayout.CENTER);
        orta.add(sol);

        JPanel sag = panel(new BorderLayout(0, 10), Color.WHITE);
        sag.setBorder(new EmptyBorder(18, 16, 14, 16));
        JPanel ust = panel(new BorderLayout(0, 17), Color.WHITE);
        ust.add(yazi("Dosyalar", 23, LACIVERT), BorderLayout.NORTH);
        ust.add(satir("Dosya adı", "Boyut", "Ayrılan", -1), BorderLayout.CENTER);
        sag.add(ust, BorderLayout.NORTH);
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        kaydir.setBorder(null);
        kaydir.getViewport().setBackground(Color.WHITE);
        kaydir.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        kaydir.getVerticalScrollBar().setUnitIncrement(52);
        sag.add(kaydir, BorderLayout.CENTER);
        orta.add(sag);
        govde.add(orta, BorderLayout.CENTER);
        ozet.setPreferredSize(new Dimension(1, 112));
        ozet.setBorder(new EmptyBorder(12, 18, 12, 18));
        govde.add(ozet, BorderLayout.SOUTH);
        yenile();
    }

    private JPanel satir(String ad, String boyut, String alan, int i) {
        boolean baslik = i == -1;
        Color arka = !baslik && secili == i ? new Color(0xE6EFFD) : Color.WHITE;
        Color renk = baslik ? GRI : RENK[i % RENK.length];
        JPanel satir = panel(new BorderLayout(), arka);
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        satir.setPreferredSize(new Dimension(400, baslik ? 30 : 56));
        satir.setBorder(new EmptyBorder(0, 9, 0, 8));
        JLabel isim = yazi(ad, ad.length() > 14 ? 15 : 18, renk);
        satir.add(isim, BorderLayout.CENTER);
        JPanel sayilar = panel(new GridLayout(1, 2, 6, 0), arka);
        sayilar.setPreferredSize(new Dimension(211, 30));
        sayilar.add(yazi(boyut, 17, baslik ? GRI : LACIVERT));
        sayilar.add(yazi(alan, 17, baslik ? GRI : LACIVERT));
        satir.add(sayilar, BorderLayout.EAST);
        if (!baslik) {
            satir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            satir.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) { sec(i); }
            });
        }
        return satir;
    }

    private void yeniDosya() {
        JTextField ad = new JTextField(16);
        JSpinner boyut = new JSpinner(new SpinnerNumberModel(8, 1, 96, 1));
        Object[] alanlar = {"Dosya adı (en çok 18 karakter)", ad, "Boyut (KiB)", boyut};
        while (JOptionPane.showConfirmDialog(this, alanlar, "Yeni dosya",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                boyut.commitEdit();
                disk.olustur(ad.getText(), (Integer) boyut.getValue());
                sec(disk.dosyaSayisi() - 1);
                return;
            } catch (java.text.ParseException ex) {
                JOptionPane.showMessageDialog(this, "1 ile 96 arasında bir tam sayı girin.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void sec(int i) {
        secili = i;
        mesaj = "";
        yenile();
        SwingUtilities.invokeLater(() -> {
            if (secili >= 0 && secili < liste.getComponentCount())
                liste.scrollRectToVisible(liste.getComponent(secili).getBounds());
        });
    }

    private void sil() {
        if (secili < 0) return;
        int adet = disk.oku(secili).size();
        disk.sil(secili);
        secili = -1;
        mesaj = adet + " blok serbest kaldı.";
        yenile();
    }

    private void yenile() {
        silDugmesi.setEnabled(secili >= 0);
        liste.removeAll();
        bloklar.removeAll();
        int[] sahip = new int[SanalDisk.BLOK_SAYISI];
        java.util.Arrays.fill(sahip, -1);
        for (int i = 0; i < disk.dosyaSayisi(); i++) {
            SanalDisk.Dosya d = disk.dosya(i);
            java.util.List<Integer> yol = disk.oku(i);
            for (int b : yol) sahip[b] = i;
            liste.add(satir(d.ad, d.boyut + " KiB", yol.size() * SanalDisk.BLOK_BOYUTU + " KiB", i));
        }
        if (disk.dosyaSayisi() == 0) liste.add(yazi("  Henüz dosya yok.", 17, GRI));
        for (int i = 0; i < sahip.length; i++) {
            int sira = sahip[i];
            boolean bos = sira == -1;
            JButton kutu = dugme(String.valueOf(i), bos ? ACIK : RENK[sira % RENK.length],
                                  bos ? GRI : Color.WHITE);
            kutu.setFont(new Font("SansSerif", Font.BOLD, 21));
            if (!bos) {
                kutu.addActionListener(e -> sec(sira));
                kutu.setToolTipText(disk.dosya(sira).ad);
                if (sira == secili)
                    kutu.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(LACIVERT, 2),
                        BorderFactory.createLineBorder(Color.WHITE, 2)));
            } else kutu.setCursor(Cursor.getDefaultCursor());
            bloklar.add(kutu);
        }
        ozetGoster();
        revalidate();
        repaint();
    }

    private void ozetGoster() {
        ozet.removeAll();
        JPanel sol = panel(new GridLayout(0, 1), LACIVERT);
        if (secili >= 0) {
            String ad = disk.dosya(secili).ad;
            sol.add(yazi(ad + "   /   FAT zinciri", 18, NANE));
            java.util.List<Integer> zincir = disk.oku(secili);
            String satir = "";
            for (int i = 0; i < zincir.size(); i++) {
                if (i == 12) {
                    sol.add(yazi(satir, 15, Color.WHITE));
                    satir = "";
                }
                satir += zincir.get(i) + " → ";
            }
            sol.add(yazi(satir + "SON", zincir.size() > 9 ? 15 : 21, Color.WHITE));
        } else {
            sol.add(yazi(mesaj, 19, NANE));
            sol.add(yazi("Yeni dosya ekleyin veya bir dosya seçin.", 16, Color.WHITE));
        }
        ozet.add(sol, BorderLayout.CENTER);
        JPanel sag = panel(new GridLayout(2, 4), LACIVERT);
        sag.setPreferredSize(new Dimension(548, 86));
        String[] adlar = {"Veri", "Ayrılan", "Boş", "İç parçalanma"};
        int[] degerler = {disk.veriBoyutu(), disk.ayrilanAlan(), disk.bosAlan(), disk.icParcalanma()};
        for (String ad : adlar) {
            JLabel l = yazi(ad, 16, new Color(0xBDD3F1));
            l.setHorizontalAlignment(SwingConstants.CENTER);
            sag.add(l);
        }
        for (int n : degerler) {
            JLabel l = yazi(n + " KiB", 21, Color.WHITE);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            sag.add(l);
        }
        ozet.add(sag, BorderLayout.EAST);
    }

    // Rapor için aynı Swing panelini pencere açmadan PNG olarak kaydet.
    private static void yerlestir(Container c) {
        c.doLayout();
        for (Component alt : c.getComponents())
            if (alt instanceof Container) yerlestir((Container) alt);
    }

    void kaydet(String yol) throws IOException {
        setSize(getPreferredSize());
        yerlestir(this);
        BufferedImage resim = new BufferedImage(getWidth()*2, getHeight()*2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resim.createGraphics();
        g.scale(2, 2);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        printAll(g);
        g.dispose();
        ImageIO.write(resim, "png", new File(yol));
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DosyaSistemi ekran = new DosyaSistemi();
            if (args.length == 2 && args[0].equals("--kaydet")) {
                try { ekran.kaydet(args[1]); }
                catch (IOException hata) { throw new IllegalStateException(hata); }
                return;
            }
            JFrame pencere = new JFrame("UYB207 – Dosya Sistemi");
            pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            pencere.setContentPane(ekran);
            pencere.pack();
            pencere.setMinimumSize(new Dimension(1080, 600));
            pencere.setLocationRelativeTo(null);
            pencere.setVisible(true);
        });
    }
}
