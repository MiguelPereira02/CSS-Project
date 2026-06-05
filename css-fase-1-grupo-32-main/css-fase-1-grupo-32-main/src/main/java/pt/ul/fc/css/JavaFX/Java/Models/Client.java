package pt.ul.fc.css.JavaFX.Java.Models;

public class Client extends User {
    public Client(long id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String toString() {
        return "Client: " + getName();
    }
}
