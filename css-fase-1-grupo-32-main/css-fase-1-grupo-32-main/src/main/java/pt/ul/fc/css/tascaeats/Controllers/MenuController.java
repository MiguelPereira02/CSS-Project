package pt.ul.fc.css.tascaeats.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductResponseDTO;
import pt.ul.fc.css.tascaeats.Entities.Menu;
import pt.ul.fc.css.tascaeats.Services.MenuService;

import java.util.List;

@RestController
@RequestMapping("/css/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    @PostMapping
    public ResponseEntity<Menu> createMenu(@RequestParam String name) {
        Menu result = menuService.createMenu(name);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{menuId}/restaurant/{restaurantId}")
    public ResponseEntity<String> associateMenuToRestaurant(@PathVariable Long menuId, @PathVariable Long restaurantId) {
        menuService.associateMenuToRestaurant(menuId, restaurantId);
        return ResponseEntity.ok("Menu associado ao restaurante com sucesso");
    }

    @PostMapping("/{menuId}/products")
    public ResponseEntity<String> addProductToMenu(@PathVariable Long menuId, @RequestParam Long productId) {
        menuService.addProductToMenu(menuId, productId);
        return ResponseEntity.ok("Produto adicionado ao menu com sucesso");
    }

    @DeleteMapping("/{menuId}/products")
    public ResponseEntity<String> removeProductFromMenu(@PathVariable Long menuId, @RequestParam Long productId) {
        menuService.removeProductFromMenu(menuId, productId);
        return ResponseEntity.ok("Produto removido do menu com sucesso");
    }

    @GetMapping("/{menuId}/products")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByMenu(@PathVariable Long menuId) {
        List<ProductResponseDTO> result = menuService.getProductsByMenuId(menuId);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra menus por nome.
     * 
     * @param name Nome do menu a pesquisar.
     * @return Resposta contendo a lista de menus encontrados.
     */
    @GetMapping("/by-name")
    public ResponseEntity<List<Menu>> searchByName(@RequestParam String name) {
        List<Menu> result = menuService.searchByName(name);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra menus por número de produtos associados.
     * 
     * @param minProducts Número mínimo de produtos.
     * @param maxProducts Número máximo de produtos.
     * @return Resposta contendo a lista de menus encontrados.
     */
    @GetMapping("/by-product-count")
    public ResponseEntity<List<Menu>> searchByProductCount(
            @RequestParam(defaultValue = "0") int minProducts,
            @RequestParam(defaultValue = "99999") int maxProducts) {
        List<Menu> result = menuService.searchByProductCount(minProducts, maxProducts);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra menus por preço médio dos produtos associados.
     * 
     * @param minPrice Preço mínimo.
     * @param maxPrice Preço máximo.
     * @return Resposta contendo a lista de menus encontrados.
     */
    @GetMapping("/by-average-price")
    public ResponseEntity<List<Menu>> searchByAveragePrice(
            @RequestParam(defaultValue = "0.0") Double minPrice,
            @RequestParam(defaultValue = "999999.0") Double maxPrice) {
        List<Menu> result = menuService.searchByAveragePrice(minPrice, maxPrice);
        return ResponseEntity.ok(result);
    }
}
