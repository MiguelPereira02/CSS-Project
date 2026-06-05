package pt.ul.fc.css.tascaeats.Entities;

import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;

/**
 * Entidade que representa a parte de uma encomenda relativa a um restaurante
 * específico.
 * Permite que cada restaurante tenha o seu próprio estado e tempo de
 * preparação.
 */
@Entity
public class SubOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = true)
    private Order order;

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @ManyToMany
    private List<Product> products;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private float price; // Usando float para manter consistência com o Order

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    public SubOrder() {
    }

    public SubOrder(Client client, Restaurant restaurant, List<Product> products, OrderStatus status) {
        this.client = client;
        this.restaurant = restaurant;
        this.products = products;
        this.status = status;
        this.price = calculateTotal();
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    private float calculateTotal() {
        float total = 0;
        if (products != null) {
            for (Product p : products) {
                total += p.getPrice();
            }
        }
        return total;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public void updatePrice() {
        this.price = calculateTotal();
    }

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
