package travelplanner.view;

import travelplanner.model.*;
import travelplanner.service.RencanaPerjalananService;
import travelplanner.exporter.RencanaPerjalananExporter;
import java.io.IOException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.Locale;

public class RencanaPanel extends JPanel {

    // Warna tema
    private static final Color BACKGROUND = new Color(241, 245, 249);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color BORDER = new Color(203, 213, 225);

    private final RencanaPerjalananService rencanaService;

    private final JTextField txtId = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtTujuan = new JTextField();
    private final JTextField txtAnggaran = new JTextField();

    private final JComboBox<String> cmbAnggaran =
            new JComboBox<>(new String[]{"Ketat", "Fleksibel"});

    private final JLabel lblTotalPerjalanan = new JLabel("0");
    private final JLabel lblTotalAnggaran = new JLabel("Rp0");

    private double totalAnggaran = 0;

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Nama Perjalanan", "Tujuan",
                            "Anggaran", "Jenis Anggaran"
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

        setLayout(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Bagian atas
        JPanel bagianAtas = new JPanel();
        bagianAtas.setLayout(new BoxLayout(bagianAtas, BoxLayout.Y_AXIS));
        bagianAtas.setOpaque(false);

        // Judul halaman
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
        bagianAtas.add(Box.createVerticalStrut(18));

        // Statistik
        JPanel statistik = new JPanel(new GridLayout(1, 2, 15, 0));
        statistik.setOpaque(false);
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);
        statistik.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 85)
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
        bagianAtas.add(Box.createVerticalStrut(15));

        // Card form
        JPanel formCard = new RoundedPanel(Color.WHITE);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.setBorder(
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel judulForm = new JLabel("Tambah Rencana Baru");
        judulForm.setFont(new Font("SansSerif", Font.BOLD, 17));
        judulForm.setForeground(TEXT);

        formCard.add(judulForm, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 15, 10));
        form.setOpaque(false);

        styleInput(txtId);
        styleInput(txtNama);
        styleInput(txtTujuan);
        styleInput(txtAnggaran);

        cmbAnggaran.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbAnggaran.setBackground(Color.WHITE);
        cmbAnggaran.setForeground(TEXT);
        cmbAnggaran.setPreferredSize(new Dimension(150, 34));

        form.add(buatField("ID Perjalanan", txtId));
        form.add(buatField("Nama Perjalanan", txtNama));
        form.add(buatField("Tujuan", txtTujuan));
        form.add(buatField("Batas Anggaran (Rp)", txtAnggaran));
        form.add(buatField("Jenis Anggaran", cmbAnggaran));

        JButton btnTambah = buatTombol("+ Tambah Rencana");

        JPanel panelTombol = new JPanel(new BorderLayout());
        panelTombol.setOpaque(false);
        panelTombol.setBorder(
                BorderFactory.createEmptyBorder(19, 0, 0, 0)
        );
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

        JButton btnEkspor = buatTombol("Ekspor TXT");
        btnEkspor.addActionListener(e -> eksporRencana());
        JLabel judulTabel = new JLabel("Daftar Perjalanan");
        judulTabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        judulTabel.setForeground(TEXT);

        JPanel headerTabel = new JPanel(new BorderLayout());
        headerTabel.setOpaque(false);
        headerTabel.add(judulTabel, BorderLayout.WEST);
        headerTabel.add(btnEkspor, BorderLayout.EAST);

        tabelCard.add(headerTabel, BorderLayout.NORTH);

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

        tabel.getColumnModel().getColumn(0).setPreferredWidth(65);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(190);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(125);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(110);

        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)
                )
        );
        scrollPane.getViewport().setBackground(Color.WHITE);

        tabelCard.add(scrollPane, BorderLayout.CENTER);

        add(tabelCard, BorderLayout.CENTER);

        btnTambah.addActionListener(e -> tambahRencana());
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

    // Memperbarui statistik
    private void updateStatistik() {

        lblTotalPerjalanan.setText(
                String.valueOf(
                        rencanaService.getDaftarRencana().size()
                )
        );

        lblTotalAnggaran.setText(
                formatRupiah(totalAnggaran)
        );
    }

    // Mengekspor rencana perjalanan ke TXT
    private void eksporRencana() {
        int barisTerpilih = tabel.getSelectedRow();

        if (barisTerpilih == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih rencana perjalanan yang ingin diekspor.",
                    "Belum Ada Pilihan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = tabel.convertRowIndexToModel(barisTerpilih);
        String id = tableModel.getValueAt(modelRow, 0).toString();

        RencanaPerjalanan rencana = rencanaService.cariRencana(id);

        if (rencana == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Rencana perjalanan tidak ditemukan.",
                    "Ekspor Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Rencana Perjalanan");
        fileChooser.setSelectedFile(
                new java.io.File("RencanaPerjalanan_" + id + ".txt")
        );

        int pilihan = fileChooser.showSaveDialog(this);

        if (pilihan != JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File file = fileChooser.getSelectedFile();
        String namaFile = file.getAbsolutePath();

        if (!namaFile.toLowerCase().endsWith(".txt")) {
            namaFile += ".txt";
        }

        try {
            new RencanaPerjalananExporter().eksporKeTxt(
                    rencana, namaFile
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

    // Menambahkan rencana perjalanan
    private void tambahRencana() {

        try {

            String id = txtId.getText().trim();
            String nama = txtNama.getText().trim();
            String tujuan = txtTujuan.getText().trim();

            if (id.isEmpty() || nama.isEmpty()
                    || tujuan.isEmpty()
                    || txtAnggaran.getText().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Semua kolom wajib diisi."
                );
            }

            double batas = Double.parseDouble(
                    txtAnggaran.getText().trim()
            );

            if (!Double.isFinite(batas) || batas <= 0) {

                throw new IllegalArgumentException(
                        "Anggaran harus lebih dari 0."
                );
            }

            if (rencanaService.cariRencana(id) != null) {

                throw new IllegalArgumentException(
                        "ID perjalanan sudah digunakan."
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

            RencanaPerjalanan rencana =
                    new RencanaPerjalanan(
                            id, nama, tujuan, anggaran
                    );

            rencanaService.tambahRencana(rencana);

            tableModel.addRow(new Object[]{
                    id,
                    nama,
                    tujuan,
                    formatRupiah(batas),
                    jenis
            });

            totalAnggaran += batas;

            updateStatistik();

            JOptionPane.showMessageDialog(
                    this,
                    "Rencana perjalanan berhasil ditambahkan!",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            txtId.setText("");
            txtNama.setText("");
            txtTujuan.setText("");
            txtAnggaran.setText("");

            txtId.requestFocus();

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
