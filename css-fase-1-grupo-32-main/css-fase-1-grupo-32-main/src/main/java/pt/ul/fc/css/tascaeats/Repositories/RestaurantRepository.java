package pt.ul.fc.css.tascaeats.Repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.Entities.Restaurant;
import pt.ul.fc.css.tascaeats.Enums.CuisineType;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long>, JpaSpecificationExecutor<Restaurant> {
    List<Restaurant> findByName(String name);

    @Query("SELECT r FROM Restaurant r WHERE r.address.city = :city")
    List<Restaurant> findByCity(@Param("city") String city);

    @Query("SELECT r FROM Restaurant r WHERE SIZE(r.subOrders) BETWEEN :minOrders AND :maxOrders")
    List<Restaurant> findByOrders(@Param("minOrders") int minOrders, @Param("maxOrders") int maxOrders);

    @Query("SELECT r FROM Restaurant r WHERE SIZE(r.reviews) BETWEEN :minReviews AND :maxReviews")
    List<Restaurant> findByReviews(@Param("minReviews") int minReviews, @Param("maxReviews") int maxReviews);

    @Query("SELECT r FROM Restaurant r " +
            "JOIN r.menu m " +
            "LEFT JOIN m.products p " +
            "GROUP BY r.id " +
            "HAVING AVG(CAST(p.price AS Double)) BETWEEN :minPrice AND :maxPrice")
    List<Restaurant> findByAveragePriceRange(@Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice);

    @Query("SELECT r FROM Restaurant r WHERE r.cuisineType = :cuisineType")
    List<Restaurant> findByCuisineType(@Param("cuisineType") CuisineType cuisineType);

    List<Restaurant> findByAdminId(long adminId);

    List<Restaurant> findByOpen(Boolean open);

    Optional<Restaurant> findByNif(String nif);
    @org.springframework.data.jpa.repository.Query("SELECT r FROM Restaurant r JOIN r.subOrders s WHERE r.name = :name GROUP BY r ORDER BY COUNT(s) DESC")
    java.util.List<Restaurant> findMostPopularByFranchiseName(@org.springframework.data.repository.query.Param("name") String name);

    List<Restaurant> findByMenuId(Long menuId);
}
