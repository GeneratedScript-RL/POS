import java.util.List;

public class Models {

    public static class User {
        public String username;
        public String password;
        public String accessLevel; // "Admin" or "Cashier"

        public User(String username, String password, String accessLevel) {
            this.username = username;
            this.password = password;
            this.accessLevel = accessLevel;
        }
    }

    public static class Category {
        public int id;
        public String name;

        public Category(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static class Item {
        public int id;
        public String name;
        public int categoryId;
        public double price;
        public int stock;
        public String imageBase64;

        public Item(int id, String name, int categoryId, double price, int stock, String imageBase64) {
            this.id = id;
            this.name = name;
            this.categoryId = categoryId;
            this.price = price;
            this.stock = stock;
            this.imageBase64 = imageBase64;
        }
    }

    public static class CartItem {
        public Item item;
        public int quantity;

        public CartItem(Item item, int quantity) {
            this.item = item;
            this.quantity = quantity;
        }
    }

    public static class TransactionLineItem {
        public String itemName;
        public double price;
        public int quantity;

        public TransactionLineItem(String itemName, double price, int quantity) {
            this.itemName = itemName;
            this.price = price;
            this.quantity = quantity;
        }
    }

    public static class Transaction {
        public int id;
        public String cashierUsername;
        public long timestamp; // epoch millis
        public List<TransactionLineItem> lineItems;
        public double total;

        public Transaction(int id, String cashierUsername, long timestamp,
                List<TransactionLineItem> lineItems, double total) {
            this.id = id;
            this.cashierUsername = cashierUsername;
            this.timestamp = timestamp;
            this.lineItems = lineItems;
            this.total = total;
        }
    }
}