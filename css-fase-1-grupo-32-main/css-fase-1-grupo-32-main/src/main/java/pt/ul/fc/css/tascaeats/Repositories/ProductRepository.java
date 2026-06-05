package pt.ul.fc.css.tascaeats.Repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.tascaeats.Entities.Product;
import pt.ul.fc.css.tascaeats.Enums.ProductCategory;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    List<Product> findByName(String name);
    
    List<Product> findByPriceBetween(float minPrice, float maxPrice);
    
    List<Product> findByCategory(ProductCategory category);
    
    List<Product> findByAvailable(Boolean available);
    
    @Query("SELECT p FROM Product p WHERE p.id IN " +
           "(SELECT p.id FROM SubOrder so JOIN so.products p WHERE so.order.date BETWEEN :startDate AND :endDate " +
           "GROUP BY p.id HAVING COUNT(p) BETWEEN :minPopularity AND :maxPopularity)")
    List<Product> findByPopularity(@Param("startDate") String startDate, 
                                   @Param("endDate") String endDate,
                                   @Param("minPopularity") long minPopularity,
                                   @Param("maxPopularity") long maxPopularity);
    
    @Query("SELECT COUNT(p) FROM SubOrder so JOIN so.products p WHERE p.id = :productId AND so.order.date BETWEEN :startDate AND :endDate")
    long countProductOrders(@Param("productId") Long productId, 
                           @Param("startDate") String startDate, 
                           @Param("endDate") String endDate);
}
