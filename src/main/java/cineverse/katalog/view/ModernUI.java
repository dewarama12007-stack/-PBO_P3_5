package cineverse.katalog.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Comparator;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

@SuppressWarnings("serial")
public final class ModernUI {

    public static final Color BG_CANVAS_TOP = new Color(10, 15, 36);
    public static final Color BG_CANVAS_MID = new Color(17, 27, 61);
    public static final Color BG_CANVAS_BOT = new Color(26, 17, 69);

    public static final Color SIDEBAR_BG = new Color(16, 22, 46, 225);
    public static final Color SIDEBAR_HOVER = new Color(36, 44, 78, 210);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color HEADER_DARK = new Color(24, 31, 58);
    public static final Color BG_APP = new Color(13, 18, 39);
    public static final Color CARD_BG = new Color(22, 28, 54, 212);
    public static final Color CARD_BG_SOLID = new Color(22, 28, 54);
    public static final Color SURFACE_LOWEST = new Color(9, 14, 34);
    public static final Color SURFACE_SOFT = new Color(19, 25, 48);
    public static final Color SURFACE_HIGH = new Color(34, 41, 68);
    public static final Color SURFACE_HIGHEST = new Color(47, 52, 74);

    public static final Color BORDER_LIGHT = new Color(255, 255, 255, 28);
    public static final Color BORDER_SUBTLE = new Color(255, 255, 255, 18);
    public static final Color BORDER_INPUT = new Color(68, 82, 118);

    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    public static final Color TEXT_SECONDARY = new Color(203, 213, 225);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);

    public static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    public static final Color PRIMARY_LIGHT = new Color(96, 165, 250);
    public static final Color VIOLET_ACCENT = new Color(124, 58, 237);
    public static final Color SUCCESS_GREEN = new Color(16, 185, 129);
    public static final Color SUCCESS_DARK = new Color(5, 150, 105);
    public static final Color EMERALD_BRIGHT = new Color(52, 211, 153);
    public static final Color WARNING_AMBER = new Color(245, 158, 11);
    public static final Color WARNING_ORANGE = new Color(234, 88, 12);
    public static final Color DANGER_RED = new Color(239, 68, 68);
    public static final Color DANGER_DARK = new Color(220, 38, 38);
    public static final Color NEUTRAL_SLATE = new Color(51, 65, 85);
    public static final Color ANIME_PINK = new Color(236, 72, 153);
    public static final Color ANIME_PURPLE = new Color(168, 85, 247);
    public static final Color GOLD_STAR = new Color(251, 191, 36);

    public static final Font FONT_HERO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_MONO = new Font("Consolas", Font.BOLD, 11);

    private ModernUI() {
    }

    public static void applyGlobalDarkTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Panel.background", BG_APP);
        UIManager.put("OptionPane.background", SURFACE_SOFT);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.background", SURFACE_HIGH);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("Button.select", PRIMARY_BLUE);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("TextField.background", SURFACE_LOWEST);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", PRIMARY_LIGHT);
        UIManager.put("TextArea.background", SURFACE_LOWEST);
        UIManager.put("TextArea.foreground", TEXT_PRIMARY);
        UIManager.put("TextArea.caretForeground", PRIMARY_LIGHT);
        UIManager.put("PasswordField.background", SURFACE_LOWEST);
        UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", PRIMARY_LIGHT);
        UIManager.put("ComboBox.background", SURFACE_LOWEST);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", PRIMARY_BLUE);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("List.background", SURFACE_SOFT);
        UIManager.put("List.foreground", TEXT_PRIMARY);
        UIManager.put("List.selectionBackground", PRIMARY_BLUE);
        UIManager.put("List.selectionForeground", Color.WHITE);
        UIManager.put("ScrollPane.background", BG_APP);
        UIManager.put("Viewport.background", BG_APP);
        UIManager.put("SplitPane.background", BG_APP);
        UIManager.put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
        UIManager.put("ToolTip.background", SURFACE_HIGH);
        UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(new Color(96, 165, 250, 120)));
        UIManager.put("FileChooser.background", SURFACE_SOFT);
    }

    public static JButton createButton(String text, Color bgColor, Color fgColor) {
        return createGradientButton(text, bgColor, adjustBrightness(bgColor, -14), fgColor, 12);
    }

    public static JButton createGradientButton(String text, Color startColor, Color endColor, Color fgColor, int radius) {
        GradientButton btn = new GradientButton(text, startColor, endColor, fgColor, radius, false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createPrimaryButton(String text) {
        return createGradientButton(text, PRIMARY_BLUE, VIOLET_ACCENT, Color.WHITE, 12);
    }

    public static JButton createAnimeButton(String text) {
        return createGradientButton(text, ANIME_PINK, ANIME_PURPLE, Color.WHITE, 12);
    }

    public static JButton createSuccessButton(String text) {
        return createGradientButton(text, SUCCESS_GREEN, SUCCESS_DARK, Color.WHITE, 12);
    }

    public static JButton createWarningButton(String text) {
        return createGradientButton(text, WARNING_AMBER, WARNING_ORANGE, Color.WHITE, 12);
    }

    public static JButton createDangerButton(String text) {
        return createGradientButton(text, DANGER_RED, DANGER_DARK, Color.WHITE, 12);
    }

    public static JButton createSecondaryButton(String text) {
        return createOutlineButton(text);
    }

    public static JButton createOutlineButton(String text) {
        GradientButton btn = new GradientButton(
                text,
                new Color(30, 38, 68, 215),
                new Color(24, 30, 56, 215),
                TEXT_SECONDARY,
                12,
                true
        );
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static SidebarNavButton createSidebarButton(String text, String tag) {
        return new SidebarNavButton(text, tag);
    }

    public static FilterPillButton createFilterPill(String text, Color activeStart) {
        Color activeEnd = activeStart.equals(ANIME_PINK)
                ? ANIME_PURPLE
                : (activeStart.equals(WARNING_AMBER) ? WARNING_ORANGE : VIOLET_ACCENT);
        return new FilterPillButton(text, activeStart, activeEnd);
    }

    public static JPanel createCardPanel() {
        return createRoundedCard(20, 16, 18, 16, 18);
    }

    public static JPanel createRoundedCard(int radius, int top, int left, int bottom, int right) {
        GlassCardPanel panel = new GlassCardPanel(radius, CARD_BG, BORDER_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
        return panel;
    }

    public static GlassCardPanel createHoverableCard(int radius, boolean animeAccent) {
        GlassCardPanel panel = new GlassCardPanel(radius, CARD_BG, BORDER_LIGHT);
        panel.setHoverBorderColor(animeAccent ? new Color(236, 72, 153, 155) : new Color(96, 165, 250, 155));
        panel.setHoverBackground(new Color(30, 37, 68, 232));
        return panel;
    }

    public static JPanel createAccentCard(Color accentColor) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);

                RadialGradientPaint glow = new RadialGradientPaint(
                        new Point2D.Float(w - 18f, 18f),
                        Math.max(55f, w * 0.45f),
                        new float[]{0f, 1f},
                        new Color[]{
                            new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 42),
                            new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 0)
                        }
                );
                g2.setPaint(glow);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);

                g2.setColor(accentColor);
                g2.fillRoundRect(0, 10, 4, Math.max(8, h - 20), 4, 4);

                g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 85));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBackground(new Color(20, 26, 50, 220));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 14));
        return panel;
    }

    public static JTextField createTextField(int columns) {
        return createTextField(columns, null);
    }

    public static JTextField createTextField(int columns, String placeholder) {
        PlaceholderTextField tf = new PlaceholderTextField(columns, placeholder);
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(SURFACE_LOWEST);
        tf.setCaretColor(PRIMARY_LIGHT);
        tf.setSelectionColor(PRIMARY_BLUE);
        tf.setSelectedTextColor(Color.WHITE);
        tf.setBorder(createInputBorder());
        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (Boolean.TRUE.equals(tf.getClientProperty("inputError"))) {
                    tf.setBorder(createErrorInputBorder());
                } else {
                    tf.setBorder(createFocusInputBorder());
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                tf.putClientProperty("inputError", Boolean.FALSE);
                tf.setBorder(createInputBorder());
            }
        });
        tf.getDocument().addDocumentListener(new DocumentListener() {
            private void clearError() {
                if (Boolean.TRUE.equals(tf.getClientProperty("inputError"))) {
                    tf.putClientProperty("inputError", Boolean.FALSE);
                    tf.setBorder(tf.isFocusOwner() ? createFocusInputBorder() : createInputBorder());
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                clearError();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                clearError();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                clearError();
            }
        });
        return tf;
    }

    public static Border createFocusInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_LIGHT, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
    }

    public static Border createErrorInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER_RED, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
    }

    public static void focusInvalidField(JComponent comp) {
        if (comp == null) {
            return;
        }
        if (comp instanceof JTextField tf) {
            tf.putClientProperty("inputError", Boolean.TRUE);
            tf.setBorder(createErrorInputBorder());
            tf.requestFocusInWindow();
            tf.selectAll();
        } else {
            comp.requestFocusInWindow();
        }
    }

    public static void attachDebouncedSearch(JTextField field, int delayMs, Runnable action) {
        Timer timer = new Timer(Math.max(80, delayMs), e -> action.run());
        timer.setRepeats(false);
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                timer.restart();
            }
        });
    }

    public static void installEscapeToClose(JDialog dialog) {
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "CLOSE_DIALOG");
        dialog.getRootPane().getActionMap().put("CLOSE_DIALOG", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dialog.dispose();
            }
        });
    }

    public static void installNumericTableSorter(JTable table, DefaultTableModel model, boolean hasIconCol0, int... numericCols) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        if (hasIconCol0) {
            sorter.setSortable(0, false);
        }
        Comparator<Object> numComp = (a, b) -> Double.compare(parseDisplayNumber(a), parseDisplayNumber(b));
        for (int col : numericCols) {
            if (col >= 0 && col < model.getColumnCount()) {
                sorter.setComparator(col, numComp);
            }
        }
        table.setRowSorter(sorter);
    }

    private static double parseDisplayNumber(Object val) {
        if (val == null) {
            return Double.NEGATIVE_INFINITY;
        }
        if (val instanceof Number n) {
            return n.doubleValue();
        }
        String s = val.toString().trim();
        int slash = s.indexOf('/');
        if (slash > 0) {
            s = s.substring(0, slash).trim();
        }
        String cleaned = s.replace("$", "").replace("M", "").replace("jdl", "").replace("judul", "").trim();
        if (cleaned.matches("\\d{1,3}(\\.\\d{3})+")) {
            cleaned = cleaned.replace(".", "");
        } else {
            cleaned = cleaned.replace(",", "");
        }
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException ex) {
            return Double.NEGATIVE_INFINITY;
        }
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        pf.setFont(FONT_BODY);
        pf.setForeground(TEXT_PRIMARY);
        pf.setBackground(SURFACE_LOWEST);
        pf.setCaretColor(PRIMARY_LIGHT);
        pf.setSelectionColor(PRIMARY_BLUE);
        pf.setSelectedTextColor(Color.WHITE);
        pf.setBorder(createInputBorder());
        return pf;
    }

    public static JTextArea createTextArea(int rows, int cols) {
        JTextArea ta = new JTextArea(rows, cols);
        ta.setFont(FONT_BODY);
        ta.setForeground(TEXT_PRIMARY);
        ta.setBackground(SURFACE_LOWEST);
        ta.setCaretColor(PRIMARY_LIGHT);
        ta.setSelectionColor(PRIMARY_BLUE);
        ta.setSelectedTextColor(Color.WHITE);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return ta;
    }

    public static <E> void styleComboBox(JComboBox<E> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(SURFACE_LOWEST);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT, 1, true),
                BorderFactory.createEmptyBorder(2, 6, 2, 4)
        ));
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(SURFACE_LOWEST);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        Path2D.Double chevron = new Path2D.Double();
                        chevron.moveTo(cx - 4, cy - 2);
                        chevron.lineTo(cx, cy + 2.5);
                        chevron.lineTo(cx + 4, cy - 2);
                        g2.setColor(TEXT_MUTED);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.draw(chevron);
                        g2.dispose();
                    }
                };
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setContentAreaFilled(false);
                arrow.setFocusPainted(false);
                arrow.setPreferredSize(new Dimension(24, 24));
                return arrow;
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = new BasicComboPopup(comboBox);
                popup.setBorder(BorderFactory.createLineBorder(new Color(96, 165, 250, 120), 1));
                return popup;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(SURFACE_LOWEST);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(FONT_BODY);
                lbl.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                if (index == -1) {
                    lbl.setBackground(SURFACE_LOWEST);
                    lbl.setForeground(TEXT_PRIMARY);
                } else if (isSelected) {
                    lbl.setBackground(PRIMARY_BLUE);
                    lbl.setForeground(Color.WHITE);
                } else {
                    lbl.setBackground(SURFACE_SOFT);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        });
    }

    public static void styleSlider(JSlider slider, Color accent) {
        slider.setOpaque(false);
        slider.setFocusable(false);
        slider.setUI(new BasicSliderUI(slider) {
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cy = trackRect.y + trackRect.height / 2;
                int th = 6;
                g2.setColor(SURFACE_HIGHEST);
                g2.fillRoundRect(trackRect.x, cy - th / 2, trackRect.width, th, th, th);
                int fillW = Math.max(0, thumbRect.x + thumbRect.width / 2 - trackRect.x);
                g2.setPaint(new GradientPaint(trackRect.x, cy, accent, trackRect.x + Math.max(1, fillW), cy, GOLD_STAR));
                g2.fillRoundRect(trackRect.x, cy - th / 2, fillW, th, th, th);
                g2.dispose();
            }

            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = thumbRect.x + thumbRect.width / 2;
                int cy = thumbRect.y + thumbRect.height / 2;
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
                g2.fillOval(cx - 8, cy - 8, 16, 16);
                g2.setColor(accent);
                g2.fillOval(cx - 6, cy - 6, 12, 12);
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - 2, cy - 2, 4, 4);
                g2.dispose();
            }
        });
    }

    public static void styleScrollPane(JScrollPane sp) {
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        sp.setBorder(BorderFactory.createEmptyBorder());
        styleScrollBar(sp.getVerticalScrollBar());
        styleScrollBar(sp.getHorizontalScrollBar());
    }

    public static void styleDarkBoxScrollPane(JScrollPane sp) {
        sp.setOpaque(true);
        sp.setBackground(SURFACE_LOWEST);
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(SURFACE_LOWEST);
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_INPUT, 1, true));
        if (sp.getViewport().getView() instanceof JTable tbl) {
            sp.setColumnHeaderView(tbl.getTableHeader());
            if (sp.getColumnHeader() != null) {
                sp.getColumnHeader().setBackground(HEADER_DARK);
            }
        }
        styleScrollBar(sp.getVerticalScrollBar());
        styleScrollBar(sp.getHorizontalScrollBar());
    }

    public static void styleScrollBar(JScrollBar sb) {
        if (sb == null) {
            return;
        }
        sb.setOpaque(false);
        sb.setPreferredSize(new Dimension(8, 8));
        sb.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(148, 163, 184, 90);
                trackColor = new Color(10, 15, 36, 90);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(10, 15, 36, 70));
                g2.fillRoundRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isDragging || isThumbRollover() ? new Color(96, 165, 250, 185) : new Color(148, 163, 184, 105));
                g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y + 1, thumbBounds.width - 2, thumbBounds.height - 2, 8, 8);
                g2.dispose();
            }
        });
    }

    public static void styleTabbedPane(JTabbedPane tabs) {
        tabs.setFont(FONT_BOLD);
        tabs.setForeground(TEXT_SECONDARY);
        tabs.setBackground(SURFACE_SOFT);
        tabs.setOpaque(false);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabAreaInsets = new Insets(4, 4, 6, 4);
                contentBorderInsets = new Insets(0, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected) {
                    g2.setPaint(new GradientPaint(x, y, PRIMARY_BLUE, x + w, y + h, VIOLET_ACCENT));
                    g2.fillRoundRect(x + 2, y + 2, w - 4, h - 4, 10, 10);
                } else {
                    g2.setColor(new Color(28, 35, 64, 180));
                    g2.fillRoundRect(x + 2, y + 2, w - 4, h - 4, 10, 10);
                }
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected ? new Color(255, 255, 255, 65) : BORDER_SUBTLE);
                g2.drawRoundRect(x + 2, y + 2, w - 5, h - 5, 10, 10);
                g2.dispose();
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
                g2.setFont(font);
                g2.setColor(isSelected ? Color.WHITE : TEXT_MUTED);
                g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
                g2.dispose();
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
            }
        });
    }

    public static Border createInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 75));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setOpaque(false);
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        lbl.setFont(FONT_SMALL_BOLD);
        lbl.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return lbl;
    }

    public static void styleTable(JTable table, int rowHeight) {
        table.setFont(FONT_BODY);
        table.setRowHeight(rowHeight);
        table.setBackground(new Color(16, 22, 44));
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(new Color(37, 99, 235, 115));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(255, 255, 255, 16));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(HEADER_DARK);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                lbl.setBackground(HEADER_DARK);
                lbl.setForeground(PRIMARY_LIGHT);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(96, 165, 250, 70)),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (value instanceof Icon icon) {
                    lbl.setIcon(icon);
                    lbl.setText("");
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    lbl.setIcon(null);
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                }
                if (isSelected) {
                    lbl.setBackground(new Color(37, 99, 235));
                    lbl.setForeground(Color.WHITE);
                } else {
                    lbl.setBackground(row % 2 == 0 ? new Color(16, 22, 44) : new Color(21, 28, 54));
                    String s = value != null ? value.toString() : "";
                    if (s.startsWith("$")) {
                        lbl.setForeground(EMERALD_BRIGHT);
                    } else if (s.equalsIgnoreCase("Anime") || s.equalsIgnoreCase("Anime Populer")) {
                        lbl.setForeground(new Color(244, 114, 182));
                    } else if (s.startsWith("CAT-") || s.startsWith("FLM-") || s.startsWith("ANM-") || s.startsWith("STD-")) {
                        lbl.setForeground(PRIMARY_LIGHT);
                    } else {
                        lbl.setForeground(TEXT_PRIMARY);
                    }
                }
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    public static void drawBrandLogo(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(x, y + size, PRIMARY_BLUE, x + size, y, ANIME_PINK));
        g2.fillRoundRect(x, y, size, size, 14, 14);
        g2.setColor(new Color(255, 255, 255, 70));
        g2.drawRoundRect(x, y, size - 1, size - 1, 14, 14);

        Path2D.Double tri = new Path2D.Double();
        double cx = x + size * 0.52;
        double cy = y + size * 0.50;
        double r = size * 0.24;
        tri.moveTo(cx - r * 0.75, cy - r);
        tri.lineTo(cx + r * 1.05, cy);
        tri.lineTo(cx - r * 0.75, cy + r);
        tri.closePath();
        g2.setColor(Color.WHITE);
        g2.fill(tri);
    }

    private static Color adjustBrightness(Color c, int delta) {
        return new Color(
                Math.max(0, Math.min(255, c.getRed() + delta)),
                Math.max(0, Math.min(255, c.getGreen() + delta)),
                Math.max(0, Math.min(255, c.getBlue() + delta)),
                c.getAlpha()
        );
    }

    public static final class CinematicRootPanel extends JPanel {
        public CinematicRootPanel() {
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new GradientPaint(0, 0, BG_CANVAS_TOP, w, h, BG_CANVAS_BOT));
            g2.fillRect(0, 0, w, h);

            float r1 = Math.max(380f, Math.min(w, h) * 0.65f);
            g2.setPaint(new RadialGradientPaint(
                    new Point2D.Float(w * 0.08f, h * 0.06f),
                    r1,
                    new float[]{0f, 1f},
                    new Color[]{new Color(37, 99, 235, 68), new Color(37, 99, 235, 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE
            ));
            g2.fillRect(0, 0, w, h);

            float r2 = Math.max(420f, Math.min(w, h) * 0.70f);
            g2.setPaint(new RadialGradientPaint(
                    new Point2D.Float(w * 0.92f, h * 0.92f),
                    r2,
                    new float[]{0f, 1f},
                    new Color[]{new Color(219, 39, 119, 56), new Color(219, 39, 119, 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE
            ));
            g2.fillRect(0, 0, w, h);

            g2.setPaint(new RadialGradientPaint(
                    new Point2D.Float(w * 0.50f, h * 0.45f),
                    Math.max(360f, w * 0.40f),
                    new float[]{0f, 1f},
                    new Color[]{new Color(99, 102, 241, 26), new Color(99, 102, 241, 0)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE
            ));
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }

    public static final class GlassCardPanel extends JPanel {
        private final int radius;
        private Color baseBg;
        private Color hoverBg;
        private Color baseBorder;
        private Color hoverBorder;
        private boolean hovered = false;

        public GlassCardPanel(int radius, Color bg, Color border) {
            this.radius = radius;
            this.baseBg = bg;
            this.hoverBg = bg;
            this.baseBorder = border;
            this.hoverBorder = border;
            setOpaque(false);
            setBackground(bg);
        }

        public void setHoverBorderColor(Color c) {
            this.hoverBorder = c;
            attachHoverListener();
        }

        public void setHoverBackground(Color c) {
            this.hoverBg = c;
            attachHoverListener();
        }

        private boolean hoverInstalled = false;

        private final MouseAdapter hoverSyncAdapter = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!hovered) {
                    hovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hovered && getMousePosition(true) == null) {
                    hovered = false;
                    repaint();
                }
            }
        };

        private void attachHoverListener() {
            if (hoverInstalled) {
                return;
            }
            hoverInstalled = true;
            addMouseListener(hoverSyncAdapter);
        }

        public void propagateHoverToChildren() {
            attachHoverListener();
            attachRecursive(this);
        }

        private void attachRecursive(Container parent) {
            for (Component child : parent.getComponents()) {
                child.removeMouseListener(hoverSyncAdapter);
                child.addMouseListener(hoverSyncAdapter);
                if (child instanceof Container sub) {
                    attachRecursive(sub);
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(0, 0, 0, 58));
            g2.fillRoundRect(1, 3, w - 2, h - 3, radius, radius);

            g2.setColor(hovered ? hoverBg : baseBg);
            g2.fillRoundRect(0, 0, w - 1, h - 2, radius, radius);

            g2.setPaint(new GradientPaint(
                    w * 0.12f, 1, new Color(255, 255, 255, 0),
                    w * 0.50f, 1, new Color(255, 255, 255, 42),
                    true
            ));
            g2.fillRect(radius / 2, 1, Math.max(1, w - radius), 1);

            g2.setColor(hovered ? hoverBorder : baseBorder);
            g2.drawRoundRect(0, 0, w - 2, h - 3, radius, radius);
            g2.dispose();
        }
    }

    public static final class SidebarNavButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;
        private final String tagText;

        SidebarNavButton(String text, String tagText) {
            super(text);
            this.tagText = tagText;
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(TEXT_SECONDARY);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : TEXT_SECONDARY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (active) {
                g2.setPaint(new GradientPaint(0, 0, PRIMARY_BLUE, w, h, VIOLET_ACCENT));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                g2.setColor(new Color(255, 255, 255, 55));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            } else if (hovered) {
                g2.setColor(SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                g2.setColor(BORDER_SUBTLE);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            }

            if (tagText != null && !tagText.isBlank()) {
                String upper = tagText.toUpperCase();
                g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                int tw = g2.getFontMetrics().stringWidth(upper) + 12;
                int tx = w - tw - 10;
                int ty = (h - 18) / 2;
                g2.setColor(active ? new Color(255, 255, 255, 48) : new Color(47, 52, 74, 210));
                g2.fillRoundRect(tx, ty, tw, 18, 9, 9);
                g2.setColor(active ? Color.WHITE : TEXT_MUTED);
                g2.drawString(upper, tx + 6, ty + 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static final class FilterPillButton extends JButton {
        private boolean selected = false;
        private boolean hovered = false;
        private final Color activeStart;
        private final Color activeEnd;

        FilterPillButton(String text, Color activeStart, Color activeEnd) {
            super(text);
            this.activeStart = activeStart;
            this.activeEnd = activeEnd;
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(7, 15, 7, 15));
            updateColors();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setPillSelected(boolean selected) {
            this.selected = selected;
            updateColors();
            repaint();
        }

        private void updateColors() {
            setForeground(selected ? Color.WHITE : TEXT_SECONDARY);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (selected) {
                g2.setPaint(new GradientPaint(0, 0, activeStart, w, h, activeEnd));
                g2.fillRoundRect(0, 0, w, h, 20, 20);
                g2.setColor(new Color(255, 255, 255, 65));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);
            } else {
                g2.setColor(hovered ? new Color(255, 255, 255, 26) : new Color(255, 255, 255, 10));
                g2.fillRoundRect(0, 0, w, h, 20, 20);
                g2.setColor(BORDER_SUBTLE);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class GradientButton extends JButton {
        private final Color startColor;
        private final Color endColor;
        private final int radius;
        private final boolean glassOutline;
        private boolean hovered = false;

        GradientButton(String text, Color startColor, Color endColor, Color fg, int radius, boolean glassOutline) {
            super(text);
            this.startColor = startColor;
            this.endColor = endColor;
            this.radius = radius;
            this.glassOutline = glassOutline;
            setForeground(fg);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setMargin(new Insets(7, 14, 7, 14));
            setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (!isEnabled()) {
                g2.setColor(new Color(45, 53, 78, 150));
                g2.fillRoundRect(0, 0, w, h, radius, radius);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            } else {
                Color s = hovered ? adjustBrightness(startColor, 18) : startColor;
                Color e = hovered ? adjustBrightness(endColor, 18) : endColor;
                g2.setPaint(new GradientPaint(0, 0, s, w, h, e));
                g2.fillRoundRect(0, 0, w, h, radius, radius);
                g2.setColor(glassOutline
                        ? (hovered ? new Color(96, 165, 250, 130) : new Color(255, 255, 255, 38))
                        : new Color(255, 255, 255, 55));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(int columns, String placeholder) {
            super(columns);
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
                g2.setColor(new Color(148, 163, 184, 130));
                g2.setFont(getFont());
                Insets in = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, in.left, y);
                g2.dispose();
            }
        }
    }

    public static final class ToastBanner extends JPanel {
        private final JLabel lblMsg = new JLabel("");
        private Color accent = EMERALD_BRIGHT;
        private final Timer hideTimer;

        public ToastBanner() {
            setLayout(new BorderLayout(10, 0));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            lblMsg.setFont(FONT_BOLD);
            lblMsg.setForeground(Color.WHITE);
            add(lblMsg, BorderLayout.CENTER);
            setVisible(false);

            hideTimer = new Timer(4200, e -> setVisible(false));
            hideTimer.setRepeats(false);
        }

        public void showToast(String message, boolean success) {
            showToast(message, success ? EMERALD_BRIGHT : WARNING_AMBER);
        }

        public void showToast(String message, Color accentColor) {
            this.accent = accentColor;
            lblMsg.setText((accentColor.equals(EMERALD_BRIGHT) ? "●  " : "▲  ") + message);
            setVisible(true);
            repaint();
            hideTimer.restart();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(14, 20, 44, 238));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(accent);
            g2.fillRoundRect(0, 4, 4, Math.max(6, h - 8), 4, 4);
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 135));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.dispose();
        }
    }

    public static final class WrapLayout extends FlowLayout {

        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                Container container = target;
                while (container.getSize().width == 0 && container.getParent() != null) {
                    container = container.getParent();
                }
                targetWidth = container.getSize().width;
                if (targetWidth == 0) {
                    targetWidth = 960;
                }

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
                int maxWidth = Math.max(260, targetWidth - horizontalInsetsAndGap);

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int nmembers = target.getComponentCount();
                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        if (rowWidth + d.width > maxWidth) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }
                        if (rowWidth != 0) {
                            rowWidth += hgap;
                        }
                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                addRow(dim, rowWidth, rowHeight);

                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;

                Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
                if (scrollPane != null && target.isValid()) {
                    dim.width -= (hgap + 1);
                }
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) {
                dim.height += getVgap();
            }
            dim.height += rowHeight;
        }
    }
}
