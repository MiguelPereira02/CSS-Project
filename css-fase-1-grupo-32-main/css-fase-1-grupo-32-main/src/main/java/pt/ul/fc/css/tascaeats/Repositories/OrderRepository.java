package pt.ul.fc.css.tascaeats.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.Entities.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsBySubOrdersId(Long subOrderId);

    java.util.List<Order> findByCourierId(Long courierId);

    @org.springframework.data.jpa.repository.Query("SELECT o.courierId FROM Order o JOIN o.subOrders s WHERE s.restaurant.id = :restaurantId AND o.courierId IS NOT NULL GROUP BY o.courierId ORDER BY COUNT(o) DESC")
    java.util.List<Long> findTopCourierIdForRestaurant(@org.springframework.data.repository.query.Param("restaurantId") Long restaurantId);

    @org.springframework.data.jpa.repository.Query("SELECT o.client FROM Order o WHERE o.date >= :start AND o.date <= :end GROUP BY o.client ORDER BY COUNT(o) DESC")
    java.util.List<pt.ul.fc.css.tascaeats.Entities.Client> findTopClientInInterval(@org.springframework.data.repository.query.Param("start") java.time.LocalDate start, @org.springframework.data.repository.query.Param("end") java.time.LocalDate end);
}
