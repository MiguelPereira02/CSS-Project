package pt.ul.fc.css.JavaFX.Java.Models;

import java.util.List;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ListProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;

public class SubOrder {

    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final DoubleProperty price = new SimpleDoubleProperty();
    private final ListProperty<Product> products = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final ObjectProperty<OrderStatus> status = new SimpleObjectProperty<>();

    public SubOrder(String name, String description, List<Product> products) {
        setName(name);
        setDescription(description);
        setProducts(products);
        setPrice(calculateTotalPrice());
        setStatus(OrderStatus.CREATED);
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public StringProperty nameProperty() {
        return name;
    }

    public String getDescription() {
        return description.get();
    }

    public void setDescription(String description) {
        this.description.set(description);
    }

    public StringProperty descriptionProperty() {
        return description;
    }

    public double getPrice() {
        return price.get();
    }

    private void setPrice(double price) {
        this.price.set(price);
    }

    public DoubleProperty priceProperty() {
        return price;
    }

    private double calculateTotalPrice() {
        double total = 0.0;
        if (products.get() != null) {
            for (Product product : products.get()) {
                total += product.getPrice();
            }
        }
        return total;
    }

    public List<Product> getProducts() {
        return products.get();
    }

    public void setProducts(List<Product> products) {
        this.products.set(FXCollections.observableArrayList(products));
        setPrice(calculateTotalPrice());
    }

    public void addProduct(Product product) {
        this.products.get().add(product);
        setPrice(calculateTotalPrice());
    }

    public void removeProduct(Product product) {
        this.products.get().remove(product);
        setPrice(calculateTotalPrice());
    }

    public ListProperty<Product> productsProperty() {
        return products;
    }

    public OrderStatus getStatus() {
        return status.get();
    }

    public void setStatus(OrderStatus status) {
        this.status.set(status);
    }

    public ObjectProperty<OrderStatus> statusProperty() {
        return status;
    }

}
