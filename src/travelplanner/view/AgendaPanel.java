
package travelplanner.view;

import travelplanner.model.*;
import travelplanner.service.AgendaService;
import travelplanner.service.RencanaPerjalananService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.text.NumberFormat;
import java.util.Locale;

public class AgendaPanel extends JPanel {

    // Warna tema
    private static final Color BACKGROUND = new Color(241, 245, 249);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color BORDER = new Color(203, 213, 225);
    private static final Color GREEN = new Color(5, 150, 105);

    private final RencanaPerjalananService rencanaService;
    private final AgendaService agendaService = new AgendaService();

    private final JTextField txtIdPerjalanan = new JTextField();
    private final JTextField txtIdAgenda = new JTextField();
    private final JTextField txtJudul = new JTextField();
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtKategori = new JTextField();
    private final JTextField txtBiaya = new JTextField();
    private final JTextField txtJumlah = new JTextField();
    private final JTextField txtTambahan = new JTextField("0");

    private final JComboBox<String> cmbJenis =
            new JComboBox<>(new String[]{
                    "Transportasi", "Akomodasi/Kegiatan"
            });

    private final JLabel lblTotalAgenda = new JLabel("0");
    private final JLabel lblTotalBiaya = new JLabel("Rp0");

    private double totalBiaya = 0;

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{
                    "ID Perjalanan", "ID Agenda", "Judul",
                    "Tanggal", "Jenis", "Total Biaya"
            }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public AgendaPanel(RencanaPerjalananService rencanaService) {

        this.rencanaService = rencanaService;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        JPanel halaman = new JPanel(new BorderLayout(0, 15));
        halaman.setBackground(BACKGROUND);
        halaman.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 20, 20)
        );

        // =========================
        // BAGIAN ATAS
        // =========================

        JPanel bagianAtas = new JPanel();
        bagianAtas.setOpaque(false);
        bagianAtas.setLayout(
                new BoxLayout(bagianAtas, BoxLayout.Y_AXIS)
        );

        // Statistik
        JPanel statistik = new JPanel(new GridLayout(1, 2, 15, 0));
        statistik.setOpaque(false);
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);

        statistik.add(buatCardStatistik(
                "TOTAL AGENDA",
                lblTotalAgenda,
                PRIMARY
        ));

        statistik.add(buatCardStatistik(
                "TOTAL BIAYA",
                lblTotalBiaya,
                GREEN
        ));

        bagianAtas.add(statistik);
        bagianAtas.add(Box.createVerticalStrut(15));

        // =========================
        // CARD FORM
        // =========================

        JPanel formCard = new RoundedPanel(Color.WHITE);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        formCard.setBorder(
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );

        JLabel judulForm = new JLabel("Tambah Agenda Baru");
        judulForm.setFont(new Font("SansSerif", Font.BOLD, 17));
        judulForm.setForeground(TEXT);

        formCard.add(judulForm, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 15, 10));
        form.setOpaque(false);

        // Styling semua input
        JTextField[] inputs = {
                txtIdPerjalanan,
                txtIdAgenda,
                txtJudul,
                txtTanggal,
                txtKategori,
                txtBiaya,
                txtJumlah,
                txtTambahan
        };

        for (JTextField input : inputs) {
            styleInput(input);
        }

        cmbJenis.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbJenis.setBackground(Color.WHITE);
        cmbJenis.setForeground(TEXT);
        cmbJenis.setPreferredSize(new Dimension(150, 32));

        txtTanggal.setToolTipText("Contoh: 2026-12-18");
        txtBiaya.setToolTipText("Masukkan angka tanpa Rp atau titik");
        txtJumlah.setToolTipText("Jumlah tiket, malam, atau orang");

        form.add(buatField("ID Perjalanan", txtIdPerjalanan));
        form.add(buatField("ID Agenda", txtIdAgenda));

        form.add(buatField("Judul Agenda", txtJudul));
        form.add(buatField("Tanggal (YYYY-MM-DD)", txtTanggal));

        form.add(buatField("Jenis Agenda", cmbJenis));
        form.add(buatField("Kategori / Jenis Transportasi", txtKategori));

        form.add(buatField("Biaya Dasar (Rp)", txtBiaya));
        form.add(buatField("Jumlah Tiket / Malam / Orang", txtJumlah));

        form.add(buatField("Biaya Tambahan (Rp)", txtTambahan));

        JButton btnTambah = buatTombol("+ Tambah Agenda");

        JPanel panelTombol = new JPanel(new BorderLayout());
        panelTombol.setOpaque(false);
        panelTombol.setBorder(
                BorderFactory.createEmptyBorder(19, 0, 0, 0)
        );

        panelTombol.add(btnTambah, BorderLayout.CENTER);

        form.add(panelTombol);

        formCard.add(form, BorderLayout.CENTER);

        bagianAtas.add(formCard);

        halaman.add(bagianAtas, BorderLayout.NORTH);

        // =========================
        // CARD TABEL
        // =========================

        JPanel tabelCard = new RoundedPanel(Color.WHITE);
        tabelCard.setLayout(new BorderLayout(0, 12));

        tabelCard.setBorder(
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );

        tabelCard.setPreferredSize(new Dimension(700, 220));

        JLabel judulTabel = new JLabel("Daftar Agenda Perjalanan");
        judulTabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        judulTabel.setForeground(TEXT);

        tabelCard.add(judulTabel, BorderLayout.NORTH);

        JTable tabel = new JTable(tableModel);

        tabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabel.setForeground(TEXT);
        tabel.setRowHeight(35);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setSelectionBackground(new Color(219, 234, 254));
        tabel.setSelectionForeground(TEXT);
        tabel.setFillsViewportHeight(true);

        tabel.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        tabel.getTableHeader().setBackground(
                new Color(226, 232, 240)
        );

        tabel.getTableHeader().setForeground(TEXT);
        tabel.getTableHeader().setPreferredSize(
                new Dimension(0, 36)
        );

        tabel.getTableHeader().setReorderingAllowed(false);

        // Warna baris tabel bergantian
        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table, Object value,
                            boolean isSelected, boolean hasFocus,
                            int row, int column) {

                        Component c = super.getTableCellRendererComponent(
                                table, value, isSelected,
                                hasFocus, row, column
                        );

                        if (!isSelected) {
                            c.setBackground(
                                    row % 2 == 0
                                            ? Color.WHITE
                                            : new Color(248, 250, 252)
                            );
                        }

                        setBorder(
                                BorderFactory.createEmptyBorder(0, 8, 0, 8)
                        );

                        setHorizontalAlignment(
                                column == 5
                                        ? SwingConstants.RIGHT
                                        : SwingConstants.LEFT
                        );

                        return c;
                    }
                };

        tabel.setDefaultRenderer(Object.class, renderer);

        tabel.getColumnModel().getColumn(0).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(160);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(145);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(120);

        JScrollPane scrollTabel = new JScrollPane(tabel);

        scrollTabel.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)
                )
        );

        scrollTabel.getViewport().setBackground(Color.WHITE);

        tabelCard.add(scrollTabel, BorderLayout.CENTER);

        halaman.add(tabelCard, BorderLayout.CENTER);

        // Scroll halaman agar form tidak terpotong
        JScrollPane scrollHalaman = new JScrollPane(halaman);

        scrollHalaman.setBorder(null);

        scrollHalaman.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollHalaman.getVerticalScrollBar().setUnitIncrement(16);

        scrollHalaman.getViewport().setBackground(BACKGROUND);

        add(scrollHalaman, BorderLayout.CENTER);

        // =========================
        // AKSI KOMPONEN
        // =========================

        txtTambahan.setEnabled(false);
        txtTambahan.setBackground(new Color(226, 232, 240));

        cmbJenis.addActionListener(e -> {

            boolean akomodasi =
                    "Akomodasi/Kegiatan".equals(
                            cmbJenis.getSelectedItem()
                    );

            txtTambahan.setEnabled(akomodasi);

            txtTambahan.setBackground(
                    akomodasi
                            ? Color.WHITE
                            : new Color(226, 232, 240)
            );

            if (!akomodasi) {
                txtTambahan.setText("0");
            }
        });

        btnTambah.addActionListener(e -> tambahAgenda());
    }

    // Membuat card statistik
    private JPanel buatCardStatistik(
            String judul, JLabel nilai, Color warna) {

        JPanel card = new RoundedPanel(Color.WHITE);
        card.setLayout(new BorderLayout(0, 5));

        card.setBorder(
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        );

        JLabel label = new JLabel(judul);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(MUTED);

        nilai.setFont(new Font("SansSerif", Font.BOLD, 24));
        nilai.setForeground(warna);

        card.add(label, BorderLayout.NORTH);
        card.add(nilai, BorderLayout.CENTER);

        return card;
    }

    // Membuat label dan input
    private JPanel buatField(String judul, JComponent input) {

        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);

        JLabel label = new JLabel(judul);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT);

        panel.add(label, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);

        return panel;
    }

    // Styling input
    private void styleInput(JTextField input) {

        input.setFont(new Font("SansSerif", Font.PLAIN, 13));
        input.setForeground(TEXT);
        input.setBackground(Color.WHITE);
        input.setPreferredSize(new Dimension(150, 32));

        input.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                )
        );
    }

    // Tombol modern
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

        tombol.setFont(new Font("SansSerif", Font.BOLD, 13));
        tombol.setForeground(Color.WHITE);
        tombol.setBackground(PRIMARY);

        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setContentAreaFilled(false);
        tombol.setOpaque(false);

        tombol.setPreferredSize(new Dimension(150, 36));

        tombol.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        tombol.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                tombol.setBackground(new Color(29, 78, 216));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tombol.setBackground(PRIMARY);
            }
        });

        return tombol;
    }

    // Format rupiah
    private String formatRupiah(double nilai) {

        NumberFormat format =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("id-ID")
                );

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return format.format(nilai);
    }

    // Memperbarui statistik
    private void updateStatistik() {

        lblTotalAgenda.setText(
                String.valueOf(tableModel.getRowCount())
        );

        lblTotalBiaya.setText(
                formatRupiah(totalBiaya)
        );
    }

    // =========================
    // LOGIKA TAMBAH AGENDA
    // =========================

    private void tambahAgenda() {

        try {

            String idPerjalanan =
                    txtIdPerjalanan.getText().trim();

            RencanaPerjalanan rencana =
                    rencanaService.cariRencana(idPerjalanan);

            if (rencana == null) {
                throw new IllegalArgumentException(
                        "Rencana perjalanan tidak ditemukan."
                );
            }

            String idAgenda = txtIdAgenda.getText().trim();
            String judul = txtJudul.getText().trim();
            String kategori = txtKategori.getText().trim();

            if (idAgenda.isEmpty()
                    || judul.isEmpty()
                    || kategori.isEmpty()
                    || txtTanggal.getText().trim().isEmpty()
                    || txtBiaya.getText().trim().isEmpty()
                    || txtJumlah.getText().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Semua kolom wajib diisi."
                );
            }

            LocalDate tanggal = LocalDate.parse(
                    txtTanggal.getText().trim()
            );

            double biaya = Double.parseDouble(
                    txtBiaya.getText().trim()
            );

            int jumlah = Integer.parseInt(
                    txtJumlah.getText().trim()
            );

            if (!Double.isFinite(biaya) || biaya < 0) {
                throw new IllegalArgumentException(
                        "Biaya dasar tidak valid."
                );
            }

            if (jumlah <= 0) {
                throw new IllegalArgumentException(
                        "Jumlah harus lebih dari 0."
                );
            }

            String jenis =
                    (String) cmbJenis.getSelectedItem();

            ItemAgenda agenda;

            if ("Transportasi".equals(jenis)) {

                agenda = new Transportasi(
                        idAgenda,
                        judul,
                        tanggal,
                        biaya,
                        kategori,
                        jumlah
                );

            } else {

                double tambahan = Double.parseDouble(
                        txtTambahan.getText().trim()
                );

                if (!Double.isFinite(tambahan) || tambahan < 0) {
                    throw new IllegalArgumentException(
                            "Biaya tambahan tidak valid."
                    );
                }

                agenda = new AkomodasiKegiatan(
                        idAgenda,
                        judul,
                        tanggal,
                        biaya,
                        kategori,
                        jumlah,
                        tambahan
                );
            }

            double biayaTotalAgenda = agenda.hitungBiayaTotal();

            if (!Double.isFinite(biayaTotalAgenda)) {
                throw new IllegalArgumentException(
                        "Total biaya tidak valid."
                );
            }

            HariPerjalanan hari = null;

            // Memeriksa ID agenda duplikat
            for (HariPerjalanan h : rencana.getDaftarHari()) {

                for (ItemAgenda a : h.getDaftarAgenda()) {

                    if (a.getIdAgenda().equals(idAgenda)) {

                        throw new IllegalArgumentException(
                                "ID agenda sudah digunakan."
                        );
                    }
                }

                if (h.getTanggal().equals(tanggal)) {
                    hari = h;
                }
            }

            // Menambahkan agenda ke hari perjalanan
            if (hari == null) {

                hari = new HariPerjalanan(tanggal, "");

                agendaService.tambahAgenda(hari, agenda);

                rencana.tambahHari(hari);

            } else {

                agendaService.tambahAgenda(hari, agenda);
            }

            // Menambahkan data ke tabel
            tableModel.addRow(new Object[]{
                    idPerjalanan,
                    idAgenda,
                    judul,
                    tanggal,
                    jenis,
                    formatRupiah(biayaTotalAgenda)
            });

            totalBiaya += biayaTotalAgenda;

            updateStatistik();

            JOptionPane.showMessageDialog(
                    this,
                    "Agenda berhasil ditambahkan!",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Reset form
            txtIdAgenda.setText("");
            txtJudul.setText("");
            txtKategori.setText("");
            txtBiaya.setText("");
            txtJumlah.setText("");
            txtTambahan.setText("0");

            txtIdAgenda.requestFocus();

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal harus YYYY-MM-DD.",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Biaya dan jumlah harus berupa angka.",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // Panel dengan sudut melengkung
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
