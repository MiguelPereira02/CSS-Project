package pt.ul.fc.css.tascaeats.Repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.Entities.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByName(String name);

    @Query("SELECT u FROM User u WHERE TYPE(u) = ?1")
    List<User> findByUserType(Class<?> userType);

    @Query("SELECT c FROM Client c WHERE SIZE(c.orders) BETWEEN :minOrders AND :maxOrders")
    List<User> findClientsByOrderCount(@Param("minOrders") int minOrders, @Param("maxOrders") int maxOrders);
}
