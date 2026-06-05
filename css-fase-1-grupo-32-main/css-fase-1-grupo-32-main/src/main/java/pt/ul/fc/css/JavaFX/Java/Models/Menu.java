package pt.ul.fc.css.JavaFX.Java.Models;

import java.util.List;

import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;

public class Menu {

    private final long id;
    private final StringProperty name = new SimpleStringProperty();
    private final ListProperty<Product> products = new SimpleListProperty<>(FXCollections.observableArrayList());

    public Menu(long id, String name, List<Product> products) {
        this.id = id;
        setName(name);
        setProducts(products);
    }

    public void setProducts(List<Product> products) {
        this.products.set(FXCollections.observableArrayList(products));
    }

    public List<Product> getProducts() {
        return products.get();
    }

    public ListProperty<Product> productsProperty() {
        return products;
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

    @Override
    public String toString() {
        return getName();
    }
}
