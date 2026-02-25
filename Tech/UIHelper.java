import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import javax.swing.*;

public class UIHelper {

    // ─── Theme ───────────────────────────────────────────────────────────────
    public static final Color BG_COLOR        = new Color(30, 30, 30);
    public static final Color TEXT_COLOR      = Color.WHITE;
    public static final Color GRAY_TEXT       = new Color(150, 150, 150);
    public static final Color BUTTON_COLOR    = new Color(50, 50, 50);
    public static final Color SEPARATOR_COLOR = new Color(70, 70, 70);
    public static final Color CART_BADGE_COLOR= new Color(220, 53, 69);
    public static final Color ACCENT_GREEN    = new Color(40, 167, 69);

    // ─── Widget Factories ─────────────────────────────────────────────────────

    public static JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(TEXT_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SEPARATOR_COLOR),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(SEPARATOR_COLOR); }
            public void mouseExited(MouseEvent e)  { button.setBackground(BUTTON_COLOR); }
        });
        return button;
    }

    public static JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField();
        styleTextField(field, placeholder);
        return field;
    }

    public static JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField();
        field.setBackground(BG_COLOR);
        field.setForeground(TEXT_COLOR);
        field.setCaretColor(TEXT_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SEPARATOR_COLOR),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        field.setEchoChar((char) 0);
        field.setText(placeholder);
        field.setForeground(GRAY_TEXT);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (new String(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('•');
                    field.setForeground(TEXT_COLOR);
                }
            }
            public void focusLost(FocusEvent e) {
                if (new String(field.getPassword()).isEmpty()) {
                    field.setEchoChar((char) 0);
                    field.setText(placeholder);
                    field.setForeground(GRAY_TEXT);
                }
            }
        });
        return field;
    }

    private static void styleTextField(JTextField field, String placeholder) {
        field.setBackground(BG_COLOR);
        field.setForeground(TEXT_COLOR);
        field.setCaretColor(TEXT_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SEPARATOR_COLOR),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        if (placeholder != null && !placeholder.isEmpty()) {
            field.setText(placeholder);
            field.setForeground(GRAY_TEXT);
            field.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    if (field.getText().equals(placeholder)) {
                        field.setText("");
                        field.setForeground(TEXT_COLOR);
                    }
                }
                public void focusLost(FocusEvent e) {
                    if (field.getText().isEmpty()) {
                        field.setText(placeholder);
                        field.setForeground(GRAY_TEXT);
                    }
                }
            });
        }
    }

    /** Renders a Base64 image string into a panel, or draws a "No Image" placeholder. */
    public static JPanel createImagePanel(String[] base64Holder) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                String b64 = base64Holder[0];
                if (b64 != null && !b64.isEmpty()) {
                    try {
                        byte[] bytes = java.util.Base64.getDecoder().decode(b64);
                        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
                        if (image != null) {
                            Graphics2D g2d = (Graphics2D) g;
                            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                            g2d.drawImage(image, 0, 0, getWidth(), getHeight(), null);
                            return;
                        }
                    } catch (Exception ignored) {}
                }
                g.setColor(SEPARATOR_COLOR);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(GRAY_TEXT);
                String msg = "No Image";
                FontMetrics fm = g.getFontMetrics();
                g.drawString(msg,
                        (getWidth() - fm.stringWidth(msg)) / 2,
                        (getHeight() + fm.getAscent()) / 2);
            }
        };
    }

    /** Adds the standard header (title, subtitle, logout) to a panel using absolute layout. */
    public static void addHeader(JPanel parent, int headerHeight, int screenWidth,
                                  Runnable onLogout) {
        JLabel titleLabel = new JLabel("Techbros", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 40));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBounds(0, 20, screenWidth, 50);
        parent.add(titleLabel);

        JLabel subtitleLabel = new JLabel("PC Express", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        subtitleLabel.setForeground(TEXT_COLOR);
        subtitleLabel.setBounds(0, 75, screenWidth, 30);
        parent.add(subtitleLabel);

        JButton logoutBtn = createStyledButton("Logout");
        logoutBtn.setBounds(20, 20, 100, 30);
        logoutBtn.addActionListener(e -> onLogout.run());
        parent.add(logoutBtn);

        JSeparator sep = new JSeparator();
        sep.setForeground(SEPARATOR_COLOR);
        sep.setBackground(SEPARATOR_COLOR);
        sep.setBounds(0, headerHeight - 2, screenWidth, 2);
        parent.add(sep);
    }
}