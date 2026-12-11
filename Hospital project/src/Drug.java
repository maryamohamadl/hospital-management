public class Drug {
    int id;
    String name;
    double price;
    int stock;
    String category;

    Drug(int id, String name, double price, int stock, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
    }

    @Override
    public String toString() {
        return "Drug ID: " + id + "| Name: " + name + "| Price: " + price + "| Stock: " + stock + "| Category: " + category;
    }
}