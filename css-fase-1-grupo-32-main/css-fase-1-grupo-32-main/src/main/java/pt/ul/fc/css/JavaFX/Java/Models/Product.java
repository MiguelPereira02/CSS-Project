package pt.ul.fc.css.JavaFX.Java.Models;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import pt.ul.fc.css.tascaeats.Enums.ProductCategory;

public class Product {

    private final long id;
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final BooleanProperty available = new SimpleBooleanProperty();
    private final DoubleProperty price = new SimpleDoubleProperty();
    private final ObjectProperty<ProductCategory> category = new SimpleObjectProperty<>();

    public Product(long id, String name, String description, boolean available, double price,
            ProductCategory category) {
        this.id = id;
        setName(name);
        setDescription(description);
        setAvailable(available);
        setPrice(price);
        setCategory(category);
    }

    public long getId() {
        return id;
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

    public boolean isAvailable() {
        return available.get();
    }

    public void setAvailable(boolean available) {
        this.available.set(available);
    }

    public BooleanProperty availableProperty() {
        return available;
    }

    public double getPrice() {
        return price.get();
    }

    public void setPrice(double price) {
        this.price.set(price);
    }

    public DoubleProperty priceProperty() {
        return price;
    }

    public ProductCategory getCategory() {
        return category.get();
    }

    public void setCategory(ProductCategory category) {
        this.category.set(category);
    }

    public ObjectProperty<ProductCategory> categoryProperty() {
        return category;
    }

    @Override
    public String toString() {
        return getName();
    }
}
