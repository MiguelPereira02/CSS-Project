package pt.ul.fc.css.JavaFX.Java.Models;

import javafx.beans.property.StringProperty;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Admin extends User {

    private final ListProperty<Restaurant> restaurants = new SimpleListProperty<>(FXCollections.observableArrayList());

    public Admin(long id, String name, String password) {
        super(id, name, password);
        setRestaurants(restaurants);
    }

    public long getId() {
        return super.getId();
    }

    public StringProperty getNameProperty() {
        return super.nameProperty();
    }

    public String getName() {
        return super.getName();
    }

    public void setName(String name) {
        super.setName(name);
    }

    public String getPassword() {
        return super.getPassword();
    }

    public void setPassword(String password) {
        super.setPassword(password);
    }

    public ObservableList<Restaurant> getRestaurants() {
        return restaurants.get();
    }

    public ListProperty<Restaurant> restaurantsProperty() {
        return restaurants;
    }

    public void setRestaurants(ObservableList<Restaurant> restaurants) {
        this.restaurants.set(restaurants);
    }

    @Override
    public String toString() {
        return "Admin: " + getName();
    }
}
