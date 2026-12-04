
package travelplanner.view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UIStyle {

    // =========================
    // COLOR PALETTE
    // =========================

    public static final Color NAVY =
            new Color(20, 46, 70);

    public static final Color PRIMARY =
            new Color(37, 99, 235);

    public static final Color PRIMARY_HOVER =
            new Color(29, 78, 216);

    public static final Color BACKGROUND =
            new Color(241, 245, 249);

    public static final Color WHITE =
            Color.WHITE;

    public static final Color TEXT =
            new Color(30, 41, 59);

    public static final Color MUTED =
            new Color(100, 116, 139);

    public static final Color BORDER =
            new Color(203, 213, 225);

    public static final Color SUCCESS =
            new Color(5, 150, 105);

    public static final Color DANGER =
            new Color(220, 38, 38);

    public static final Color WARNING =
            new Color(234, 88, 12);

    public static final Color PURPLE =
            new Color(124, 58, 237);

    private UIStyle() {
    }

    // =========================
    // FONT
    // =========================

    public static Font font(int size) {

        return new Font(
                "SansSerif",
                Font.PLAIN,
                size
        );
    }

    public static Font bold(int size) {

        return new Font(
                "SansSerif",
                Font.BOLD,
                size
        );
    }

    // =========================
    // LABEL
    // =========================

    public static JLabel title(String text) {

        JLabel label = new JLabel(text);

        label.setFont(bold(26));
        label.setForeground(TEXT);

        return label;
    }

    public static JLabel subtitle(String text) {

        JLabel label = new JLabel(text);

        label.setFont(font(13));
        label.setForeground(MUTED);

        return label;
    }

    // =========================
    // INPUT STYLE
    // =========================

    public static void styleInput(JTextField input) {

        input.setFont(font(13));
        input.setForeground(TEXT);
        input.setBackground(WHITE);

        input.setPreferredSize(
                new Dimension(150, 34)
        );

        input.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                5, 10, 5, 10
                        )
                )
        );
    }

    public static void styleComboBox(JComboBox<?> comboBox) {

        comboBox.setFont(font(13));
        comboBox.setForeground(TEXT);
        comboBox.setBackground(WHITE);

        comboBox.setPreferredSize(
                new Dimension(150, 34)
        );
    }

    // =========================
    // PRIMARY BUTTON
    // =========================

    public static JButton primaryButton(String text) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(
                        isEnabled() ? getBackground() : BORDER
                );

                g2.fillRoundRect(
                        0, 0,
                        getWidth(),
                        getHeight(),
                        12, 12
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(bold(13));
        button.setForeground(WHITE);
        button.setBackground(PRIMARY);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);

        button.setPreferredSize(
                new Dimension(160, 38)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (button.isEnabled()) {
                    button.setBackground(PRIMARY_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                button.setBackground(PRIMARY);
            }
        });

        return button;
    }

    // =========================
    // TABLE STYLE
    // =========================

    public static void styleTable(JTable table) {

        table.setFont(font(12));
        table.setForeground(TEXT);

        table.setRowHeight(35);
        table.setShowGrid(false);

        table.setIntercellSpacing(
                new Dimension(0, 0)
        );

        table.setSelectionBackground(
                new Color(219, 234, 254)
        );

        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(bold(12));

        table.getTableHeader().setBackground(
                new Color(226, 232, 240)
        );

        table.getTableHeader().setForeground(TEXT);

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 36)
        );

        table.getTableHeader()
                .setReorderingAllowed(false);

        table.setDefaultRenderer(
                Object.class,
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column) {

                        Component component =
                                super.getTableCellRendererComponent(
                                        table,
                                        value,
                                        isSelected,
                                        hasFocus,
                                        row,
                                        column
                                );

                        if (!isSelected) {

                            component.setBackground(
                                    row % 2 == 0
                                            ? WHITE
                                            : new Color(248, 250, 252)
                            );
                        }

                        setBorder(
                                BorderFactory.createEmptyBorder(
                                        0, 8, 0, 8
                                )
                        );

                        return component;
                    }
                }
        );
    }

    // =========================
    // CARD STYLE
    // =========================

    public static JPanel card() {

        JPanel panel = new RoundedPanel(WHITE);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 20, 18, 20
                )
        );

        panel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        return panel;
    }

    public static class RoundedPanel extends JPanel {

        private final Color color;

        public RoundedPanel(Color color) {

            this.color = color;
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

            g2.setColor(color);

            g2.fillRoundRect(
                    0, 0,
                    getWidth(),
                    getHeight(),
                    18, 18
            );

            g2.dispose();
        }
    }
}
