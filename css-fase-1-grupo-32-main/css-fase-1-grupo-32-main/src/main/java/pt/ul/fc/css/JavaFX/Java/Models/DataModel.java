package pt.ul.fc.css.JavaFX.Java.Models;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.File;
import java.util.List;

public class DataModel {
    private final ObservableList<User> userList = FXCollections.observableArrayList();

    public ObservableList<User> getUserList() {
        return userList;
    }

    private final ObjectProperty<User> currentUser = new SimpleObjectProperty<>(null);

    public ObjectProperty<User> currentUserProperty() {
        return currentUser;
    }

    public final User getCurrentUser() {
        return currentUserProperty().get();
    }

    public final void setCurrentUser(User user) {
        currentUserProperty().set(user);
    }

    private final ObjectProperty<Long> currentRestaurantId = new SimpleObjectProperty<>(0L);

    public ObjectProperty<Long> currentRestaurantIdProperty() {
        return currentRestaurantId;
    }

    public final Long getCurrentRestaurantId() {
        return currentRestaurantIdProperty().get();
    }

    public final void setCurrentRestaurantId(Long id) {
        currentRestaurantIdProperty().set(id);
    }

    private final ObjectProperty<Long> currentMenuId = new SimpleObjectProperty<>(0L);

    public ObjectProperty<Long> currentMenuIdProperty() {
        return currentMenuId;
    }

    public final Long getCurrentMenuId() {
        return currentMenuIdProperty().get();
    }

    public final void setCurrentMenuId(Long id) {
        currentMenuIdProperty().set(id);
    }

    private final ObjectProperty<Long> currentProductId = new SimpleObjectProperty<>(0L);

    public ObjectProperty<Long> currentProductIdProperty() {
        return currentProductId;
    }

    public final Long getCurrentProductId() {
        return currentProductIdProperty().get();
    }

    public final void setCurrentProductId(Long id) {
        currentProductIdProperty().set(id);
    }

    public void setUserList(List<User> users) {
        userList.setAll(users);
    }

    public void loadData(File file) {
        // mock
    }

    public void logout() {
        setCurrentUser(null);
        setCurrentRestaurantId(0L);
        setCurrentMenuId(0L);
        setCurrentProductId(0L);
    }

    public void saveData(File file) {
        // mock
    }
}

