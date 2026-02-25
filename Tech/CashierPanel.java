import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class CashierPanel {

    private final TechbrosPCExpress app;
    private final DataManager dm;
    private final Map<Integer, Models.CartItem> cart;

    public CashierPanel(TechbrosPCExpress app, DataManager dm, Map<Integer, Models.CartItem> cart) {
        this.app  = app;
        this.dm   = dm;
        this.cart = cart;
    }

    // ─── Main Panel ──────────────────────────────────────────────────────────

    public JPanel build() {
        int screenHeight = app.getHeight();
        int screenWidth  = app.getWidth();
        int headerHeight = (int) (screenHeight * 0.2);

        JPanel root = new JPanel(null);
        root.setBackground(UIHelper.BG_COLOR);

        UIHelper.addHeader(root, headerHeight, screenWidth, () -> app.logout());
        addCashierHeaderButtons(root, headerHeight, screenWidth);

        // Tabbed pane fills remaining screen (product categories + My Transactions)
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UIHelper.BG_COLOR);
        tabs.setForeground(UIHelper.TEXT_COLOR);
        tabs.setBounds(0, headerHeight, screenWidth, screenHeight - headerHeight);

        for (Models.Category cat : dm.categories) {
            tabs.addTab(cat.name, buildItemsGrid(cat.id));
        }

        // My Transactions tab
        AdminPanel ap = new AdminPanel(app, dm);
        tabs.addTab("My Transactions", ap.buildTransactionsTab(app.getCurrentUser().username));

        root.add(tabs);
        return root;
    }

    // ─── Header Buttons ───────────────────────────────────────────────────────

    private void addCashierHeaderButtons(JPanel root, int headerHeight, int screenWidth) {
        // Cart button with badge
        JButton cartBtn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int count = cart.values().stream().mapToInt(ci -> ci.quantity).sum();
                if (count > 0) {
                    g.setColor(UIHelper.CART_BADGE_COLOR);
                    g.fillOval(getWidth() - 25, 5, 20, 20);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Arial", Font.BOLD, 12));
                    String s = String.valueOf(count);
                    FontMetrics fm = g.getFontMetrics();
                    g.drawString(s,
                            getWidth() - 25 + (20 - fm.stringWidth(s)) / 2,
                            5 + (20 + fm.getAscent()) / 2 - 2);
                }
            }
        };
        cartBtn.setText("Cart");
        cartBtn.setBackground(UIHelper.BUTTON_COLOR);
        cartBtn.setForeground(UIHelper.TEXT_COLOR);
        cartBtn.setFocusPainted(false);
        cartBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIHelper.SEPARATOR_COLOR),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)));
        cartBtn.setBounds(screenWidth - 140, 20, 110, 30);
        cartBtn.addActionListener(e -> {
            if (cart.isEmpty()) JOptionPane.showMessageDialog(app, "Cart is empty!");
            else showCartDialog();
        });
        cartBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { cartBtn.setBackground(UIHelper.SEPARATOR_COLOR); }
            public void mouseExited(MouseEvent e)  { cartBtn.setBackground(UIHelper.BUTTON_COLOR); }
        });
        root.add(cartBtn);
    }

    // ─── Items Grid ───────────────────────────────────────────────────────────

    private JPanel buildItemsGrid(int categoryId) {
        int cardMaxH = app.getHeight() / 4;

        JPanel grid = new JPanel(new GridLayout(0, 4, 10, 10));
        grid.setBackground(UIHelper.BG_COLOR);

        List<Models.Item> catItems = new ArrayList<>();
        for (Models.Item item : dm.items) {
            if (item.categoryId == categoryId) catItems.add(item);
        }

        for (Models.Item item : catItems) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(UIHelper.BUTTON_COLOR);
            card.setBorder(BorderFactory.createLineBorder(UIHelper.SEPARATOR_COLOR, 2));
            card.setPreferredSize(new Dimension(200, Math.min(260, cardMaxH)));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, cardMaxH));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Details (NORTH ~20% of card)
            int detailH = Math.max(56, cardMaxH / 5);
            JPanel details = new JPanel();
            details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
            details.setBackground(UIHelper.BUTTON_COLOR);
            details.setPreferredSize(new Dimension(200, detailH));

            JLabel nameLbl = new JLabel(item.name);
            nameLbl.setForeground(UIHelper.TEXT_COLOR);
            nameLbl.setFont(new Font("Arial", Font.BOLD, 13));
            nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            details.add(Box.createVerticalStrut(6));
            details.add(nameLbl);

            JLabel priceLbl = new JLabel("₱" + String.format("%.2f", item.price));
            priceLbl.setForeground(UIHelper.TEXT_COLOR);
            priceLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            details.add(priceLbl);

            JLabel stockLbl = new JLabel("Stock: " + item.stock);
            stockLbl.setForeground(item.stock > 0 ? UIHelper.TEXT_COLOR : Color.RED);
            stockLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            details.add(stockLbl);

            card.add(details, BorderLayout.NORTH);

            // Image (CENTER)
            String[] imgHolder = { item.imageBase64 };
            JPanel imgPanel = UIHelper.createImagePanel(imgHolder);
            imgPanel.setBackground(UIHelper.BG_COLOR);
            card.add(imgPanel, BorderLayout.CENTER);

            // Click
            MouseAdapter hover = new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (item.stock > 0) addToCart(item);
                    else JOptionPane.showMessageDialog(app, "Item out of stock!");
                }
                public void mouseEntered(MouseEvent e) {
                    card.setBackground(UIHelper.SEPARATOR_COLOR);
                    details.setBackground(UIHelper.SEPARATOR_COLOR);
                }
                public void mouseExited(MouseEvent e) {
                    card.setBackground(UIHelper.BUTTON_COLOR);
                    details.setBackground(UIHelper.BUTTON_COLOR);
                }
            };
            card.addMouseListener(hover);
            imgPanel.addMouseListener(hover);
            details.addMouseListener(hover);

            grid.add(card);
        }

        // Wrap grid at the top so cards don't stretch to fill all vertical space
        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(UIHelper.BG_COLOR);
        gridWrapper.add(grid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridWrapper);
        scroll.setBackground(UIHelper.BG_COLOR);
        scroll.getViewport().setBackground(UIHelper.BG_COLOR);
        JPanel w = new JPanel(new BorderLayout());
        w.setBackground(UIHelper.BG_COLOR);
        w.add(scroll, BorderLayout.CENTER);
        return w;
    }

    // ─── Cart ─────────────────────────────────────────────────────────────────

    public void addToCart(Models.Item item) {
        if (cart.containsKey(item.id)) {
            Models.CartItem ci = cart.get(item.id);
            if (ci.quantity < item.stock) ci.quantity++;
            else { JOptionPane.showMessageDialog(app, "Cannot exceed available stock!"); return; }
        } else {
            cart.put(item.id, new Models.CartItem(item, 1));
        }
        app.refreshCashierPanel();
    }

    public void showCartDialog() {
        JDialog dlg = new JDialog(app, "Shopping Cart", true);
        dlg.setLayout(new BorderLayout(10, 10));
        dlg.setBackground(UIHelper.BG_COLOR);
        dlg.setSize(640, 520);
        dlg.setLocationRelativeTo(app);

        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(UIHelper.BG_COLOR);

        double[] total = {0};

        for (Models.CartItem ci : cart.values()) {
            total[0] += ci.item.price * ci.quantity;

            JPanel row = new JPanel(new BorderLayout(5, 5));
            row.setBackground(UIHelper.BUTTON_COLOR);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIHelper.SEPARATOR_COLOR),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

            // Left info
            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setBackground(UIHelper.BUTTON_COLOR);
            JLabel nameLbl = new JLabel(ci.item.name);
            nameLbl.setForeground(UIHelper.TEXT_COLOR);
            nameLbl.setFont(new Font("Arial", Font.BOLD, 14));
            JLabel priceLbl = new JLabel("₱" + String.format("%.2f", ci.item.price));
            priceLbl.setForeground(UIHelper.GRAY_TEXT);
            info.add(nameLbl); info.add(priceLbl);
            row.add(info, BorderLayout.WEST);

            // Right: qty controls + subtotal + remove
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
            right.setBackground(UIHelper.BUTTON_COLOR);

            JButton minusBtn = UIHelper.createStyledButton("-");
            minusBtn.setPreferredSize(new Dimension(38, 30));
            minusBtn.addActionListener(e -> {
                if (ci.quantity > 1) { ci.quantity--; dlg.dispose(); showCartDialog(); }
            });
            right.add(minusBtn);

            JLabel qtyLbl = new JLabel(String.valueOf(ci.quantity));
            qtyLbl.setForeground(UIHelper.TEXT_COLOR);
            qtyLbl.setFont(new Font("Arial", Font.BOLD, 15));
            qtyLbl.setPreferredSize(new Dimension(36, 30));
            qtyLbl.setHorizontalAlignment(SwingConstants.CENTER);
            right.add(qtyLbl);

            JButton plusBtn = UIHelper.createStyledButton("+");
            plusBtn.setPreferredSize(new Dimension(38, 30));
            plusBtn.addActionListener(e -> {
                if (ci.quantity < ci.item.stock) { ci.quantity++; dlg.dispose(); showCartDialog(); }
                else JOptionPane.showMessageDialog(dlg, "Cannot exceed stock!");
            });
            right.add(plusBtn);

            JLabel sub = new JLabel("₱" + String.format("%.2f", ci.item.price * ci.quantity));
            sub.setForeground(UIHelper.TEXT_COLOR);
            sub.setFont(new Font("Arial", Font.BOLD, 14));
            sub.setPreferredSize(new Dimension(90, 30));
            sub.setHorizontalAlignment(SwingConstants.RIGHT);
            right.add(sub);

            JButton removeBtn = UIHelper.createStyledButton("Remove");
            removeBtn.setPreferredSize(new Dimension(80, 30));
            removeBtn.addActionListener(e -> {
                cart.remove(ci.item.id);
                dlg.dispose();
                if (!cart.isEmpty()) showCartDialog();
                else app.refreshCashierPanel();
            });
            right.add(removeBtn);
            row.add(right, BorderLayout.EAST);

            itemsPanel.add(row);
            itemsPanel.add(Box.createVerticalStrut(5));
        }

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBackground(UIHelper.BG_COLOR);
        scroll.getViewport().setBackground(UIHelper.BG_COLOR);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dlg.add(scroll, BorderLayout.CENTER);

        // Bottom
        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setBackground(UIHelper.BG_COLOR);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel totalLbl = new JLabel("TOTAL: ₱" + String.format("%.2f", total[0]));
        totalLbl.setForeground(UIHelper.TEXT_COLOR);
        totalLbl.setFont(new Font("Arial", Font.BOLD, 24));
        bottom.add(totalLbl, BorderLayout.WEST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setBackground(UIHelper.BG_COLOR);

        JButton clearBtn = UIHelper.createStyledButton("Clear Cart");
        clearBtn.setPreferredSize(new Dimension(120, 40));
        clearBtn.addActionListener(e -> { cart.clear(); dlg.dispose(); app.refreshCashierPanel(); });
        btnRow.add(clearBtn);

        JButton checkoutBtn = UIHelper.createStyledButton("Checkout");
        checkoutBtn.setPreferredSize(new Dimension(120, 40));
        double finalTotal = total[0];
        checkoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(dlg,
                    "Confirm purchase of ₱" + String.format("%.2f", finalTotal) + "?",
                    "Checkout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                // Record transaction
                List<Models.TransactionLineItem> lineItems = new ArrayList<>();
                for (Models.CartItem ci : cart.values()) {
                    lineItems.add(new Models.TransactionLineItem(
                            ci.item.name, ci.item.price, ci.quantity));
                    ci.item.stock -= ci.quantity;
                }
                Models.Transaction tx = new Models.Transaction(
                        dm.nextTransactionId++,
                        app.getCurrentUser().username,
                        System.currentTimeMillis(),
                        lineItems,
                        finalTotal);
                dm.transactions.add(tx);
                dm.saveData();
                cart.clear();
                dlg.dispose();
                JOptionPane.showMessageDialog(app, "Purchase completed! Transaction #" + tx.id);
                app.refreshCashierPanel();
            }
        });
        btnRow.add(checkoutBtn);
        bottom.add(btnRow, BorderLayout.EAST);

        dlg.add(bottom, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }
}