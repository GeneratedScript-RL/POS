import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;

public class AdminPanel {

    private final TechbrosPCExpress app;
    private final DataManager dm;

    public AdminPanel(TechbrosPCExpress app, DataManager dm) {
        this.app = app;
        this.dm = dm;
    }

    // ─── Main Panel ──────────────────────────────────────────────────────────

    public JPanel build() {
        int screenHeight = app.getHeight();
        int screenWidth  = app.getWidth();
        int headerHeight = (int) (screenHeight * 0.2);

        JPanel root = new JPanel(null);
        root.setBackground(UIHelper.BG_COLOR);

        UIHelper.addHeader(root, headerHeight, screenWidth, () -> app.logout());

        // Content
        JPanel content = new JPanel(null);
        content.setBackground(UIHelper.BG_COLOR);
        content.setBounds(0, headerHeight, screenWidth, screenHeight - headerHeight);

        int tabWidth   = (int) (screenWidth * 0.6);
        int tabHeight  = (int) ((screenHeight - headerHeight) * 0.9);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UIHelper.BG_COLOR);
        tabs.setForeground(UIHelper.TEXT_COLOR);
        tabs.setBounds(10, 10, tabWidth, tabHeight);
        tabs.addTab("Categories",   buildCategoriesTab());
        tabs.addTab("Items",        buildItemsTab());
        tabs.addTab("Users",        buildUsersTab());
        tabs.addTab("Transactions", buildTransactionsTab(null));
        content.add(tabs);

        // Controls sidebar
        JPanel sidebar = buildSidebar(tabs);
        sidebar.setBounds(tabWidth + 20, 10, screenWidth - tabWidth - 30, tabHeight);
        content.add(sidebar);

        root.add(content);
        return root;
    }

    // ─── Sidebar ─────────────────────────────────────────────────────────────

    private JPanel buildSidebar(JTabbedPane tabs) {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 14));
        panel.setBackground(UIHelper.BUTTON_COLOR);
        panel.setBorder(BorderFactory.createLineBorder(UIHelper.SEPARATOR_COLOR));

        JLabel lbl = new JLabel("Controls");
        lbl.setForeground(UIHelper.TEXT_COLOR);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(lbl);

        Dimension btnSize = new Dimension(180, 38);

        JButton newCatBtn = UIHelper.createStyledButton("+ New Category");
        newCatBtn.setPreferredSize(btnSize);
        newCatBtn.addActionListener(e -> {
            dm.categories.add(new Models.Category(dm.nextCategoryId++, "New Category"));
            dm.saveData();
            app.showAdminPanel();
        });
        panel.add(newCatBtn);

        JButton newItemBtn = UIHelper.createStyledButton("+ New Item");
        newItemBtn.setPreferredSize(btnSize);
        newItemBtn.addActionListener(e -> {
            if (dm.categories.isEmpty()) {
                JOptionPane.showMessageDialog(app, "Create a category first!");
                return;
            }
            int tab = tabs.getSelectedIndex();
            dm.items.add(new Models.Item(dm.nextItemId++, "New Item",
                    dm.categories.get(0).id, 0.0, 0, ""));
            dm.saveData();
            app.showAdminPanel();
        });
        panel.add(newItemBtn);

        JButton newUserBtn = UIHelper.createStyledButton("+ New Cashier");
        newUserBtn.setPreferredSize(btnSize);
        newUserBtn.addActionListener(e -> showNewUserDialog());
        panel.add(newUserBtn);

        return panel;
    }

    // ─── Categories Tab ───────────────────────────────────────────────────────

    private JPanel buildCategoriesTab() {
        int cardMaxH = app.getHeight() / 4;

        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        grid.setBackground(UIHelper.BG_COLOR);

        for (Models.Category cat : dm.categories) {
            JPanel card = new JPanel(new BorderLayout(5, 5));
            card.setBackground(UIHelper.BUTTON_COLOR);
            card.setBorder(BorderFactory.createLineBorder(UIHelper.SEPARATOR_COLOR, 2));
            card.setPreferredSize(new Dimension(200, Math.min(150, cardMaxH)));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, cardMaxH));

            // Delete button row
            JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            top.setBackground(UIHelper.BUTTON_COLOR);
            JButton del = UIHelper.createStyledButton("Delete");
            del.setPreferredSize(new Dimension(80, 25));
            del.addActionListener(e -> {
                boolean hasItems = dm.items.stream().anyMatch(i -> i.categoryId == cat.id);
                if (hasItems) {
                    JOptionPane.showMessageDialog(app, "Cannot delete category with items!");
                    return;
                }
                dm.categories.remove(cat);
                dm.saveData();
                app.showAdminPanel();
            });
            top.add(del);
            card.add(top, BorderLayout.NORTH);

            // Center
            JPanel center = new JPanel();
            center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
            center.setBackground(UIHelper.BUTTON_COLOR);

            JLabel idLbl = new JLabel("ID: " + cat.id);
            idLbl.setForeground(UIHelper.GRAY_TEXT);
            idLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            center.add(idLbl);
            center.add(Box.createVerticalStrut(8));

            JTextField nameField = UIHelper.createStyledTextField(null);
            nameField.setText(cat.name);
            nameField.setForeground(UIHelper.TEXT_COLOR);
            nameField.setMaximumSize(new Dimension(180, 30));
            nameField.addActionListener(e -> { cat.name = nameField.getText(); dm.saveData(); });
            nameField.addFocusListener(new FocusAdapter() {
                public void focusLost(FocusEvent e) { cat.name = nameField.getText(); dm.saveData(); }
            });
            center.add(nameField);
            card.add(center, BorderLayout.CENTER);

            grid.add(card);
        }

        return wrapInScroll(grid);
    }

    // ─── Items Tab ────────────────────────────────────────────────────────────

    private JPanel buildItemsTab() {
        int cardMaxH = app.getHeight() / 4;

        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        grid.setBackground(UIHelper.BG_COLOR);

        for (Models.Item item : dm.items) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(UIHelper.BUTTON_COLOR);
            card.setBorder(BorderFactory.createLineBorder(UIHelper.SEPARATOR_COLOR, 2));
            card.setPreferredSize(new Dimension(250, Math.min(300, cardMaxH)));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, cardMaxH));

            // ── Details (NORTH) ─────────────────────────────────────────────
            JPanel details = new JPanel();
            details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
            details.setBackground(UIHelper.BUTTON_COLOR);

            JButton del = UIHelper.createStyledButton("Delete");
            del.setAlignmentX(Component.CENTER_ALIGNMENT);
            del.setMaximumSize(new Dimension(230, 25));
            del.addActionListener(e -> { dm.items.remove(item); dm.saveData(); app.showAdminPanel(); });
            details.add(Box.createVerticalStrut(4));
            details.add(del);

            // Name
            JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
            nameRow.setBackground(UIHelper.BUTTON_COLOR);
            JLabel nameLbl = new JLabel("Name:"); nameLbl.setForeground(UIHelper.TEXT_COLOR);
            JTextField nameField = UIHelper.createStyledTextField(null);
            nameField.setText(item.name);
            nameField.setForeground(UIHelper.TEXT_COLOR);
            nameField.setPreferredSize(new Dimension(160, 25));
            nameField.addFocusListener(new FocusAdapter() {
                public void focusLost(FocusEvent e) { item.name = nameField.getText(); dm.saveData(); }
            });
            nameRow.add(nameLbl); nameRow.add(nameField);
            details.add(nameRow);

            // Category / Price / Stock row
            JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 2));
            infoRow.setBackground(UIHelper.BUTTON_COLOR);

            String[] catNames = dm.categories.stream().map(c -> c.name).toArray(String[]::new);
            JComboBox<String> catCombo = new JComboBox<>(catNames);
            catCombo.setBackground(UIHelper.BUTTON_COLOR);
            catCombo.setForeground(UIHelper.TEXT_COLOR);
            catCombo.setPreferredSize(new Dimension(80, 25));
            for (int i = 0; i < dm.categories.size(); i++) {
                if (dm.categories.get(i).id == item.categoryId) { catCombo.setSelectedIndex(i); break; }
            }
            catCombo.addActionListener(e -> {
                int idx = catCombo.getSelectedIndex();
                if (idx >= 0 && idx < dm.categories.size()) {
                    item.categoryId = dm.categories.get(idx).id; dm.saveData();
                }
            });
            infoRow.add(catCombo);

            JTextField priceField = UIHelper.createStyledTextField(null);
            priceField.setText("₱" + item.price);
            priceField.setForeground(UIHelper.TEXT_COLOR);
            priceField.setPreferredSize(new Dimension(70, 25));
            priceField.addFocusListener(new FocusAdapter() {
                public void focusLost(FocusEvent e) {
                    try {
                        item.price = Double.parseDouble(priceField.getText().replace("₱", "").trim());
                        priceField.setText("₱" + item.price); dm.saveData();
                    } catch (NumberFormatException ex) { priceField.setText("₱" + item.price); }
                }
            });
            infoRow.add(priceField);

            JTextField stockField = UIHelper.createStyledTextField(null);
            stockField.setText("Qty:" + item.stock);
            stockField.setForeground(UIHelper.TEXT_COLOR);
            stockField.setPreferredSize(new Dimension(62, 25));
            stockField.addFocusListener(new FocusAdapter() {
                public void focusLost(FocusEvent e) {
                    try {
                        item.stock = Integer.parseInt(stockField.getText().replace("Qty:", "").trim());
                        stockField.setText("Qty:" + item.stock); dm.saveData();
                    } catch (NumberFormatException ex) { stockField.setText("Qty:" + item.stock); }
                }
            });
            infoRow.add(stockField);
            details.add(infoRow);

            card.add(details, BorderLayout.NORTH);

            // ── Image (CENTER) ───────────────────────────────────────────────
            String[] imgHolder = { item.imageBase64 };
            JPanel imgPanel = UIHelper.createImagePanel(imgHolder);
            imgPanel.setBackground(UIHelper.BG_COLOR);
            imgPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            imgPanel.setToolTipText("Click to change image");
            imgPanel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    JFileChooser fc = new JFileChooser();
                    fc.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
                    if (fc.showOpenDialog(app) == JFileChooser.APPROVE_OPTION) {
                        try {
                            BufferedImage img = ImageIO.read(fc.getSelectedFile());
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            ImageIO.write(img, "png", baos);
                            item.imageBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());
                            imgHolder[0] = item.imageBase64;
                            dm.saveData();
                            imgPanel.repaint();
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(app, "Error loading image!");
                        }
                    }
                }
            });
            card.add(imgPanel, BorderLayout.CENTER);

            grid.add(card);
        }

        return wrapInScroll(grid);
    }

    // ─── Users Tab ────────────────────────────────────────────────────────────

    private JPanel buildUsersTab() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIHelper.BG_COLOR);

        // Column headers
        JPanel header = new JPanel(new GridLayout(1, 3, 10, 0));
        header.setBackground(UIHelper.BG_COLOR);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, UIHelper.SEPARATOR_COLOR),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        for (String col : new String[]{"Username", "Access Level", "Actions"}) {
            JLabel lbl = new JLabel(col);
            lbl.setForeground(UIHelper.GRAY_TEXT);
            lbl.setFont(new Font("Arial", Font.BOLD, 13));
            header.add(lbl);
        }
        wrapper.add(header, BorderLayout.NORTH);

        // Rows panel
        JPanel rows = new JPanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setBackground(UIHelper.BG_COLOR);

        // Sort: admins first, then cashiers, alphabetically within each group
        List<Models.User> sorted = new ArrayList<>(dm.users.values());
        sorted.sort((a, b) -> {
            int lvl = b.accessLevel.compareTo(a.accessLevel); // Admin before Cashier
            return lvl != 0 ? lvl : a.username.compareTo(b.username);
        });

        for (Models.User u : sorted) {
            JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
            row.setBackground(UIHelper.BUTTON_COLOR);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, UIHelper.SEPARATOR_COLOR),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

            JLabel userLbl = new JLabel(u.username);
            userLbl.setForeground(UIHelper.TEXT_COLOR);
            userLbl.setFont(new Font("Arial", Font.PLAIN, 14));
            row.add(userLbl);

            JLabel accessLbl = new JLabel(u.accessLevel);
            accessLbl.setForeground(u.accessLevel.equals("Admin")
                    ? UIHelper.ACCENT_GREEN : UIHelper.GRAY_TEXT);
            accessLbl.setFont(new Font("Arial", Font.PLAIN, 14));
            row.add(accessLbl);

            JPanel actionCell = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            actionCell.setBackground(UIHelper.BUTTON_COLOR);

            JButton editBtn = UIHelper.createStyledButton("Edit");
            editBtn.setPreferredSize(new Dimension(80, 30));
            editBtn.addActionListener(e -> showEditUserDialog(u.username));
            actionCell.add(editBtn);

            if (!u.accessLevel.equals("Admin")) {
                JButton delBtn = UIHelper.createStyledButton("Delete");
                delBtn.setPreferredSize(new Dimension(80, 30));
                delBtn.setForeground(Color.RED);
                delBtn.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(app,
                            "Delete user '" + u.username + "'?", "Confirm Delete",
                            JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        dm.users.remove(u.username);
                        dm.saveData();
                        app.showAdminPanel();
                    }
                });
                actionCell.add(delBtn);
            }

            row.add(actionCell);
            rows.add(row);
        }

        JScrollPane scroll = new JScrollPane(rows);
        scroll.setBackground(UIHelper.BG_COLOR);
        scroll.getViewport().setBackground(UIHelper.BG_COLOR);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    // ─── Transactions Tab ─────────────────────────────────────────────────────

    /** Pass null cashierFilter to show all transactions (admin view). */
    public JPanel buildTransactionsTab(String cashierFilter) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.setBackground(UIHelper.BG_COLOR);

        // Filter row (admin only)
        if (cashierFilter == null) {
            JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            filterRow.setBackground(UIHelper.BG_COLOR);
            JLabel lbl = new JLabel("Filter by cashier:");
            lbl.setForeground(UIHelper.TEXT_COLOR);
            filterRow.add(lbl);

            List<String> cashiers = new ArrayList<>();
            cashiers.add("All");
            dm.users.values().stream()
                    .filter(u -> u.accessLevel.equals("Cashier"))
                    .map(u -> u.username).forEach(cashiers::add);

            JComboBox<String> combo = new JComboBox<>(cashiers.toArray(new String[0]));
            combo.setBackground(UIHelper.BUTTON_COLOR);
            combo.setForeground(UIHelper.TEXT_COLOR);
            combo.setPreferredSize(new Dimension(160, 28));
            filterRow.add(combo);
            wrapper.add(filterRow, BorderLayout.NORTH);

            JScrollPane tableScroll = buildTransactionTable(null);
            wrapper.add(tableScroll, BorderLayout.CENTER);

            combo.addActionListener(e -> {
                String sel = (String) combo.getSelectedItem();
                wrapper.remove(1);
                wrapper.add(buildTransactionTable("All".equals(sel) ? null : sel), BorderLayout.CENTER);
                wrapper.revalidate();
                wrapper.repaint();
            });
        } else {
            wrapper.add(buildTransactionTable(cashierFilter), BorderLayout.CENTER);
        }

        return wrapper;
    }

    private JScrollPane buildTransactionTable(String cashierFilter) {
        String[] cols = {"#", "Cashier", "Date/Time", "Items", "Total"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<Models.Transaction> source = cashierFilter == null
                ? dm.transactions
                : dm.getTransactionsForCashier(cashierFilter);

        // Most recent first
        source.stream()
                .sorted((a, b) -> Long.compare(b.timestamp, a.timestamp))
                .forEach(tx -> {
                    StringBuilder items = new StringBuilder();
                    for (int i = 0; i < tx.lineItems.size(); i++) {
                        if (i > 0) items.append(", ");
                        Models.TransactionLineItem li = tx.lineItems.get(i);
                        items.append(li.itemName).append(" x").append(li.quantity);
                    }
                    model.addRow(new Object[]{
                            tx.id,
                            tx.cashierUsername,
                            sdf.format(new Date(tx.timestamp)),
                            items.toString(),
                            "₱" + String.format("%.2f", tx.total)
                    });
                });

        JTable table = new JTable(model);
        styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(300);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(UIHelper.BG_COLOR);
        scroll.getViewport().setBackground(UIHelper.BG_COLOR);
        return scroll;
    }

    // ─── New User Dialog ──────────────────────────────────────────────────────

    private void showNewUserDialog() {
        JDialog dlg = new JDialog(app, "New Cashier Account", true);
        dlg.setLayout(new BorderLayout(10, 10));
        dlg.setBackground(UIHelper.BG_COLOR);
        dlg.setSize(360, 260);
        dlg.setLocationRelativeTo(app);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        form.setBackground(UIHelper.BG_COLOR);
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel uLbl = new JLabel("Username:"); uLbl.setForeground(UIHelper.TEXT_COLOR);
        JTextField uField = UIHelper.createStyledTextField(null);

        JLabel pLbl = new JLabel("Password:"); pLbl.setForeground(UIHelper.TEXT_COLOR);
        JPasswordField pField = new JPasswordField();
        pField.setBackground(UIHelper.BG_COLOR);
        pField.setForeground(UIHelper.TEXT_COLOR);
        pField.setCaretColor(UIHelper.TEXT_COLOR);
        pField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIHelper.SEPARATOR_COLOR),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        form.add(uLbl); form.add(uField);
        form.add(pLbl); form.add(pField);
        dlg.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btns.setBackground(UIHelper.BG_COLOR);
        JButton cancel = UIHelper.createStyledButton("Cancel");
        cancel.addActionListener(e -> dlg.dispose());
        JButton create = UIHelper.createStyledButton("Create");
        create.addActionListener(e -> {
            String user = uField.getText().trim();
            String pass = new String(pField.getPassword()).trim();
            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Username and password cannot be empty.");
                return;
            }
            if (dm.users.containsKey(user)) {
                JOptionPane.showMessageDialog(dlg, "Username already exists.");
                return;
            }
            dm.users.put(user, new Models.User(user, pass, "Cashier"));
            dm.saveData();
            dlg.dispose();
            app.showAdminPanel();
        });
        btns.add(cancel); btns.add(create);
        dlg.add(btns, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    // Shows a dialog to edit username, password, and access level
    private void showEditUserDialog(String originalUsername) {
        Models.User user = dm.users.get(originalUsername);
        if (user == null) return;

        boolean isAdmin = user.accessLevel.equals("Admin");

        JDialog dlg = new JDialog(app, "Edit User: " + originalUsername, true);
        dlg.setLayout(new BorderLayout(10, 10));
        dlg.setBackground(UIHelper.BG_COLOR);
        dlg.setSize(400, isAdmin ? 260 : 310);
        dlg.setLocationRelativeTo(app);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 12));
        form.setBackground(UIHelper.BG_COLOR);
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        // Username
        JLabel uLbl = new JLabel("Username:");
        uLbl.setForeground(UIHelper.TEXT_COLOR);
        JTextField uField = UIHelper.createStyledTextField(null);
        uField.setText(originalUsername);
        form.add(uLbl); form.add(uField);

        // Password
        JLabel pLbl = new JLabel("New Password:");
        pLbl.setForeground(UIHelper.TEXT_COLOR);
        JPasswordField pField = new JPasswordField();
        pField.setBackground(UIHelper.BG_COLOR);
        pField.setForeground(UIHelper.TEXT_COLOR);
        pField.setCaretColor(UIHelper.TEXT_COLOR);
        pField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIHelper.SEPARATOR_COLOR),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        JLabel pHint = new JLabel("(leave blank to keep)");
        pHint.setForeground(UIHelper.GRAY_TEXT);
        pHint.setFont(new Font("Arial", Font.ITALIC, 11));
        form.add(pLbl); form.add(pField);
        form.add(new JLabel()); form.add(pHint);

        // Access level (only shown for non-admin accounts)
        JComboBox<String> accessCombo = null;
        if (!isAdmin) {
            JLabel aLbl = new JLabel("Access Level:");
            aLbl.setForeground(UIHelper.TEXT_COLOR);
            accessCombo = new JComboBox<>(new String[]{"Cashier", "Admin"});
            accessCombo.setBackground(UIHelper.BUTTON_COLOR);
            accessCombo.setForeground(UIHelper.TEXT_COLOR);
            accessCombo.setSelectedItem(user.accessLevel);
            form.add(aLbl); form.add(accessCombo);
        }

        dlg.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btns.setBackground(UIHelper.BG_COLOR);

        JButton cancel = UIHelper.createStyledButton("Cancel");
        cancel.addActionListener(ev -> dlg.dispose());

        final JComboBox<String> finalAccessCombo = accessCombo;
        JButton saveBtn = UIHelper.createStyledButton("Save Changes");
        saveBtn.addActionListener(e -> {
            String newUsername = uField.getText().trim();
            String newPass = new String(pField.getPassword()).trim();

            if (newUsername.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Username cannot be empty.");
                return;
            }
            // Username changed — check for collision
            if (!newUsername.equals(originalUsername) && dm.users.containsKey(newUsername)) {
                JOptionPane.showMessageDialog(dlg, "Username '" + newUsername + "' already exists.");
                return;
            }

            // Apply username change: re-key the map entry
            if (!newUsername.equals(originalUsername)) {
                dm.users.remove(originalUsername);
                user.username = newUsername;
                dm.users.put(newUsername, user);
            }

            // Apply password change (only if something was typed)
            if (!newPass.isEmpty()) {
                user.password = newPass;
            }

            // Apply access level change
            if (!isAdmin && finalAccessCombo != null) {
                user.accessLevel = (String) finalAccessCombo.getSelectedItem();
            }

            dm.saveData();
            dlg.dispose();
            app.showAdminPanel();
        });

        btns.add(cancel);
        btns.add(saveBtn);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ─── Table Styling ────────────────────────────────────────────────────────

    private void styleTable(JTable table) {
        table.setBackground(UIHelper.BUTTON_COLOR);
        table.setForeground(UIHelper.TEXT_COLOR);
        table.setGridColor(UIHelper.SEPARATOR_COLOR);
        table.setSelectionBackground(UIHelper.SEPARATOR_COLOR);
        table.setSelectionForeground(UIHelper.TEXT_COLOR);
        table.setRowHeight(32);
        table.getTableHeader().setBackground(UIHelper.BG_COLOR);
        table.getTableHeader().setForeground(UIHelper.TEXT_COLOR);
        table.getTableHeader().setReorderingAllowed(false);
    }

    // ─── Utilities ────────────────────────────────────────────────────────────

    private JPanel wrapInScroll(JPanel grid) {
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBackground(UIHelper.BG_COLOR);
        scroll.getViewport().setBackground(UIHelper.BG_COLOR);
        JPanel w = new JPanel(new BorderLayout());
        w.setBackground(UIHelper.BG_COLOR);
        w.add(scroll, BorderLayout.CENTER);
        return w;
    }
}