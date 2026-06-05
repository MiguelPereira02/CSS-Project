package pt.ul.fc.css.tascaeats.Entities;

import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

@Entity
public class Admin extends User {

    @OneToMany(mappedBy = "admin")
    private List<Restaurant> restaurants;

    public Admin() {
        super();
    }

    public Admin(String name, String password, List<Restaurant> restaurants) {
        super(name, password);
        this.restaurants = restaurants;
    }

    public List<Restaurant> getRestaurants() {
        return restaurants;
    }

    public void setRestaurants(List<Restaurant> restaurants) {
        this.restaurants = restaurants;
    }
}
