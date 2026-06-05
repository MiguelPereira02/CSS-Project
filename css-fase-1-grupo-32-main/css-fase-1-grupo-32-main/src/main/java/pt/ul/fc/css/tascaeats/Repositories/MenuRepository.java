package pt.ul.fc.css.tascaeats.Repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.ul.fc.css.tascaeats.Entities.Menu;

public interface MenuRepository extends JpaRepository<Menu, Long> {
    
    List<Menu> findByName(String name);
    
    @Query("SELECT m FROM Menu m WHERE SIZE(m.products) BETWEEN :minProducts AND :maxProducts")
    List<Menu> findByProductCount(@Param("minProducts") int minProducts, @Param("maxProducts") int maxProducts);
    
    @Query("SELECT m FROM Menu m WHERE (SELECT AVG(p.price) FROM Product p WHERE p.menu = m) BETWEEN :minPrice AND :maxPrice")
    List<Menu> findByAverageProductPrice(@Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice);
}
