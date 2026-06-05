package pt.ul.fc.css.delivery.Repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.delivery.Entities.Courier;

@Repository
public interface CourierRepository extends JpaRepository<Courier, Long> {

    Optional<Courier> findFirstByAvailableTrue();
    
    List<Courier> findByAvailableTrue();
    
    List<Courier> findByNameContainingIgnoreCase(String name);
    
    @Query("SELECT c FROM Courier c WHERE c.available = true")
    List<Courier> findAllAvailable();

    @Query("SELECT c FROM Courier c WHERE SIZE(c.deliveries) BETWEEN :minDeliveries AND :maxDeliveries")
    List<Courier> findCouriersByDeliveryCount(@Param("minDeliveries") int minDeliveries, @Param("maxDeliveries") int maxDeliveries);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @Query(value = "INSERT INTO couriers (id, name, password, available, created_at, updated_at) VALUES (:id, :name, :password, :available, :createdAt, :updatedAt)", nativeQuery = true)
    void insertWithPredefinedId(@Param("id") Long id, @Param("name") String name, @Param("password") String password, @Param("available") Boolean available, @Param("createdAt") java.time.LocalDateTime createdAt, @Param("updatedAt") java.time.LocalDateTime updatedAt);
}
