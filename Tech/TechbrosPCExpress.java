import java.awt.*;
import java.util.*;
import javax.swing.*;

public class TechbrosPCExpress extends JFrame {

    private final DataManager dm;
    private final Map<Integer, Models.CartItem> cart = new HashMap<>();
    private Models.User currentUser;

    public TechbrosPCExpress() {
        setTitle("Techbros PC Express");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screen.width, screen.height);
        setLocationRelativeTo(null);

        dm = new DataManager();
        showLoginScreen();
        setVisible(true);
    }

    // ─── Screen Transitions ───────────────────────────────────────────────────

    public void showLoginScreen() {
        currentUser = null;
        cart.clear();
        setContentPane(buildLoginPanel());
        revalidate();
        repaint();
    }

    public void showAdminPanel() {
        setContentPane(new AdminPanel(this, dm).build());
        revalidate();
        repaint();
    }

    public void showCashierPanel() {
        setContentPane(new CashierPanel(this, dm, cart).build());
        revalidate();
        repaint();
    }

    /** Lightweight refresh – re-render cashier panel (e.g. after adding to cart). */
    public void refreshCashierPanel() {
        showCashierPanel();
    }

    public void logout() {
        cart.clear();
        showLoginScreen();
    }

    // ─── Accessors ────────────────────────────────────────────────────────────

    public Models.User getCurrentUser() { return currentUser; }

    // ─── Login Panel ──────────────────────────────────────────────────────────

    private JPanel buildLoginPanel() {
        int sw = getWidth(), sh = getHeight();

        JPanel panel = new JPanel(null);
        panel.setBackground(UIHelper.BG_COLOR);

        // Exit button
        JButton exitBtn = UIHelper.createStyledButton("Exit");
        exitBtn.setBounds(sw - 120, 20, 100, 30);
        exitBtn.addActionListener(e -> System.exit(0));
        panel.add(exitBtn);

        // "Techbros" title at 40% height
        JLabel titleLbl = new JLabel("Techbros", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 60));
        titleLbl.setForeground(UIHelper.TEXT_COLOR);
        titleLbl.setBounds(0, (int)(sh * 0.4), sw, 80);
        panel.add(titleLbl);

        // "PC Express" subtitle
        JLabel subLbl = new JLabel("PC Express", SwingConstants.CENTER);
        subLbl.setFont(new Font("Arial", Font.PLAIN, 30));
        subLbl.setForeground(UIHelper.TEXT_COLOR);
        subLbl.setBounds(0, (int)(sh * 0.4) + 90, sw, 40);
        panel.add(subLbl);

        // Login fields 10% below subtitle
        int loginY = (int)(sh * 0.4) + 90 + 40 + (int)(sh * 0.1);

        JTextField userField = UIHelper.createStyledTextField("Username");
        userField.setBounds(sw / 2 - 150, loginY, 300, 40);
        panel.add(userField);

        JPasswordField passField = UIHelper.createStyledPasswordField("Password");
        passField.setBounds(sw / 2 - 150, loginY + 50, 300, 40);
        panel.add(passField);

        JButton loginBtn = UIHelper.createStyledButton("Login");
        loginBtn.setBounds(sw / 2 - 150, loginY + 100, 300, 40);
        loginBtn.addActionListener(e -> attemptLogin(userField, passField));

        // Allow pressing Enter to log in
        passField.addActionListener(e -> attemptLogin(userField, passField));
        userField.addActionListener(e -> passField.requestFocus());

        panel.add(loginBtn);
        return panel;
    }

    private void attemptLogin(JTextField userField, JPasswordField passField) {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        if (dm.users.containsKey(username)) {
            Models.User user = dm.users.get(username);
            if (user.password.equals(password)) {
                currentUser = user;
                if (user.accessLevel.equals("Admin")) showAdminPanel();
                else showCashierPanel();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid password!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "User not found!");
        }
    }

    // ─── Entry Point ──────────────────────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TechbrosPCExpress::new);
    }
}