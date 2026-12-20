package travelplanner.view;

import travelplanner.model.*;
import travelplanner.service.RencanaPerjalananService;
import travelplanner.exporter.RencanaPerjalananExporter;

import java.io.File;
import java.io.IOException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.Locale;
import java.math.BigDecimal;

public class RencanaPanel extends JPanel {

    // Warna tema
    private static final Color BACKGROUND = new Color(241, 245, 249);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color BORDER = new Color(203, 213, 225);

    private final RencanaPerjalananService rencanaService;
    private final RencanaPerjalananExporter exporter =
            new RencanaPerjalananExporter();

    private final JTextField txtNama = new JTextField();
    private final JTextField txtTujuan = new JTextField();
    private final JTextField txtAnggaran = new JTextField();

    private final JComboBox<String> cmbAnggaran =
            new JComboBox<>(new String[]{"Ketat", "Fleksibel"});

    private final JLabel lblTotalPerjalanan = new JLabel("0");
    private final JLabel lblTotalAnggaran = new JLabel("Rp0");

    private final JLabel judulForm = new JLabel("Tambah Rencana Baru");
    private final JButton btnTambah = buatTombol("+ Tambah Rencana");

    // Menyimpan ID perjalanan yang sedang diedit
    private String idSedangDiedit = null;

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Nama Perjalanan", "Tujuan",
                            "Anggaran", "Jenis Anggaran", "Edit", "Hapus"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable tabel = new JTable(tableModel);


    public RencanaPanel(RencanaPerjalananService rencanaService) {

        this.rencanaService = rencanaService;

        setLayout(new BorderLayout(0, 10));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Bagian atas
        JPanel bagianAtas = new JPanel();
        bagianAtas.setLayout(new BoxLayout(bagianAtas, BoxLayout.Y_AXIS));
        bagianAtas.setOpaque(false);

        JLabel judul = new JLabel("Rencana Perjalanan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 26));
        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Kelola dan rencanakan perjalanan Anda dengan mudah."
        );
        deskripsi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        deskripsi.setForeground(MUTED);

        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        bagianAtas.add(judul);
        bagianAtas.add(Box.createVerticalStrut(5));
        bagianAtas.add(deskripsi);
        bagianAtas.add(Box.createVerticalStrut(8));

        // Statistik
        JPanel statistik = new JPanel(new GridLayout(1, 2, 15, 0));
        statistik.setOpaque(false);
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);
        statistik.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 75)
        );

        statistik.add(buatCardStatistik(
                "TOTAL PERJALANAN",
                lblTotalPerjalanan,
                PRIMARY
        ));

        statistik.add(buatCardStatistik(
                "TOTAL ANGGARAN",
                lblTotalAnggaran,
                new Color(5, 150, 105)
        ));

        bagianAtas.add(statistik);
        bagianAtas.add(Box.createVerticalStrut(8));

        // Card form
        JPanel formCard = new RoundedPanel(Color.WHITE);
        formCard.setLayout(new BorderLayout(0, 8));
        formCard.setBorder(
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        );
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        judulForm.setFont(new Font("SansSerif", Font.BOLD, 17));
        judulForm.setForeground(TEXT);

        formCard.add(judulForm, BorderLayout.NORTH);

        // Form dibuat menjadi 2 baris dan 3 kolom
        JPanel form = new JPanel(new GridLayout(2, 3, 15, 8));
        form.setOpaque(false);

        styleInput(txtNama);
        styleInput(txtTujuan);
        styleInput(txtAnggaran);

        cmbAnggaran.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbAnggaran.setBackground(Color.WHITE);
        cmbAnggaran.setForeground(TEXT);
        cmbAnggaran.setPreferredSize(new Dimension(150, 34));

        JLabel lblIdOtomatis = new JLabel("Dibuat otomatis");
        lblIdOtomatis.setFont(new Font("SansSerif", Font.ITALIC, 13));
        lblIdOtomatis.setForeground(MUTED);

        form.add(buatField("ID Perjalanan", lblIdOtomatis));
        form.add(buatField("Nama Perjalanan", txtNama));
        form.add(buatField("Tujuan", txtTujuan));
        form.add(buatField("Batas Anggaran (Rp)", txtAnggaran));
        form.add(buatField("Jenis Anggaran", cmbAnggaran));

        JPanel panelTombol = new JPanel(new BorderLayout());
        panelTombol.setOpaque(false);

        panelTombol.add(btnTambah, BorderLayout.CENTER);
        form.add(panelTombol);

        formCard.add(form, BorderLayout.CENTER);
        bagianAtas.add(formCard);

        add(bagianAtas, BorderLayout.NORTH);

        // Card tabel
        JPanel tabelCard = new RoundedPanel(Color.WHITE);
        tabelCard.setLayout(new BorderLayout(0, 12));
        tabelCard.setBorder(
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );

        // Tombol ekspor
        JButton btnEksporSemua = buatTombol("Ekspor Semua");
        JButton btnEksporTerpilih = buatTombol("Ekspor Terpilih");

        btnEksporSemua.setPreferredSize(new Dimension(145, 40));
        btnEksporTerpilih.setPreferredSize(new Dimension(145, 40));

        btnEksporSemua.addActionListener(
                e -> eksporSemuaRencana()
        );

        btnEksporTerpilih.addActionListener(
                e -> eksporRencanaTerpilih()
        );

        JLabel judulTabel = new JLabel("Daftar Perjalanan");
        judulTabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        judulTabel.setForeground(TEXT);

        JPanel headerTabel = new JPanel(new BorderLayout());
        headerTabel.setOpaque(false);

        JPanel panelTombolEkspor =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        panelTombolEkspor.setOpaque(false);
        panelTombolEkspor.add(btnEksporSemua);
        panelTombolEkspor.add(btnEksporTerpilih);

        headerTabel.add(judulTabel, BorderLayout.WEST);
        headerTabel.add(panelTombolEkspor, BorderLayout.EAST);

        tabelCard.add(headerTabel, BorderLayout.NORTH);

        // Styling tabel
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabel.setForeground(TEXT);
        tabel.setRowHeight(36);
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

        // Renderer warna baris tabel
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

                        setBorder(BorderFactory.createEmptyBorder(
                                0, 10, 0, 10
                        ));

                        setHorizontalAlignment(
                                column == 3
                                        ? SwingConstants.RIGHT
                                        : SwingConstants.LEFT
                        );

                        return c;
                    }
                };

        tabel.setDefaultRenderer(Object.class, renderer);

        // Renderer tombol Edit
        tabel.getColumnModel().getColumn(5)
                .setCellRenderer(new TombolRenderer(
                        new Color(37, 99, 235)
                ));

        // Renderer tombol Hapus
        tabel.getColumnModel().getColumn(6)
                .setCellRenderer(new TombolRenderer(
                        new Color(220, 38, 38)
                ));

        // Lebar kolom
        tabel.getColumnModel().getColumn(0).setPreferredWidth(65);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(115);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(105);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(75);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(75);

        // Event klik tombol Edit dan Hapus
        tabel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                int baris = tabel.rowAtPoint(e.getPoint());
                int kolom = tabel.columnAtPoint(e.getPoint());

                if (baris == -1 || kolom == -1) {
                    return;
                }

                int modelRow = tabel.convertRowIndexToModel(baris);
                int modelColumn =
                        tabel.convertColumnIndexToModel(kolom);

                String id = tableModel.getValueAt(
                        modelRow, 0
                ).toString();

                if (modelColumn == 5) {
                    editRencana(id);
                } else if (modelColumn == 6) {
                    hapusRencana(id);
                }
            }
        });

        // Scroll tabel
        JScrollPane scrollPane = new JScrollPane(tabel);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)
                )
        );

        scrollPane.getViewport().setBackground(Color.WHITE);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        tabelCard.add(scrollPane, BorderLayout.CENTER);

        add(tabelCard, BorderLayout.CENTER);

        // Event tombol tambah dan simpan perubahan
        btnTambah.addActionListener(e -> simpanRencana());

        // Memuat data yang sudah tersedia
        muatDataRencana();
        updateStatistik();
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
        input.setPreferredSize(new Dimension(150, 34));

        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    // Membuat tombol modern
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
                        0, 0, getWidth(), getHeight(), 12, 12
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

        tombol.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        tombol.setPreferredSize(new Dimension(150, 36));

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

    // Renderer untuk tombol pada tabel
    private class TombolRenderer extends JButton
            implements javax.swing.table.TableCellRenderer {

        public TombolRenderer(Color warna) {
            setOpaque(true);
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 11));
            setFocusPainted(false);
            setBorderPainted(false);
            setBackground(warna);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int column) {

            setText(value == null ? "" : value.toString());

            return this;
        }
    }

    // Format mata uang rupiah
    private String formatRupiah(double nilai) {

        NumberFormat format =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("id-ID")
                );

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return format.format(nilai);
    }

    // Menghitung total anggaran dari seluruh data
    private double hitungTotalAnggaran() {

        double total = 0;

        for (RencanaPerjalanan rencana :
                rencanaService.getDaftarRencana()) {

            if (rencana.getAnggaran() != null) {
                total += rencana.getAnggaran().getBatasAnggaran();
            }
        }

        return total;
    }

    // Memperbarui statistik
    private void updateStatistik() {

        lblTotalPerjalanan.setText(
                String.valueOf(
                        rencanaService.getDaftarRencana().size()
                )
        );

        lblTotalAnggaran.setText(
                formatRupiah(hitungTotalAnggaran())
        );
    }

    // Memuat data perjalanan ke tabel
    private void muatDataRencana() {

        tableModel.setRowCount(0);

        for (RencanaPerjalanan rencana :
                rencanaService.getDaftarRencana()) {

            String jenis =
                    rencana.getAnggaran() instanceof AnggaranKetat
                            ? "Ketat"
                            : "Fleksibel";

            tableModel.addRow(new Object[]{
                    rencana.getIdPerjalanan(),
                    rencana.getNamaPerjalanan(),
                    rencana.getTujuan(),
                    formatRupiah(
                            rencana.getAnggaran().getBatasAnggaran()
                    ),
                    jenis,
                    "Edit",
                    "Hapus"
            });
        }
    }

    // Mengatur form ke mode tambah
    private void resetForm() {

        idSedangDiedit = null;

        txtNama.setText("");
        txtTujuan.setText("");
        txtAnggaran.setText("");

        cmbAnggaran.setSelectedIndex(0);

        judulForm.setText("Tambah Rencana Baru");
        btnTambah.setText("+ Tambah Rencana");

        txtNama.requestFocus();
    }

    // Memilih data untuk diedit
    private void editRencana(String id) {

        RencanaPerjalanan rencana =
                rencanaService.cariRencana(id);

        if (rencana == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Rencana perjalanan tidak ditemukan.",
                    "Data Tidak Ditemukan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        idSedangDiedit = id;

        txtNama.setText(rencana.getNamaPerjalanan());
        txtTujuan.setText(rencana.getTujuan());

        txtAnggaran.setText(
                BigDecimal.valueOf(
                        rencana.getAnggaran().getBatasAnggaran()
                ).stripTrailingZeros().toPlainString()
        );

        if (rencana.getAnggaran() instanceof AnggaranKetat) {
            cmbAnggaran.setSelectedItem("Ketat");
        } else {
            cmbAnggaran.setSelectedItem("Fleksibel");
        }

        judulForm.setText("Edit Rencana Perjalanan");
        btnTambah.setText("Simpan Perubahan");

        txtNama.requestFocus();
    }

    // Menghapus data perjalanan
    private void hapusRencana(String id) {

        RencanaPerjalanan rencana =
                rencanaService.cariRencana(id);

        if (rencana == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Rencana perjalanan tidak ditemukan.",
                    "Data Tidak Ditemukan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus perjalanan "
                        + rencana.getNamaPerjalanan() + " (" + id + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        boolean berhasil = rencanaService.hapusRencana(id);

        if (berhasil) {

            if (id.equals(idSedangDiedit)) {
                resetForm();
            }

            muatDataRencana();
            updateStatistik();

            JOptionPane.showMessageDialog(
                    this,
                    "Rencana perjalanan berhasil dihapus.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Rencana perjalanan gagal dihapus.",
                    "Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Menyimpan rencana baru atau perubahan rencana
    private void simpanRencana() {

        try {

            String nama = txtNama.getText().trim();
            String tujuan = txtTujuan.getText().trim();
            String teksAnggaran = txtAnggaran.getText().trim();

            if (nama.isEmpty() || tujuan.isEmpty()
                    || teksAnggaran.isEmpty()) {

                throw new IllegalArgumentException(
                        "Semua kolom wajib diisi."
                );
            }

            double batas = Double.parseDouble(teksAnggaran);

            if (!Double.isFinite(batas) || batas <= 0) {

                throw new IllegalArgumentException(
                        "Anggaran harus lebih dari 0."
                );
            }

            String jenis =
                    (String) cmbAnggaran.getSelectedItem();

            AnggaranPerjalanan anggaran;

            if ("Ketat".equals(jenis)) {
                anggaran = new AnggaranKetat(batas);
            } else {
                anggaran = new AnggaranFleksibel(batas);
            }

            // Jika sedang dalam mode edit
            if (idSedangDiedit != null) {

                RencanaPerjalanan rencana =
                        rencanaService.cariRencana(idSedangDiedit);

                if (rencana == null) {

                    throw new IllegalArgumentException(
                            "Data perjalanan tidak ditemukan."
                    );
                }

                rencana.setNamaPerjalanan(nama);
                rencana.setTujuan(tujuan);
                rencana.setAnggaran(anggaran);

                String id = idSedangDiedit;

                muatDataRencana();
                updateStatistik();
                resetForm();

                JOptionPane.showMessageDialog(
                        this,
                        "Rencana perjalanan dengan ID "
                                + id + " berhasil diperbarui.",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                // Jika menambahkan rencana baru
                String id =
                        rencanaService.buatIdPerjalananOtomatis();

                RencanaPerjalanan rencana =
                        new RencanaPerjalanan(
                                id, nama, tujuan, anggaran
                        );

                rencanaService.tambahRencana(rencana);

                muatDataRencana();
                updateStatistik();
                resetForm();

                JOptionPane.showMessageDialog(
                        this,
                        "Rencana perjalanan berhasil ditambahkan "
                                + "dengan ID " + id + ".",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Anggaran harus berupa angka.",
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

    // Memilih lokasi penyimpanan file TXT
    private File pilihLokasiEkspor(String namaAwal) {

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Rencana Perjalanan");
        fileChooser.setSelectedFile(new File(namaAwal));

        int pilihan = fileChooser.showSaveDialog(this);

        if (pilihan != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File file = fileChooser.getSelectedFile();
        String namaFile = file.getAbsolutePath();

        if (!namaFile.toLowerCase().endsWith(".txt")) {
            file = new File(namaFile + ".txt");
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

    // Ekspor semua rencana perjalanan
    private void eksporSemuaRencana() {

        try {

            if (rencanaService.getDaftarRencana().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Belum ada rencana perjalanan untuk diekspor.",
                        "Data Kosong",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            File file = pilihLokasiEkspor(
                    "Semua_Rencana_Perjalanan.txt"
            );

            if (file == null) {
                return;
            }

            exporter.eksporSemuaKeTxt(
                    rencanaService.getDaftarRencana(),
                    file.getAbsolutePath()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Semua rencana perjalanan berhasil diekspor!",
                    "Ekspor Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ekspor gagal: " + e.getMessage(),
                    "Ekspor Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Ekspor rencana perjalanan terpilih
    private void eksporRencanaTerpilih() {

        int barisTerpilih = tabel.getSelectedRow();

        if (barisTerpilih == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih rencana perjalanan pada tabel terlebih dahulu.",
                    "Belum Ada Pilihan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            int modelRow =
                    tabel.convertRowIndexToModel(barisTerpilih);

            String id = tableModel.getValueAt(
                    modelRow, 0
            ).toString();

            RencanaPerjalanan rencana =
                    rencanaService.cariRencana(id);

            if (rencana == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Rencana perjalanan tidak ditemukan.",
                        "Ekspor Gagal",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            File file = pilihLokasiEkspor(
                    "RencanaPerjalanan_" + id + ".txt"
            );

            if (file == null) {
                return;
            }

            exporter.eksporKeTxt(
                    rencana,
                    file.getAbsolutePath()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Rencana perjalanan berhasil diekspor!",
                    "Ekspor Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ekspor gagal: " + e.getMessage(),
                    "Ekspor Gagal",
                    JOptionPane.ERROR_MESSAGE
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