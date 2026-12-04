package travelplanner.view;

import travelplanner.service.RencanaPerjalananService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainFrame extends JFrame {

    private final Color NAVY = UIStyle.NAVY;
    private final Color BLUE = UIStyle.PRIMARY;
    private final Color BACKGROUND = UIStyle.BACKGROUND;
    private final Color TEXT = UIStyle.TEXT;

    private CardLayout cardLayout;
    private JPanel contentPanel;

    private JLabel pageTitle;
    private JLabel pageSubtitle;

    private JButton activeButton;
    private DashboardPanel dashboardPanel;

    public MainFrame() {

        setTitle("TravelPlanner");
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        // Service yang digunakan bersama
        RencanaPerjalananService rencanaService =
                new RencanaPerjalananService();

        // =========================
        // SIDEBAR
        // =========================

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(250, 800));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(
                new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("TravelPlanner");
        brand.setFont(new Font("SansSerif", Font.BOLD, 26));
        brand.setForeground(Color.WHITE);

        JLabel tagline = new JLabel("Travel Management System");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tagline.setForeground(new Color(148, 163, 184));

        brandPanel.add(brand);
        brandPanel.add(Box.createVerticalStrut(8));
        brandPanel.add(tagline);
        brandPanel.add(Box.createVerticalStrut(40));

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Menu navigasi

        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(
                new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        JLabel menuLabel = new JLabel("MENU UTAMA");
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        menuLabel.setForeground(new Color(148, 163, 184));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnDashboard = createMenuButton("Dashboard");
        JButton btnRencana = createMenuButton("Rencana Perjalanan");
        JButton btnAgenda = createMenuButton("Agenda Perjalanan");
        JButton btnAnggaran = createMenuButton("Anggaran");

        menuPanel.add(menuLabel);
        menuPanel.add(Box.createVerticalStrut(15));
        menuPanel.add(btnDashboard);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnRencana);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnAgenda);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnAnggaran);

        sidebar.add(menuPanel, BorderLayout.CENTER);

        JLabel footer = new JLabel("TravelPlanner v1.0");
        footer.setForeground(new Color(148, 163, 184));
        footer.setFont(new Font("SansSerif", Font.PLAIN, 12));

        sidebar.add(footer, BorderLayout.SOUTH);

        // =========================
        // AREA UTAMA
        // =========================

        JPanel mainArea = new JPanel(new BorderLayout(0, 20));
        mainArea.setBackground(BACKGROUND);
        mainArea.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header halaman

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS));

        pageTitle = new JLabel("Rencana Perjalanan");
        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 30));
        pageTitle.setForeground(TEXT);

        pageSubtitle = new JLabel(
                "Buat dan kelola rencana perjalanan Anda.");

        pageSubtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        pageSubtitle.setForeground(new Color(100, 116, 139));

        header.add(pageTitle);
        header.add(Box.createVerticalStrut(8));
        header.add(pageSubtitle);

        mainArea.add(header, BorderLayout.NORTH);

        // =========================
        // HALAMAN KONTEN
        // =========================

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIStyle.BACKGROUND);
        dashboardPanel = new DashboardPanel(rencanaService);

        contentPanel.add(dashboardPanel, "DASHBOARD");

        contentPanel.add(
                new RencanaPanel(rencanaService), "RENCANA");

        contentPanel.add(
                new AgendaPanel(rencanaService), "AGENDA");

        contentPanel.add(
                new AnggaranPanel(rencanaService), "ANGGARAN");

        mainArea.add(contentPanel, BorderLayout.CENTER);

        // =========================
        // AKSI MENU
        // =========================

        btnDashboard.addActionListener(e ->
                showPage(
                        "DASHBOARD",
                        "Dashboard",
                        "Ringkasan seluruh aktivitas perjalanan Anda.",
                        btnDashboard
                ));

        btnRencana.addActionListener(e ->
                showPage(
                        "RENCANA",
                        "Rencana Perjalanan",
                        "Buat dan kelola rencana perjalanan Anda.",
                        btnRencana
                ));

        btnAgenda.addActionListener(e ->
                showPage(
                        "AGENDA",
                        "Agenda Perjalanan",
                        "Atur transportasi, penginapan dan kegiatan.",
                        btnAgenda
                ));

        btnAnggaran.addActionListener(e ->
                showPage(
                        "ANGGARAN",
                        "Evaluasi Anggaran",
                        "Pantau pengeluaran dan sisa anggaran perjalanan.",
                        btnAnggaran
                ));

        add(sidebar, BorderLayout.WEST);
        add(mainArea, BorderLayout.CENTER);

        showPage(
                "DASHBOARD",
                "Dashboard",
                "Ringkasan seluruh aktivitas perjalanan Anda.",
                btnDashboard
        );
    }

    // Membuat tombol sidebar

    private JButton createMenuButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 14));

        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(12, 15, 12, 15));

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 48));

        button.setPreferredSize(new Dimension(220, 48));

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (button != activeButton) {
                    button.setBackground(
                            new Color(35, 65, 95));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (button != activeButton) {
                    button.setBackground(NAVY);
                }
            }
        });

        return button;
    }

    // Mengganti halaman aktif

    private void showPage(
            String page,
            String title,
            String subtitle,
            JButton button) {
        if ("DASHBOARD".equals(page)) {
            dashboardPanel.refreshData();
        }
        cardLayout.show(contentPanel, page);

        pageTitle.setText(title);
        pageSubtitle.setText(subtitle);

        if (activeButton != null) {
            activeButton.setBackground(NAVY);
        }

        activeButton = button;
        activeButton.setBackground(BLUE);
    }
}