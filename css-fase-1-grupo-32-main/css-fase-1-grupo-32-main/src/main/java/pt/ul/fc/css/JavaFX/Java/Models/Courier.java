package pt.ul.fc.css.JavaFX.Java.Models;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class Courier extends User {

    private final BooleanProperty available = new SimpleBooleanProperty();

    public Courier(long id, String name, String password, boolean available) {
        super(id, name, password);
        setAvailable(available);
    }

    public void setAvailable(boolean available) {
        this.available.set(available);
    }

    public BooleanProperty availableProperty() {
        return available;
    }

    @Override
    public String toString() {
        return getName() + " (" + (available.get() ? "Available" : "Not Available") + ")";
    }
}
