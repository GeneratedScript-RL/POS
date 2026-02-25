import java.io.*;
import java.nio.file.*;
import java.util.*;

public class DataManager {

    private static final String DATA_FILE = "data.txt";

    public Map<String, Models.User> users = new HashMap<>();
    public List<Models.Category> categories = new ArrayList<>();
    public List<Models.Item> items = new ArrayList<>();
    public List<Models.Transaction> transactions = new ArrayList<>();

    public int nextCategoryId = 1;
    public int nextItemId = 1;
    public int nextTransactionId = 1;

    public DataManager() {
        loadData();
    }

    // ─── Load ────────────────────────────────────────────────────────────────

    public void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            users.put("admin", new Models.User("admin", "admin123", "Admin"));
            users.put("cashier", new Models.User("cashier", "cashier123", "Cashier"));
            categories.add(new Models.Category(nextCategoryId++, "General"));
            saveData();
            return;
        }

        try {
            List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));
            String section = "";
            StringBuilder multilineBuffer = new StringBuilder();
            boolean inMultiline = false;

            for (String rawLine : lines) {
                String line = inMultiline ? rawLine : rawLine.trim();
                if (!inMultiline && line.isEmpty()) continue;

                if (line.equals("[USERS]"))        { section = "USERS";        inMultiline = false; }
                else if (line.equals("[CATEGORIES]")) { section = "CATEGORIES";  inMultiline = false; }
                else if (line.equals("[ITEMS]"))      { section = "ITEMS";        inMultiline = false; }
                else if (line.equals("[TRANSACTIONS]")){ section = "TRANSACTIONS"; inMultiline = false; }
                else if (section.equals("USERS")) {
                    parseUserLine(line);
                } else if (section.equals("CATEGORIES")) {
                    parseCategoryLine(line);
                } else if (section.equals("ITEMS")) {
                    if (inMultiline) {
                        multilineBuffer.append(rawLine);
                        if (rawLine.endsWith("||")) {
                            String full = multilineBuffer.toString();
                            parseItemLine(full.substring(0, full.length() - 3));
                            multilineBuffer = new StringBuilder();
                            inMultiline = false;
                        }
                    } else {
                        if (line.endsWith("||")) {
                            // Single-line item with ||| terminator
                            parseItemLine(line.substring(0, line.length() - 3));
                        } else if (line.contains("||")) {
                            // Start of multiline item (||| not at end)
                            multilineBuffer = new StringBuilder(line);
                            inMultiline = true;
                        } else {
                            parseItemLine(line);
                        }
                    }
                } else if (section.equals("TRANSACTIONS")) {
                    parseTransactionLine(line);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void parseUserLine(String line) {
        String[] p = line.split("\\|");
        if (p.length == 3) {
            users.put(p[0], new Models.User(p[0], p[1], p[2]));
        }
    }

    private void parseCategoryLine(String line) {
        String[] p = line.split("\\|");
        if (p.length == 2) {
            int id = Integer.parseInt(p[0]);
            categories.add(new Models.Category(id, p[1]));
            if (id >= nextCategoryId) nextCategoryId = id + 1;
        }
    }

    private void parseItemLine(String line) {
        String[] p = line.split("\\|", 6);
        if (p.length >= 5) {
            int id = Integer.parseInt(p[0]);
            String img = p.length == 6 ? p[5] : "";
            items.add(new Models.Item(id, p[1], Integer.parseInt(p[2]),
                    Double.parseDouble(p[3]), Integer.parseInt(p[4]), img));
            if (id >= nextItemId) nextItemId = id + 1;
        }
    }

    // Transaction line format:
    //   id|cashier|timestamp|total|itemName:price:qty~itemName:price:qty~...
    private void parseTransactionLine(String line) {
        String[] p = line.split("\\|", 5);
        if (p.length < 4) return;
        try {
            int id = Integer.parseInt(p[0]);
            String cashier = p[1];
            long ts = Long.parseLong(p[2]);
            double total = Double.parseDouble(p[3]);
            List<Models.TransactionLineItem> lineItems = new ArrayList<>();
            if (p.length == 5 && !p[4].isEmpty()) {
                for (String seg : p[4].split("~")) {
                    String[] ip = seg.split(":");
                    if (ip.length == 3) {
                        lineItems.add(new Models.TransactionLineItem(
                                ip[0], Double.parseDouble(ip[1]), Integer.parseInt(ip[2])));
                    }
                }
            }
            transactions.add(new Models.Transaction(id, cashier, ts, lineItems, total));
            if (id >= nextTransactionId) nextTransactionId = id + 1;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ─── Save ────────────────────────────────────────────────────────────────

    public void saveData() {
        try {
            StringBuilder sb = new StringBuilder();

            sb.append("[USERS]\n");
            for (Models.User u : users.values()) {
                sb.append(u.username).append("|").append(u.password).append("|")
                  .append(u.accessLevel).append("\n");
            }
            sb.append("\n");

            sb.append("[CATEGORIES]\n");
            for (Models.Category c : categories) {
                sb.append(c.id).append("|").append(c.name).append("\n");
            }
            sb.append("\n");

            sb.append("[ITEMS]\n");
            for (Models.Item item : items) {
                sb.append(item.id).append("|").append(item.name).append("|")
                  .append(item.categoryId).append("|").append(item.price).append("|")
                  .append(item.stock).append("|")
                  .append(item.imageBase64 != null ? item.imageBase64 : "")
                  .append("|||\n");
            }
            sb.append("\n");

            sb.append("[TRANSACTIONS]\n");
            for (Models.Transaction tx : transactions) {
                StringBuilder lineItemsSb = new StringBuilder();
                for (int i = 0; i < tx.lineItems.size(); i++) {
                    Models.TransactionLineItem li = tx.lineItems.get(i);
                    if (i > 0) lineItemsSb.append("~");
                    lineItemsSb.append(li.itemName).append(":").append(li.price)
                               .append(":").append(li.quantity);
                }
                sb.append(tx.id).append("|").append(tx.cashierUsername).append("|")
                  .append(tx.timestamp).append("|").append(tx.total).append("|")
                  .append(lineItemsSb).append("\n");
            }

            Files.write(Paths.get(DATA_FILE), sb.toString().getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    public Models.Category getCategoryById(int id) {
        return categories.stream().filter(c -> c.id == id).findFirst().orElse(null);
    }

    public List<Models.Transaction> getTransactionsForCashier(String username) {
        List<Models.Transaction> result = new ArrayList<>();
        for (Models.Transaction tx : transactions) {
            if (tx.cashierUsername.equals(username)) result.add(tx);
        }
        return result;
    }
}