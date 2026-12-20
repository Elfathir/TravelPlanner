package travelplanner.view;

import travelplanner.model.AnggaranKetat;
import travelplanner.model.RencanaPerjalanan;
import travelplanner.service.AnggaranService;
import travelplanner.service.RencanaPerjalananService;

import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.Locale;

public class AnggaranPanel extends JPanel {

    // Warna tema
    private static final Color BACKGROUND = new Color(241, 245, 249);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color BORDER = new Color(203, 213, 225);

    private static final Color GREEN = new Color(5, 150, 105);
    private static final Color RED = new Color(220, 38, 38);
    private static final Color ORANGE = new Color(234, 88, 12);
    private static final Color PURPLE = new Color(124, 58, 237);

    private final RencanaPerjalananService rencanaService;
    private final AnggaranService anggaranService;

    // Dropdown ID perjalanan
    private final JComboBox<String> cmbIdPerjalanan =
            new JComboBox<>();

    // Informasi perjalanan
    private final JLabel lblNama =
            new JLabel("Belum ada perjalanan dipilih");

    private final JLabel lblDetail = new JLabel("-");

    private final JLabel lblJenis =
            new JLabel("Jenis Anggaran: -");

    // Statistik anggaran
    private final JLabel lblBatas = new JLabel("Rp0");
    private final JLabel lblTotal = new JLabel("Rp0");
    private final JLabel lblSisa = new JLabel("Rp0");
    private final JLabel lblPersen = new JLabel("0%");

    // Progress bar dan status
    private final JProgressBar progressBar =
            new JProgressBar(0, 100);

    private final JLabel lblStatus =
            new JLabel("Belum dievaluasi");

    private final JLabel lblKeterangan =
            new JLabel("Pilih ID perjalanan untuk memulai evaluasi.");

    public AnggaranPanel(RencanaPerjalananService rencanaService) {

        this.rencanaService = rencanaService;
        this.anggaranService = new AnggaranService();

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        JPanel halaman = new JPanel();
        halaman.setLayout(
                new BoxLayout(halaman, BoxLayout.Y_AXIS)
        );
        halaman.setBackground(BACKGROUND);

        halaman.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 20, 20)
        );

        // CARD PENCARIAN
        JPanel pencarianCard = buatCard();
        pencarianCard.setLayout(
                new BorderLayout(0, 12)
        );

        JLabel judulPencarian =
                buatJudul("Cari Rencana Perjalanan");

        pencarianCard.add(
                judulPencarian,
                BorderLayout.NORTH
        );

        JPanel form = new JPanel(
                new BorderLayout(12, 0)
        );
        form.setOpaque(false);

        cmbIdPerjalanan.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );
        cmbIdPerjalanan.setForeground(TEXT);
        cmbIdPerjalanan.setBackground(Color.WHITE);
        cmbIdPerjalanan.setPreferredSize(
                new Dimension(200, 38)
        );

        // Perbarui daftar ID setiap dropdown akan dibuka
        cmbIdPerjalanan.addPopupMenuListener(
                new PopupMenuListener() {

                    @Override
                    public void popupMenuWillBecomeVisible(
                            PopupMenuEvent e) {

                        muatDaftarRencana();
                    }

                    @Override
                    public void popupMenuWillBecomeInvisible(
                            PopupMenuEvent e) {
                    }

                    @Override
                    public void popupMenuCanceled(
                            PopupMenuEvent e) {
                    }
                });

        JButton btnEvaluasi =
                buatTombol("Evaluasi Anggaran");

        form.add(
                cmbIdPerjalanan,
                BorderLayout.CENTER
        );

        form.add(
                btnEvaluasi,
                BorderLayout.EAST
        );

        pencarianCard.add(
                form,
                BorderLayout.CENTER
        );

        // Isi dropdown ID perjalanan
        muatDaftarRencana();

        halaman.add(pencarianCard);
        halaman.add(Box.createVerticalStrut(15));

        // INFORMASI PERJALANAN
        JPanel infoCard = buatCard();

        infoCard.setLayout(
                new BoxLayout(infoCard, BoxLayout.Y_AXIS)
        );

        lblNama.setFont(
                new Font("SansSerif", Font.BOLD, 21)
        );
        lblNama.setForeground(TEXT);

        lblDetail.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        lblDetail.setForeground(MUTED);

        lblJenis.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );
        lblJenis.setForeground(PRIMARY);

        infoCard.add(lblNama);
        infoCard.add(Box.createVerticalStrut(7));
        infoCard.add(lblDetail);
        infoCard.add(Box.createVerticalStrut(10));
        infoCard.add(lblJenis);

        halaman.add(infoCard);
        halaman.add(Box.createVerticalStrut(15));

        // CARD STATISTIK
        JPanel statistik = new JPanel(
                new GridLayout(2, 2, 15, 15)
        );

        statistik.setOpaque(false);
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);

        statistik.add(buatCardStatistik(
                "BATAS ANGGARAN",
                lblBatas,
                PRIMARY
        ));

        statistik.add(buatCardStatistik(
                "TOTAL PENGELUARAN",
                lblTotal,
                ORANGE
        ));

        statistik.add(buatCardStatistik(
                "SISA ANGGARAN",
                lblSisa,
                GREEN
        ));

        statistik.add(buatCardStatistik(
                "PENGGUNAAN ANGGARAN",
                lblPersen,
                PURPLE
        ));

        halaman.add(statistik);
        halaman.add(Box.createVerticalStrut(15));

        // PROGRESS BAR ANGGARAN
        JPanel progressCard = buatCard();

        progressCard.setLayout(
                new BorderLayout(0, 15)
        );

        JLabel judulProgress =
                buatJudul("Penggunaan Anggaran");

        progressCard.add(
                judulProgress,
                BorderLayout.NORTH
        );

        progressBar.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        progressBar.setPreferredSize(
                new Dimension(300, 25)
        );

        progressBar.setBackground(
                new Color(226, 232, 240)
        );

        progressBar.setForeground(GREEN);
        progressBar.setBorderPainted(false);
        progressBar.setStringPainted(true);
        progressBar.setString("0%");

        progressCard.add(
                progressBar,
                BorderLayout.CENTER
        );

        JLabel infoProgress = new JLabel(
                "Persentase dihitung dari batas anggaran awal."
        );

        infoProgress.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );
        infoProgress.setForeground(MUTED);

        progressCard.add(
                infoProgress,
                BorderLayout.SOUTH
        );

        halaman.add(progressCard);
        halaman.add(Box.createVerticalStrut(15));

        // STATUS EVALUASI
        JPanel statusCard = buatCard();

        statusCard.setLayout(
                new BoxLayout(statusCard, BoxLayout.Y_AXIS)
        );

        JLabel judulStatus =
                buatJudul("Status Evaluasi");

        lblStatus.setFont(
                new Font("SansSerif", Font.BOLD, 22)
        );
        lblStatus.setForeground(MUTED);

        lblKeterangan.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        lblKeterangan.setForeground(MUTED);

        statusCard.add(judulStatus);
        statusCard.add(Box.createVerticalStrut(12));
        statusCard.add(lblStatus);
        statusCard.add(Box.createVerticalStrut(8));
        statusCard.add(lblKeterangan);

        halaman.add(statusCard);
        halaman.add(Box.createVerticalGlue());

        // SCROLL HALAMAN
        JScrollPane scrollPane = new JScrollPane(halaman);

        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(BACKGROUND);

        add(scrollPane, BorderLayout.CENTER);

        // Aksi tombol evaluasi
        btnEvaluasi.addActionListener(
                e -> evaluasiAnggaran()
        );
    }

    // MENGISI DROPDOWN ID PERJALANAN
    private void muatDaftarRencana() {

        Object pilihanSebelumnya =
                cmbIdPerjalanan.getSelectedItem();

        cmbIdPerjalanan.removeAllItems();

        for (RencanaPerjalanan rencana :
                rencanaService.getDaftarRencana()) {

            cmbIdPerjalanan.addItem(
                    rencana.getIdPerjalanan()
            );
        }

        if (pilihanSebelumnya != null) {
            cmbIdPerjalanan.setSelectedItem(
                    pilihanSebelumnya
            );
        }
    }

    // MEMBUAT CARD
    private JPanel buatCard() {

        JPanel card = new RoundedPanel(Color.WHITE);

        card.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 20, 18, 20
                )
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    // Membuat judul card
    private JLabel buatJudul(String teks) {

        JLabel label = new JLabel(teks);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        label.setForeground(TEXT);

        return label;
    }

    // Membuat card statistik
    private JPanel buatCardStatistik(
            String judul,
            JLabel nilai,
            Color warna) {

        JPanel card = buatCard();

        card.setLayout(
                new BorderLayout(0, 10)
        );

        JLabel label = new JLabel(judul);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        label.setForeground(MUTED);

        nilai.setFont(
                new Font("SansSerif", Font.BOLD, 24)
        );

        nilai.setForeground(warna);

        card.add(label, BorderLayout.NORTH);
        card.add(nilai, BorderLayout.CENTER);

        return card;
    }

    // TOMBOL MODERN
    private JButton buatTombol(String teks) {

        JButton tombol = new JButton(teks) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(getBackground());

                g2.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        12, 12
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        tombol.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        tombol.setForeground(Color.WHITE);
        tombol.setBackground(PRIMARY);

        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setContentAreaFilled(false);
        tombol.setOpaque(false);

        tombol.setPreferredSize(
                new Dimension(180, 38)
        );

        tombol.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        tombol.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                tombol.setBackground(
                        new Color(29, 78, 216)
                );
            }

            @Override
            public void mouseExited(MouseEvent e) {

                tombol.setBackground(PRIMARY);
            }
        });

        return tombol;
    }

    // FORMAT RUPIAH
    private String formatRupiah(double nilai) {

        NumberFormat format =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("id-ID")
                );

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return format.format(nilai);
    }

    // RESET HASIL
    private void resetHasil() {

        lblNama.setText("Belum ada perjalanan dipilih");
        lblDetail.setText("-");
        lblJenis.setText("Jenis Anggaran: -");

        lblBatas.setText("Rp0");
        lblTotal.setText("Rp0");
        lblSisa.setText("Rp0");
        lblPersen.setText("0%");

        lblSisa.setForeground(GREEN);

        progressBar.setValue(0);
        progressBar.setString("0%");
        progressBar.setForeground(GREEN);

        lblStatus.setText("Belum dievaluasi");
        lblStatus.setForeground(MUTED);

        lblKeterangan.setText(
                "Pilih ID perjalanan untuk memulai evaluasi."
        );
    }

    // LOGIKA EVALUASI ANGGARAN
    private void evaluasiAnggaran() {

        resetHasil();

        try {

            // Perbarui daftar ID perjalanan
            muatDaftarRencana();

            Object pilihanId =
                    cmbIdPerjalanan.getSelectedItem();

            if (pilihanId == null) {

                throw new IllegalArgumentException(
                        "Belum ada rencana perjalanan. "
                                + "Silakan tambahkan rencana perjalanan terlebih dahulu."
                );
            }

            String id = pilihanId.toString();

            RencanaPerjalanan rencana =
                    rencanaService.cariRencana(id);

            if (rencana == null) {

                throw new IllegalArgumentException(
                        "Rencana perjalanan tidak ditemukan."
                );
            }

            if (rencana.getAnggaran() == null) {

                throw new IllegalArgumentException(
                        "Rencana perjalanan belum memiliki anggaran."
                );
            }

            // Menggunakan service asli
            double batas =
                    rencana.getAnggaran().getBatasAnggaran();

            double total =
                    anggaranService.hitungTotalPengeluaran(rencana);

            double sisa =
                    anggaranService.hitungSisaAnggaran(rencana);

            boolean status =
                    anggaranService.evaluasiAnggaran(rencana);

            String jenis =
                    rencana.getAnggaran() instanceof AnggaranKetat
                            ? "Ketat"
                            : "Fleksibel";

            // Menghitung persentase penggunaan
            double persen = batas > 0
                    ? (total / batas) * 100
                    : 0;

            // Informasi perjalanan
            lblNama.setText(
                    rencana.getNamaPerjalanan()
            );

            lblDetail.setText(
                    rencana.getIdPerjalanan()
                            + "  |  "
                            + rencana.getTujuan()
            );

            lblJenis.setText(
                    "Jenis Anggaran: " + jenis
            );

            // Memperbarui statistik
            lblBatas.setText(formatRupiah(batas));
            lblTotal.setText(formatRupiah(total));
            lblSisa.setText(formatRupiah(sisa));

            String teksPersen = String.format(
                    Locale.forLanguageTag("id-ID"),
                    "%.1f%%",
                    persen
            );

            lblPersen.setText(teksPersen);

            lblSisa.setForeground(
                    sisa >= 0 ? GREEN : RED
            );

            // Progress bar maksimal 100% secara visual
            int nilaiProgress = (int) Math.round(
                    Math.max(0, Math.min(persen, 100))
            );

            progressBar.setValue(nilaiProgress);

            // Teks tetap menampilkan persentase sebenarnya
            progressBar.setString(teksPersen);

            // STATUS ANGGARAN
            if (status) {

                lblStatus.setText("Anggaran mencukupi");
                lblStatus.setForeground(GREEN);

                if (total > batas) {

                    progressBar.setForeground(ORANGE);

                    lblKeterangan.setText(
                            "Pengeluaran masih dalam toleransi anggaran."
                    );

                } else {

                    progressBar.setForeground(GREEN);

                    lblKeterangan.setText(
                            "Pengeluaran masih dalam batas anggaran."
                    );
                }

            } else {

                lblStatus.setText(
                        "Anggaran tidak mencukupi"
                );

                lblStatus.setForeground(RED);
                progressBar.setForeground(RED);

                lblKeterangan.setText(
                        "Pengeluaran melebihi batas yang diizinkan."
                );
            }

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Evaluasi Gagal",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // PANEL SUDUT MELENGKUNG
    private static class RoundedPanel extends JPanel {

        private final Color warna;

        public RoundedPanel(Color warna) {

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