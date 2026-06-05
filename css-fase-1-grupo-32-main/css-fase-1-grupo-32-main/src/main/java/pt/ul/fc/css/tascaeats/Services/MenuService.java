package pt.ul.fc.css.tascaeats.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pt.ul.fc.css.tascaeats.Entities.Menu;
import pt.ul.fc.css.tascaeats.Entities.Product;
import pt.ul.fc.css.tascaeats.Entities.Restaurant;
import pt.ul.fc.css.tascaeats.Repositories.MenuRepository;
import pt.ul.fc.css.tascaeats.Repositories.RestaurantRepository;
import pt.ul.fc.css.tascaeats.Repositories.SubOrderRepository;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductResponseDTO;
import java.util.List;

@Service
public class MenuService {

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private SubOrderRepository subOrderRepository;

    public Menu createMenu(String name) {
        Menu menu = new Menu(name);
        return menuRepository.save(menu);
    }

    public Menu updateMenuName(Long id, String name) {
        Menu menu = getMenuById(id);
        menu.setName(name);
        return menuRepository.save(menu);
    }

    public Menu getMenuById(Long id) {
        return menuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu não encontrado"));
    }

    public void associateMenuToRestaurant(Long menuId, Long restaurantId) {
        Menu menu = getMenuById(menuId);
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));

        restaurant.setMenu(menu);
        restaurantRepository.save(restaurant);
    }

    public void addProductToMenu(Long menuId, Long productId) {
        Menu menu = getMenuById(menuId);
        Product product = productService.getProductById(productId);

        if (product.getMenu() != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este produto já pertence a um menu");

        product.setMenu(menu);
        productService.saveProduct(product);
    }

    public void removeProductFromMenu(Long menuId, Long productId) {
        Product product = productService.getProductById(productId);

        if (product.getMenu() == null || !product.getMenu().getId().equals(menuId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O produto não pertence a este menu");
        }

        if (!subOrderRepository.existsByProductsId(productId)) {
            product.setMenu(null);
            productService.deleteProduct(productId);
        } else {
            product.setMenu(null);
            productService.saveProduct(product);
        }
    }

    public List<ProductResponseDTO> getProductsByMenuId(Long menuId) {
        Menu menu = getMenuById(menuId);
        return menu.getProducts().stream().map(p -> new ProductResponseDTO(p)).toList();
    }

    /**
     * Filtra menus por nome
     * 
     * @param name Nome do menu a pesquisar.
     * @return Lista de menus encontrados.
     */
    public List<Menu> searchByName(String name) {
        List<Menu> menus = menuRepository.findByName(name);
        if (menus.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum menu encontrado com esse nome");
        }
        return menus;
    }

    /**
     * Filtra menus por número de produtos associados
     * 
     * @param minProducts Número mínimo de produtos.
     * @param maxProducts Número máximo de produtos.
     * @return Lista de menus encontrados.
     */
    public List<Menu> searchByProductCount(int minProducts, int maxProducts) {
        if (minProducts < 0 || maxProducts < 0 || minProducts > maxProducts) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valores de quantidade de produtos inválidos");
        }
        List<Menu> menus = menuRepository.findByProductCount(minProducts, maxProducts);
        if (menus.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum menu encontrado com essa quantidade de produtos");
        }
        return menus;
    }

    /**
     * Filtra menus por preço médio dos produtos associados
     *
     * @param minPrice Preço mínimo.
     * @param maxPrice Preço máximo.
     * @return Lista de menus encontrados.
     */
    public List<Menu> searchByAveragePrice(Double minPrice, Double maxPrice) {
        if (minPrice < 0 || maxPrice < 0 || minPrice > maxPrice) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preços inválidos");
        }
        List<Menu> menus = menuRepository.findByAverageProductPrice(minPrice, maxPrice);
        if (menus.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum menu encontrado com esse preço médio");
        }
        return menus;
    }

    @Transactional
    public void deleteMenu(Long id) {
        Menu menu = getMenuById(id);
        
        // 1. Desassociar de qualquer restaurante
        List<Restaurant> restaurants = restaurantRepository.findByMenuId(id);
        for (Restaurant r : restaurants) {
            r.setMenu(null);
        }
        restaurantRepository.saveAll(restaurants);
        restaurantRepository.flush();

        // 2. Tratar produtos do menu
        if (menu.getProducts() != null) {
            for (Product p : new java.util.ArrayList<>(menu.getProducts())) {
                if (!subOrderRepository.existsByProductsId(p.getId())) {
                    p.setMenu(null);
                    productService.deleteProduct(p.getId());
                } else {
                    p.setMenu(null);
                    productService.saveProduct(p);
                }
            }
        }
        
        menuRepository.delete(menu);
        menuRepository.flush();
    }

    public void detachMenuFromRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
        restaurant.setMenu(null);
        restaurantRepository.save(restaurant);
    }
}
