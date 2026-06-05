package pt.ul.fc.css.delivery.Repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.delivery.Entities.Delivery;
import pt.ul.fc.css.delivery.Enums.DeliveryStatus;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByCourierId(Long courierId);
    
    List<Delivery> findByOrderId(Long orderId);
    
    List<Delivery> findByStatus(DeliveryStatus status);
    
    List<Delivery> findByCourierIdAndStatus(Long courierId, DeliveryStatus status);

    List<Delivery> findByCourierIsNull();
    
    @Query("SELECT d FROM Delivery d WHERE d.courier.id = :courierId ORDER BY d.createdAt DESC")
    List<Delivery> findByDeliverySortedByDate(@Param("courierId") Long courierId);
}
