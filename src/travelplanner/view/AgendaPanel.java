package travelplanner.view;

import travelplanner.model.*;
import travelplanner.service.AgendaService;
import travelplanner.service.RencanaPerjalananService;
import travelplanner.exporter.AgendaExporter;

import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.text.NumberFormat;
import java.util.Date;
import java.util.Locale;
import java.io.File;
import java.io.IOException;

public class AgendaPanel extends JPanel {

    private static final Color BACKGROUND = new Color(241, 245, 249);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color BORDER = new Color(203, 213, 225);
    private static final Color GREEN = new Color(5, 150, 105);
    private static final Color RED = new Color(220, 38, 38);

    private final RencanaPerjalananService rencanaService;
    private final AgendaService agendaService = new AgendaService();
    private final AgendaExporter agendaExporter = new AgendaExporter();

    private final JComboBox<String> cmbIdPerjalanan = new JComboBox<>();
    private final JLabel lblIdAgenda = new JLabel("AG001");

    private final JTextField txtJudul = new JTextField();
    private final JDateChooser dateChooser = new JDateChooser();
    private final JComboBox<String> cmbKategori = new JComboBox<>();
    private final JTextField txtBiaya = new JTextField();
    private final JTextField txtJumlah = new JTextField();
    private final JTextField txtTambahan = new JTextField("0");

    private final JComboBox<String> cmbJenis =
            new JComboBox<>(new String[]{
                    "Transportasi", "Akomodasi/Kegiatan"
            });

    private final JLabel lblTotalAgenda = new JLabel("0");
    private final JLabel lblTotalBiaya = new JLabel("Rp0");
    private final JLabel lblJudulForm =
            new JLabel("Tambah Agenda Baru");

    private final JButton btnSimpan =
            buatTombol("+ Tambah Agenda");

    private JTable tabel;

    private String idAgendaDiedit = null;
    private String idPerjalananDiedit = null;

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

        JPanel bagianAtas = new JPanel();
        bagianAtas.setOpaque(false);
        bagianAtas.setLayout(
                new BoxLayout(bagianAtas, BoxLayout.Y_AXIS)
        );

        JPanel statistik = new JPanel(new GridLayout(1, 2, 15, 0));
        statistik.setOpaque(false);
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);

        statistik.add(buatCardStatistik(
                "TOTAL AGENDA", lblTotalAgenda, PRIMARY
        ));

        statistik.add(buatCardStatistik(
                "TOTAL BIAYA", lblTotalBiaya, GREEN
        ));

        bagianAtas.add(statistik);
        bagianAtas.add(Box.createVerticalStrut(15));

        JPanel formCard = new RoundedPanel(Color.WHITE);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        formCard.setBorder(
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );

        lblJudulForm.setFont(
                new Font("SansSerif", Font.BOLD, 19)
        );
        lblJudulForm.setForeground(TEXT);
        lblJudulForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel headerForm = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );
        headerForm.setOpaque(false);
        headerForm.add(lblJudulForm);

        formCard.add(headerForm, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 15, 10));
        form.setOpaque(false);

        JTextField[] inputs = {
                txtJudul, txtBiaya, txtJumlah, txtTambahan
        };

        for (JTextField input : inputs) {
            styleInput(input);
        }

        cmbIdPerjalanan.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        cmbIdPerjalanan.setBackground(Color.WHITE);
        cmbIdPerjalanan.setForeground(TEXT);
        cmbIdPerjalanan.setPreferredSize(new Dimension(150, 32));

        styleLabelIdAgenda();

        cmbJenis.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        cmbJenis.setBackground(Color.WHITE);
        cmbJenis.setForeground(TEXT);
        cmbJenis.setPreferredSize(new Dimension(150, 32));

        cmbKategori.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        cmbKategori.setBackground(Color.WHITE);
        cmbKategori.setForeground(TEXT);
        cmbKategori.setPreferredSize(new Dimension(150, 32));

        dateChooser.setDateFormatString("yyyy-MM-dd");
        dateChooser.setPreferredSize(new Dimension(150, 32));
        dateChooser.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        dateChooser.setBackground(Color.WHITE);

        txtBiaya.setToolTipText(
                "Masukkan angka tanpa Rp atau titik"
        );
        txtJumlah.setToolTipText(
                "Jumlah tiket, malam, atau orang"
        );

        form.add(buatField("ID Perjalanan", cmbIdPerjalanan));
        form.add(buatField("ID Agenda (Otomatis)", lblIdAgenda));
        form.add(buatField("Judul Agenda", txtJudul));
        form.add(buatField("Tanggal Perjalanan", dateChooser));
        form.add(buatField("Jenis Agenda", cmbJenis));
        form.add(buatField(
                "Kategori / Jenis Transportasi", cmbKategori
        ));
        form.add(buatField("Biaya Dasar (Rp)", txtBiaya));
        form.add(buatField(
                "Jumlah Tiket / Malam / Orang", txtJumlah
        ));
        form.add(buatField("Biaya Tambahan (Rp)", txtTambahan));

        JPanel panelTombol = new JPanel(new BorderLayout());
        panelTombol.setOpaque(false);
        panelTombol.setBorder(
                BorderFactory.createEmptyBorder(19, 0, 0, 0)
        );

        panelTombol.add(btnSimpan, BorderLayout.CENTER);
        form.add(panelTombol);

        formCard.add(form, BorderLayout.CENTER);
        bagianAtas.add(formCard);

        halaman.add(bagianAtas, BorderLayout.NORTH);

        JPanel tabelCard = new RoundedPanel(Color.WHITE);
        tabelCard.setLayout(new BorderLayout(0, 12));

        tabelCard.setBorder(
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );

        tabelCard.setPreferredSize(new Dimension(700, 260));

        JLabel judulTabel =
                new JLabel("Daftar Agenda Perjalanan");

        judulTabel.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );
        judulTabel.setForeground(TEXT);

        JButton btnEdit = buatTombol("Edit Agenda");
        btnEdit.setPreferredSize(new Dimension(150, 38));
        JButton btnHapus = buatTombol("Hapus Agenda");
        btnHapus.setPreferredSize(new Dimension(150, 38));
        JButton btnEksporSemua =
                buatTombol("Ekspor Semua Agenda");
        btnEksporSemua.setPreferredSize(new Dimension(170, 38));
        JButton btnEksporTerpilih =
                buatTombol("Ekspor Agenda Terpilih");
        btnEksporTerpilih.setPreferredSize(new Dimension(180, 38));

        btnHapus.setBackground(RED);

        JPanel panelAksi = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        panelAksi.setOpaque(false);

        panelAksi.add(btnEdit);
        panelAksi.add(btnHapus);
        panelAksi.add(btnEksporSemua);
        panelAksi.add(btnEksporTerpilih);

        // Header tabel dibuat vertikal agar tidak bertumpuk
        JPanel headerTabel = new JPanel();
        headerTabel.setOpaque(false);
        headerTabel.setLayout(
                new BoxLayout(headerTabel, BoxLayout.Y_AXIS)
        );

        // Judul tabel berada di baris pertama
        judulTabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerTabel.add(judulTabel);
        headerTabel.add(Box.createVerticalStrut(15));

        // Tombol berada di baris kedua
        panelAksi.setLayout(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );
        panelAksi.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerTabel.add(panelAksi);

        tabelCard.add(headerTabel, BorderLayout.NORTH);

        tabel = new JTable(tableModel);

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

        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table, Object value,
                            boolean isSelected, boolean hasFocus,
                            int row, int column) {

                        Component c =
                                super.getTableCellRendererComponent(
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
                                BorderFactory.createEmptyBorder(
                                        0, 8, 0, 8
                                )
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

        JScrollPane scrollHalaman = new JScrollPane(halaman);
        scrollHalaman.setBorder(null);
        scrollHalaman.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollHalaman.getVerticalScrollBar().setUnitIncrement(16);
        scrollHalaman.getViewport().setBackground(BACKGROUND);

        add(scrollHalaman, BorderLayout.CENTER);

        txtTambahan.setEnabled(false);
        txtTambahan.setBackground(new Color(226, 232, 240));

        muatDaftarRencana();
        perbaruiPilihanKategori();
        muatTabelAgenda();
        perbaruiIdAgenda();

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

            perbaruiPilihanKategori();
        });

        btnSimpan.addActionListener(e -> simpanAgenda());

        btnEdit.addActionListener(e -> mulaiEditAgenda());

        btnHapus.addActionListener(e -> hapusAgendaTerpilih());

        btnEksporSemua.addActionListener(
                e -> eksporSemuaAgenda()
        );

        btnEksporTerpilih.addActionListener(
                e -> eksporAgendaTerpilih()
        );
    }

    // Mengatur pilihan kategori
    private void perbaruiPilihanKategori() {

        Object pilihanLama = cmbKategori.getSelectedItem();

        cmbKategori.removeAllItems();

        String jenis = (String) cmbJenis.getSelectedItem();

        if ("Transportasi".equals(jenis)) {
            cmbKategori.addItem("Pesawat");
            cmbKategori.addItem("Kereta Api");
            cmbKategori.addItem("Bus");
            cmbKategori.addItem("Kapal Laut");
            cmbKategori.addItem("Mobil");

        } else if ("Akomodasi/Kegiatan".equals(jenis)) {
            cmbKategori.addItem("Hotel");
            cmbKategori.addItem("Penginapan");
            cmbKategori.addItem("Wisata (Tiket Masuk)");
            cmbKategori.addItem("Kuliner");
        }

        if (pilihanLama != null) {
            cmbKategori.setSelectedItem(pilihanLama);
        }
    }

    // Mengisi dropdown ID perjalanan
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

    // Memperbarui ID agenda berikutnya
    private void perbaruiIdAgenda() {

        lblIdAgenda.setText(
                agendaService.buatIdAgendaOtomatis(
                        rencanaService.getDaftarRencana()
                )
        );
    }

    private void styleLabelIdAgenda() {

        lblIdAgenda.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        lblIdAgenda.setForeground(TEXT);
        lblIdAgenda.setOpaque(true);
        lblIdAgenda.setBackground(new Color(226, 232, 240));

        lblIdAgenda.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                )
        );

        lblIdAgenda.setPreferredSize(
                new Dimension(150, 32)
        );
    }

    private JPanel buatCardStatistik(
            String judul, JLabel nilai, Color warna) {

        JPanel card = new RoundedPanel(Color.WHITE);
        card.setLayout(new BorderLayout(0, 5));
        card.setBorder(
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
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

    private JPanel buatField(String judul, JComponent input) {

        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);

        JLabel label = new JLabel(judul);
        label.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );
        label.setForeground(TEXT);

        panel.add(label, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);

        return panel;
    }

    private void styleInput(JTextField input) {

        input.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        input.setForeground(TEXT);
        input.setBackground(Color.WHITE);
        input.setPreferredSize(
                new Dimension(150, 32)
        );

        input.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                )
        );
    }

    private static JButton buatTombol(String teks) {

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
                        0, 0, getWidth(), getHeight(), 12, 12
                );

                g2.dispose();
                super.paintComponent(g);
            }
        };

        tombol.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );
        tombol.setForeground(Color.WHITE);
        tombol.setBackground(PRIMARY);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setContentAreaFilled(false);
        tombol.setOpaque(false);
        tombol.setPreferredSize(
                new Dimension(170, 36)
        );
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

    private String formatRupiah(double nilai) {

        NumberFormat format =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("id-ID")
                );

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return format.format(nilai);
    }

    // Memuat ulang seluruh data agenda dari model
    private void muatTabelAgenda() {

        tableModel.setRowCount(0);
        totalBiaya = 0;

        for (RencanaPerjalanan rencana :
                rencanaService.getDaftarRencana()) {

            for (HariPerjalanan hari :
                    rencana.getDaftarHari()) {

                for (ItemAgenda agenda :
                        hari.getDaftarAgenda()) {

                    String jenis;
                    if (agenda instanceof Transportasi) {
                        jenis = "Transportasi";
                    } else {
                        jenis = "Akomodasi/Kegiatan";
                    }

                    double biayaAgenda =
                            agenda.hitungBiayaTotal();

                    tableModel.addRow(new Object[]{
                            rencana.getIdPerjalanan(),
                            agenda.getIdAgenda(),
                            agenda.getJudul(),
                            agenda.getTanggal(),
                            jenis,
                            formatRupiah(biayaAgenda)
                    });

                    totalBiaya += biayaAgenda;
                }
            }
        }

        updateStatistik();
    }

    private void updateStatistik() {

        lblTotalAgenda.setText(
                String.valueOf(tableModel.getRowCount())
        );

        lblTotalBiaya.setText(
                formatRupiah(totalBiaya)
        );
    }

    // Mencari agenda berdasarkan ID
    private ItemAgenda cariAgenda(
            RencanaPerjalanan rencana, String idAgenda) {

        if (rencana == null) {
            return null;
        }

        for (HariPerjalanan hari :
                rencana.getDaftarHari()) {

            for (ItemAgenda agenda :
                    hari.getDaftarAgenda()) {

                if (agenda.getIdAgenda().equals(idAgenda)) {
                    return agenda;
                }
            }
        }

        return null;
    }

    // Menyimpan agenda baru atau perubahan agenda
    private void simpanAgenda() {

        try {

            Object pilihanId = cmbIdPerjalanan.getSelectedItem();

            if (pilihanId == null) {
                throw new IllegalArgumentException(
                        "Tambahkan rencana perjalanan terlebih dahulu."
                );
            }

            String idPerjalananTujuan = pilihanId.toString();

            RencanaPerjalanan rencanaTujuan =
                    rencanaService.cariRencana(idPerjalananTujuan);

            if (rencanaTujuan == null) {
                throw new IllegalArgumentException(
                        "Rencana perjalanan tujuan tidak ditemukan."
                );
            }

            String judul = txtJudul.getText().trim();

            String kategori =
                    cmbKategori.getSelectedItem() == null
                            ? ""
                            : cmbKategori.getSelectedItem().toString();

            if (judul.isEmpty()
                    || kategori.isEmpty()
                    || txtBiaya.getText().trim().isEmpty()
                    || txtJumlah.getText().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Semua kolom wajib diisi."
                );
            }

            Date tanggalDipilih = dateChooser.getDate();

            if (tanggalDipilih == null) {
                throw new IllegalArgumentException(
                        "Silakan pilih tanggal perjalanan."
                );
            }

            LocalDate tanggal = tanggalDipilih.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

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

            String idAgenda = idAgendaDiedit == null
                    ? agendaService.buatIdAgendaOtomatis(
                    rencanaService.getDaftarRencana()
            )
                    : idAgendaDiedit;

            if ("Transportasi".equals(jenis)) {

                agenda = new Transportasi(
                        idAgenda, judul, tanggal,
                        biaya, kategori, jumlah
                );

            } else {

                double tambahan = Double.parseDouble(
                        txtTambahan.getText().trim()
                );

                if (!Double.isFinite(tambahan)
                        || tambahan < 0) {

                    throw new IllegalArgumentException(
                            "Biaya tambahan tidak valid."
                    );
                }

                agenda = new AkomodasiKegiatan(
                        idAgenda, judul, tanggal,
                        biaya, kategori, jumlah, tambahan
                );
            }

            double biayaTotalAgenda =
                    agenda.hitungBiayaTotal();

            if (!Double.isFinite(biayaTotalAgenda)) {
                throw new IllegalArgumentException(
                        "Total biaya tidak valid."
                );
            }

            if (idAgendaDiedit == null) {

                agendaService.tambahAgenda(rencanaTujuan, agenda);

                JOptionPane.showMessageDialog(
                        this,
                        "Agenda berhasil ditambahkan dengan ID "
                                + idAgenda + "!",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                RencanaPerjalanan rencanaLama =
                        rencanaService.cariRencana(idPerjalananDiedit);

                boolean berhasil =
                        agendaService.pindahkanAtauPerbaruiAgenda(
                                rencanaLama,
                                rencanaTujuan,
                                idAgendaDiedit,
                                agenda
                        );

                if (!berhasil) {
                    throw new IllegalArgumentException(
                            "Agenda yang ingin diedit tidak ditemukan."
                    );
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Agenda berhasil diperbarui!",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            muatTabelAgenda();
            resetForm();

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

    // Mengambil data agenda ke form untuk diedit
    private void mulaiEditAgenda() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih agenda yang ingin diedit terlebih dahulu.",
                    "Pilih Agenda",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int barisModel = tabel.convertRowIndexToModel(baris);

        String idPerjalanan =
                tableModel.getValueAt(barisModel, 0).toString();

        String idAgenda =
                tableModel.getValueAt(barisModel, 1).toString();

        RencanaPerjalanan rencana =
                rencanaService.cariRencana(idPerjalanan);

        ItemAgenda agenda = cariAgenda(rencana, idAgenda);

        if (agenda == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Data agenda tidak ditemukan.",
                    "Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        idAgendaDiedit = idAgenda;
        idPerjalananDiedit = idPerjalanan;

        muatDaftarRencana();
        cmbIdPerjalanan.setEnabled(true);
        cmbIdPerjalanan.setSelectedItem(idPerjalanan);

        lblIdAgenda.setText(idAgenda);

        txtJudul.setText(agenda.getJudul());

        Date tanggal = Date.from(
                agenda.getTanggal()
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );

        dateChooser.setDate(tanggal);

        txtBiaya.setText(
                String.valueOf(agenda.getEstimasiBiayaDasar())
        );

        if (agenda instanceof Transportasi) {

            Transportasi transportasi =
                    (Transportasi) agenda;

            cmbJenis.setSelectedItem("Transportasi");
            perbaruiPilihanKategori();

            cmbKategori.setSelectedItem(
                    transportasi.getJenisTransportasi()
            );

            txtJumlah.setText(
                    String.valueOf(
                            transportasi.getJumlahTiket()
                    )
            );

            txtTambahan.setText("0");
            txtTambahan.setEnabled(false);
            txtTambahan.setBackground(
                    new Color(226, 232, 240)
            );

        } else if (agenda instanceof AkomodasiKegiatan) {

            AkomodasiKegiatan akomodasi =
                    (AkomodasiKegiatan) agenda;

            cmbJenis.setSelectedItem("Akomodasi/Kegiatan");
            perbaruiPilihanKategori();

            cmbKategori.setSelectedItem(
                    akomodasi.getKategori()
            );

            txtJumlah.setText(
                    String.valueOf(
                            akomodasi.getJumlahMalamAtauOrang()
                    )
            );

            txtTambahan.setText(
                    String.valueOf(
                            akomodasi.getBiayaTambahan()
                    )
            );

            txtTambahan.setEnabled(true);
            txtTambahan.setBackground(Color.WHITE);
        }

        lblJudulForm.setText("Edit Agenda Perjalanan");
        btnSimpan.setText("Simpan Perubahan");

        txtJudul.requestFocus();
    }

    // Menghapus agenda terpilih
    private void hapusAgendaTerpilih() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih agenda yang ingin dihapus terlebih dahulu.",
                    "Pilih Agenda",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int barisModel = tabel.convertRowIndexToModel(baris);

        String idPerjalanan =
                tableModel.getValueAt(barisModel, 0).toString();

        String idAgenda =
                tableModel.getValueAt(barisModel, 1).toString();

        String judul =
                tableModel.getValueAt(barisModel, 2).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus agenda:\n"
                        + judul + " (" + idAgenda + ")?",
                "Konfirmasi Hapus Agenda",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        RencanaPerjalanan rencana =
                rencanaService.cariRencana(idPerjalanan);

        try {

            boolean berhasil =
                    agendaService.hapusAgenda(
                            rencana, idAgenda
                    );

            if (berhasil) {

                if (idAgenda.equals(idAgendaDiedit)) {
                    resetForm();
                }

                muatTabelAgenda();

                JOptionPane.showMessageDialog(
                        this,
                        "Agenda berhasil dihapus.",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

                perbaruiIdAgenda();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Agenda tidak ditemukan.",
                        "Gagal",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Menghapus",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Mengembalikan form ke kondisi tambah agenda
    private void resetForm() {

        idAgendaDiedit = null;
        idPerjalananDiedit = null;

        cmbIdPerjalanan.setEnabled(true);

        txtJudul.setText("");
        dateChooser.setDate(null);
        txtBiaya.setText("");
        txtJumlah.setText("");
        txtTambahan.setText("0");

        cmbJenis.setSelectedIndex(0);
        perbaruiPilihanKategori();

        txtTambahan.setEnabled(false);
        txtTambahan.setBackground(
                new Color(226, 232, 240)
        );

        lblJudulForm.setText("Tambah Agenda Baru");
        btnSimpan.setText("+ Tambah Agenda");

        perbaruiIdAgenda();

        txtJudul.requestFocus();
    }

    private File pilihLokasiEkspor(String namaAwal) {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan File Agenda");
        chooser.setSelectedFile(new File(namaAwal));

        int hasil = chooser.showSaveDialog(this);

        if (hasil != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(
                    file.getAbsolutePath() + ".txt"
            );
        }

        if (file.exists()) {

            int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "File sudah ada. Apakah ingin menggantinya?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return null;
            }
        }

        return file;
    }

    private void eksporSemuaAgenda() {

        try {

            File file =
                    pilihLokasiEkspor("Semua_Agenda.txt");

            if (file == null) {
                return;
            }

            agendaExporter.eksporSemuaAgendaKeTxt(
                    rencanaService.getDaftarRencana(),
                    file.getAbsolutePath()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Semua agenda berhasil diekspor!",
                    "Ekspor Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengekspor agenda: " + e.getMessage(),
                    "Ekspor Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void eksporAgendaTerpilih() {

        try {

            muatDaftarRencana();

            Object pilihanId =
                    cmbIdPerjalanan.getSelectedItem();

            if (pilihanId == null) {
                throw new IllegalArgumentException(
                        "Belum ada rencana perjalanan yang dipilih."
                );
            }

            RencanaPerjalanan rencana =
                    rencanaService.cariRencana(
                            pilihanId.toString()
                    );

            if (rencana == null) {
                throw new IllegalArgumentException(
                        "Rencana perjalanan tidak ditemukan."
                );
            }

            File file = pilihLokasiEkspor(
                    "Agenda_" + rencana.getIdPerjalanan() + ".txt"
            );

            if (file == null) {
                return;
            }

            agendaExporter.eksporAgendaTerpilihKeTxt(
                    rencana,
                    file.getAbsolutePath()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Agenda perjalanan berhasil diekspor!",
                    "Ekspor Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengekspor agenda: " + e.getMessage(),
                    "Ekspor Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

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
                    0, 0, getWidth(), getHeight(), 18, 18
            );

            g2.dispose();
        }
    }
}