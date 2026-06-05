package pt.ul.fc.css.tascaeats.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.ul.fc.css.tascaeats.Entities.SubOrder;

public interface SubOrderRepository extends JpaRepository<SubOrder, Long> {
    boolean existsByProductsId(Long productId);
    java.util.List<SubOrder> findByRestaurantId(Long restaurantId);

    @org.springframework.data.jpa.repository.Query("SELECT p FROM SubOrder s JOIN s.products p WHERE s.restaurant.id = :restaurantId GROUP BY p ORDER BY COUNT(p) DESC")
    java.util.List<pt.ul.fc.css.tascaeats.Entities.Product> findMostRequestedProductsByRestaurant(@org.springframework.data.repository.query.Param("restaurantId") Long restaurantId);
}
