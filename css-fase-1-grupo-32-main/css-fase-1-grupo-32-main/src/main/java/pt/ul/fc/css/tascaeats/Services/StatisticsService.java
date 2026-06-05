package pt.ul.fc.css.tascaeats.Services;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pt.ul.fc.css.tascaeats.Entities.*;
import pt.ul.fc.css.tascaeats.Repositories.*;

@Service
@org.springframework.transaction.annotation.Transactional(readOnly = true)
public class StatisticsService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SubOrderRepository subOrderRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    public Double getAverageCashChange() {
        Double avg = paymentRepository.getAverageCashChange();
        return avg != null ? avg : 0.0;
    }

    public Product getMostRequestedProductInRestaurant(long restaurantId) {
        List<Product> products = subOrderRepository.findMostRequestedProductsByRestaurant(restaurantId);
        return products.isEmpty() ? null : products.get(0);
    }

    public User getTopCourierForRestaurant(long restaurantId) {
        List<Long> couriers = orderRepository.findTopCourierIdForRestaurant(restaurantId);
        if (couriers.isEmpty()) {
            return null;
        }

        Long courierId = couriers.get(0);
        return userRepository.findById(courierId).orElse(null);
    }

    public Restaurant getMostPopularRestaurantInFranchise(String franchiseName) {
        List<Restaurant> rests = restaurantRepository.findMostPopularByFranchiseName(franchiseName);
        return rests.isEmpty() ? null : rests.get(0);
    }

    public Client getTopClientInInterval(LocalDate start, LocalDate end) {
        List<Client> clients = orderRepository.findTopClientInInterval(start, end);
        return clients.isEmpty() ? null : clients.get(0);
    }
}
