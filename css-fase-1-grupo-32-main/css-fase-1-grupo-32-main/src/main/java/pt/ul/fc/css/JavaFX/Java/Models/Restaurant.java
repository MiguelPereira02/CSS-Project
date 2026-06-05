package pt.ul.fc.css.JavaFX.Java.Models;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ListProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import pt.ul.fc.css.tascaeats.Enums.CuisineType;

public class Restaurant {

    private final long id;
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty nif = new SimpleStringProperty();
    private final BooleanProperty open = new SimpleBooleanProperty();
    private final ObjectProperty<CuisineType> cuisineType = new SimpleObjectProperty<>();
    private final ObjectProperty<Menu> menu = new SimpleObjectProperty<>();
    private final ListProperty<SubOrder> subOrders = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final ListProperty<Review> reviews = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final ObjectProperty<Address> address = new SimpleObjectProperty<>();

    public Restaurant(long id, String name, String nif, boolean open, Menu menu, Address address,
            CuisineType cuisineType) {
        this.id = id;
        setName(name);
        setNif(nif);
        setOpen(open);
        setMenu(menu);
        setAddress(address);
        setCuisineType(cuisineType);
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

    public String getNif() {
        return nif.get();
    }

    public void setNif(String nif) {
        this.nif.set(nif);
    }

    public StringProperty nifProperty() {
        return nif;
    }

    public boolean isOpen() {
        return open.get();
    }

    public void setOpen(boolean open) {
        this.open.set(open);
    }

    public BooleanProperty openProperty() {
        return open;
    }

    public CuisineType getCuisineType() {
        return cuisineType.get();
    }

    public void setCuisineType(CuisineType cuisineType) {
        this.cuisineType.set(cuisineType);
    }

    public ObjectProperty<CuisineType> cuisineTypeProperty() {
        return cuisineType;
    }

    public Menu getMenu() {
        return menu.get();
    }

    public void setMenu(Menu menu) {
        this.menu.set(menu);
    }

    public ObjectProperty<Menu> menuProperty() {
        return menu;
    }

    public void addSubOrder(SubOrder subOrder) {
        this.subOrders.get().add(subOrder);
    }

    public void removeSubOrder(SubOrder subOrder) {
        this.subOrders.get().remove(subOrder);
    }

    public ListProperty<SubOrder> subOrdersProperty() {
        return subOrders;
    }

    public Address getAddress() {
        return address.get();
    }

    public void setAddress(Address address) {
        this.address.set(address);
    }

    public ObjectProperty<Address> addressProperty() {
        return address;
    }

    public ListProperty<Review> reviewsProperty() {
        return reviews;
    }

    public void addReview(Review review) {
        this.reviews.get().add(review);
    }

    public void removeReview(Review review) {
        this.reviews.get().remove(review);
    }

    @Override
    public String toString() {
        return getName();
    }
}
