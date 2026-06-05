package pt.ul.fc.css.JavaFX.Java.Models;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public abstract class User {

    private final long id;
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty password = new SimpleStringProperty();

    public User(long id, String name, String password) {
        this.id = id;
        setName(name);
        setPassword(password);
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

    public String getPassword() {
        return password.get();
    }

    public void setPassword(String password) {
        this.password.set(password);
    }

    public StringProperty nameProperty() {
        return name;
    }

    public StringProperty passwordProperty() {
        return password;
    }

}
