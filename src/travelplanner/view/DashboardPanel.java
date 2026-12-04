
package travelplanner.view;

import travelplanner.model.*;
import travelplanner.service.AnggaranService;
import travelplanner.service.RencanaPerjalananService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

public class DashboardPanel extends JPanel {

    private static final Color BACKGROUND =
            new Color(241, 245, 249);

    private static final Color NAVY =
            new Color(20, 46, 70);

    private static final Color BLUE =
            new Color(37, 99, 235);

    private static final Color GREEN =
            new Color(5, 150, 105);

    private static final Color ORANGE =
            new Color(234, 88, 12);

    private static final Color PURPLE =
            new Color(124, 58, 237);

    private static final Color TEXT =
            new Color(30, 41, 59);

    private static final Color MUTED =
            new Color(100, 116, 139);

    private final RencanaPerjalananService rencanaService;
    private final AnggaranService anggaranService =
            new AnggaranService();

    private final JLabel lblPerjalanan = new JLabel("0");
    private final JLabel lblAgenda = new JLabel("0");
    private final JLabel lblAnggaran = new JLabel("Rp0");
    private final JLabel lblPengeluaran = new JLabel("Rp0");

    private final GrafikPanel grafikPanel = new GrafikPanel();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{
                    "ID", "Nama Perjalanan", "Tujuan",
                    "Anggaran", "Pengeluaran", "Status"
            }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public DashboardPanel(RencanaPerjalananService rencanaService) {

        this.rencanaService = rencanaService;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        JPanel halaman = new JPanel();
        halaman.setLayout(new BoxLayout(halaman, BoxLayout.Y_AXIS));
        halaman.setBackground(BACKGROUND);

        halaman.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 20, 20)
        );

        // =========================
        // BANNER SELAMAT DATANG
        // =========================

        JPanel banner = new RoundedPanel(NAVY);

        banner.setLayout(
                new BoxLayout(banner, BoxLayout.Y_AXIS)
        );

        banner.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel welcome = new JLabel(
                "Selamat Datang di TravelPlanner!"
        );

        welcome.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        welcome.setForeground(Color.WHITE);

        JLabel deskripsi = new JLabel(
                "<html>Rencanakan perjalanan, kelola agenda, "
                        + "dan pantau anggaran dalam satu aplikasi.</html>"
        );

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        deskripsi.setForeground(
                new Color(203, 213, 225)
        );

        banner.add(welcome);
        banner.add(Box.createVerticalStrut(10));
        banner.add(deskripsi);

        halaman.add(banner);
        halaman.add(Box.createVerticalStrut(18));

        // =========================
        // CARD STATISTIK
        // =========================

        JPanel statistik = new JPanel(
                new GridLayout(2, 2, 15, 15)
        );

        statistik.setOpaque(false);
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);

        statistik.add(buatStatistik(
                "TOTAL PERJALANAN",
                lblPerjalanan,
                BLUE
        ));

        statistik.add(buatStatistik(
                "TOTAL AGENDA",
                lblAgenda,
                PURPLE
        ));

        statistik.add(buatStatistik(
                "TOTAL ANGGARAN",
                lblAnggaran,
                GREEN
        ));

        statistik.add(buatStatistik(
                "TOTAL PENGELUARAN",
                lblPengeluaran,
                ORANGE
        ));

        halaman.add(statistik);
        halaman.add(Box.createVerticalStrut(18));

        // =========================
        // CARD GRAFIK
        // =========================

        JPanel grafikCard = buatCard();
        grafikCard.setLayout(new BorderLayout(0, 15));

        grafikCard.add(
                buatJudul("Grafik Anggaran Perjalanan"),
                BorderLayout.NORTH
        );

        grafikPanel.setPreferredSize(
                new Dimension(600, 250)
        );

        grafikCard.add(grafikPanel, BorderLayout.CENTER);

        JPanel legenda = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 20, 0
        ));

        legenda.setOpaque(false);

        legenda.add(buatLegenda("Anggaran", BLUE));
        legenda.add(buatLegenda("Pengeluaran", ORANGE));

        grafikCard.add(legenda, BorderLayout.SOUTH);

        halaman.add(grafikCard);
        halaman.add(Box.createVerticalStrut(18));

        // =========================
        // TABEL RINGKASAN
        // =========================

        JPanel tabelCard = buatCard();

        tabelCard.setLayout(new BorderLayout(0, 12));

        tabelCard.add(
                buatJudul("Ringkasan Perjalanan"),
                BorderLayout.NORTH
        );

        JTable tabel = new JTable(tableModel);

        tabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        tabel.setRowHeight(35);
        tabel.setShowGrid(false);
        tabel.setFillsViewportHeight(true);

        tabel.setSelectionBackground(
                new Color(219, 234, 254)
        );

        tabel.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        tabel.getTableHeader().setBackground(
                new Color(226, 232, 240)
        );

        tabel.getTableHeader().setForeground(TEXT);

        tabel.getTableHeader().setPreferredSize(
                new Dimension(0, 35)
        );

        tabel.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTabel = new JScrollPane(tabel);

        scrollTabel.setPreferredSize(
                new Dimension(600, 180)
        );

        scrollTabel.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)
                )
        );

        tabelCard.add(scrollTabel, BorderLayout.CENTER);

        halaman.add(tabelCard);

        // =========================
        // SCROLL HALAMAN
        // =========================

        JScrollPane scrollHalaman = new JScrollPane(halaman);

        scrollHalaman.setBorder(null);

        scrollHalaman.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollHalaman.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollHalaman, BorderLayout.CENTER);

        refreshData();
    }

    // =========================
    // REFRESH DATA DASHBOARD
    // =========================

    public void refreshData() {

        int jumlahPerjalanan = 0;
        int jumlahAgenda = 0;

        double totalAnggaran = 0;
        double totalPengeluaran = 0;

        tableModel.setRowCount(0);

        grafikPanel.data.clear();

        for (RencanaPerjalanan rencana :
                rencanaService.getDaftarRencana()) {

            jumlahPerjalanan++;

            double batas =
                    rencana.getAnggaran().getBatasAnggaran();

            double pengeluaran =
                    anggaranService.hitungTotalPengeluaran(rencana);

            boolean status =
                    anggaranService.evaluasiAnggaran(rencana);

            totalAnggaran += batas;
            totalPengeluaran += pengeluaran;

            for (HariPerjalanan hari : rencana.getDaftarHari()) {

                jumlahAgenda += hari.getDaftarAgenda().size();
            }

            tableModel.addRow(new Object[]{
                    rencana.getIdPerjalanan(),
                    rencana.getNamaPerjalanan(),
                    rencana.getTujuan(),
                    formatRupiah(batas),
                    formatRupiah(pengeluaran),
                    status ? "Mencukupi" : "Tidak Mencukupi"
            });

            grafikPanel.data.add(new DataGrafik(
                    rencana.getTujuan(),
                    batas,
                    pengeluaran
            ));
        }

        lblPerjalanan.setText(
                String.valueOf(jumlahPerjalanan)
        );

        lblAgenda.setText(
                String.valueOf(jumlahAgenda)
        );

        lblAnggaran.setText(
                formatRupiah(totalAnggaran)
        );

        lblPengeluaran.setText(
                formatRupiah(totalPengeluaran)
        );

        grafikPanel.repaint();
    }

    // =========================
    // MEMBUAT KOMPONEN UI
    // =========================

    private JPanel buatCard() {

        JPanel card = new RoundedPanel(Color.WHITE);

        card.setBorder(
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    private JLabel buatJudul(String teks) {

        JLabel label = new JLabel(teks);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        label.setForeground(TEXT);

        return label;
    }

    private JPanel buatStatistik(
            String judul, JLabel nilai, Color warna) {

        JPanel card = buatCard();

        card.setLayout(new BorderLayout(0, 8));

        JLabel label = new JLabel(judul);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        label.setForeground(MUTED);

        nilai.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        nilai.setForeground(warna);

        card.add(label, BorderLayout.NORTH);
        card.add(nilai, BorderLayout.CENTER);

        return card;
    }

    private JPanel buatLegenda(String teks, Color warna) {

        JPanel panel = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 6, 0
        ));

        panel.setOpaque(false);

        JPanel kotak = new JPanel();

        kotak.setBackground(warna);
        kotak.setPreferredSize(new Dimension(12, 12));

        JLabel label = new JLabel(teks);
        label.setForeground(MUTED);

        panel.add(kotak);
        panel.add(label);

        return panel;
    }

    private String formatRupiah(double nilai) {

        NumberFormat format =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("id-ID")
                );

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return format.format(nilai);
    }

    // =========================
    // DATA GRAFIK
    // =========================

    private static class DataGrafik {

        String nama;
        double anggaran;
        double pengeluaran;

        DataGrafik(
                String nama,
                double anggaran,
                double pengeluaran) {

            this.nama = nama;
            this.anggaran = anggaran;
            this.pengeluaran = pengeluaran;
        }
    }

    // =========================
    // GRAFIK BATANG
    // =========================

    private class GrafikPanel extends JPanel {

        private final List<DataGrafik> data =
                new ArrayList<>();

        GrafikPanel() {
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int lebar = getWidth();
            int tinggi = getHeight();

            if (data.isEmpty()) {

                String pesan = "Belum ada data perjalanan";

                g2.setFont(
                        new Font("SansSerif", Font.PLAIN, 14)
                );

                g2.setColor(MUTED);

                FontMetrics fm = g2.getFontMetrics();

                g2.drawString(
                        pesan,
                        (lebar - fm.stringWidth(pesan)) / 2,
                        tinggi / 2
                );

                g2.dispose();
                return;
            }

            int kiri = 85;
            int kanan = 20;
            int atas = 20;
            int bawah = 45;

            int tinggiGrafik = tinggi - atas - bawah;
            int lebarGrafik = lebar - kiri - kanan;

            if (tinggiGrafik <= 0 || lebarGrafik <= 0) {
                g2.dispose();
                return;
            }

            double maksimum = 1;

            for (DataGrafik d : data) {

                maksimum = Math.max(
                        maksimum,
                        Math.max(d.anggaran, d.pengeluaran)
                );
            }

            maksimum *= 1.15;

            g2.setFont(
                    new Font("SansSerif", Font.PLAIN, 10)
            );

            // Garis bantu grafik
            for (int i = 0; i <= 4; i++) {

                int y = atas + tinggiGrafik
                        - i * tinggiGrafik / 4;

                g2.setColor(new Color(226, 232, 240));

                g2.drawLine(kiri, y, lebar - kanan, y);

                g2.setColor(MUTED);

                String nilai = formatRupiah(
                        maksimum * i / 4
                );

                g2.drawString(nilai, 5, y + 4);
            }

            int jumlahTampil = Math.min(data.size(), 6);

            int jarak = lebarGrafik / jumlahTampil;

            int lebarBatang = Math.max(
                    1, Math.min(35, (jarak - 12) / 3)
            );

            int dasar = atas + tinggiGrafik;

            // Menggambar batang
            for (int i = 0; i < jumlahTampil; i++) {

                DataGrafik d = data.get(i);

                int x = kiri + i * jarak + jarak / 2;

                int tinggiAnggaran = (int)
                        (d.anggaran / maksimum * tinggiGrafik);

                int tinggiPengeluaran = (int)
                        (d.pengeluaran / maksimum * tinggiGrafik);

                g2.setColor(BLUE);

                g2.fillRoundRect(
                        x - lebarBatang - 2,
                        dasar - tinggiAnggaran,
                        lebarBatang,
                        tinggiAnggaran,
                        6, 6
                );

                g2.setColor(ORANGE);

                g2.fillRoundRect(
                        x + 2,
                        dasar - tinggiPengeluaran,
                        lebarBatang,
                        tinggiPengeluaran,
                        6, 6
                );

                g2.setColor(TEXT);

                String nama = d.nama;

                FontMetrics fm = g2.getFontMetrics();

                if (fm.stringWidth(nama) > jarak - 8) {

                    while (nama.length() > 1
                            && fm.stringWidth(nama + "...")
                            > jarak - 8) {

                        nama = nama.substring(
                                0, nama.length() - 1
                        );
                    }

                    nama += "...";
                }

                g2.drawString(
                        nama,
                        x - fm.stringWidth(nama) / 2,
                        dasar + 20
                );
            }

            if (data.size() > jumlahTampil) {

                g2.setColor(MUTED);

                g2.drawString(
                        "Menampilkan 6 dari "
                                + data.size() + " perjalanan",
                        kiri,
                        tinggi - 5
                );
            }

            g2.dispose();
        }
    }

    // =========================
    // PANEL SUDUT MELENGKUNG
    // =========================

    private static class RoundedPanel extends JPanel {

        private final Color warna;

        RoundedPanel(Color warna) {

            this.warna = warna;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(warna);

            g2.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    18, 18
            );

            g2.dispose();
        }
    }
}
