package pt.ul.fc.css.tascaeats.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.tascaeats.Dtos.Restaurant.RestaurantCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Restaurant.RestaurantResponseDTO;
import pt.ul.fc.css.tascaeats.Enums.CuisineType;
import pt.ul.fc.css.tascaeats.Services.RestaurantService;

/**
 * Controlador responsável pelas operações relacionadas com os restaurantes.
 */
@RestController
@RequestMapping("/css/restaurant")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    /**
     * Procura restaurantes através de um nome fornecido.
     * 
     * @param name Nome do restaurante a pesquisar.
     * @return Resposta contendo a lista de DTOs correspondentes à pesquisa.
     */
    @GetMapping("/by-name")
    public ResponseEntity<List<RestaurantResponseDTO>> restaurantSearchByName(@RequestParam String name) {
        List<RestaurantResponseDTO> result = restaurantService.searchByNameRestaurant(name);
        return ResponseEntity.ok(result);
    }

    /**
     * Procura restaurantes de acordo com a cidade.
     * 
     * @param city Cidade onde os restaurantes se localizam.
     * @return Resposta contendo a lista de DTOs dos restaurantes encontrados.
     */
    @GetMapping("/by-city")
    public ResponseEntity<List<RestaurantResponseDTO>> restaurantSearchByCity(@RequestParam String city) {
        List<RestaurantResponseDTO> result = restaurantService.searchByCityRestaurant(city);
        return ResponseEntity.ok(result);
    }

    /**
     * Cria um novo restaurante no sistema.
     * 
     * @param dto Estrutura de dados com a informação do restaurante a criar.
     * @return Resposta contendo o DTO do restaurante recém-criado.
     */
    @PostMapping
    public ResponseEntity<RestaurantResponseDTO> createRestaurant(@RequestBody RestaurantCreateDTO dto) {
        RestaurantResponseDTO result = restaurantService.createRestaurant(dto);
        return ResponseEntity.ok(result);
    }

    /**
     * Altera o estado de um restaurante (Aberto/Fechado).
     * 
     * @param id     Identificador do restaurante.
     * @param isOpen Valor booleano que indica se o restaurante está aberto (true)
     *               ou fechado (false).
     * @return Resposta contendo o DTO do restaurante após a alteração.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<RestaurantResponseDTO> changeStateRestaurant(@PathVariable long id,
            @RequestParam boolean isOpen) {
        RestaurantResponseDTO result = restaurantService.changeStateRestaurant(id, isOpen);
        return ResponseEntity.ok(result);
    }

    /**
     * Procura restaurantes por tipo de cozinha.
     * 
     * @param cuisineType Tipo de cozinha a pesquisar.
     * @return Resposta contendo a lista de restaurantes encontrados.
     */
    @GetMapping("/by-cuisine")
    public ResponseEntity<List<RestaurantResponseDTO>> restaurantSearchByCuisine(
            @RequestParam CuisineType cuisineType) {
        List<RestaurantResponseDTO> result = restaurantService.searchByCuisineTypeRestaurant(cuisineType);
        return ResponseEntity.ok(result);
    }

    /**
     * Procura restaurantes por número de pedidos realizados.
     * 
     * @param minOrders Número mínimo de pedidos.
     * @param maxOrders Número máximo de pedidos.
     * @return Resposta contendo a lista de restaurantes encontrados.
     */
    @GetMapping("/by-orders-count")
    public ResponseEntity<List<RestaurantResponseDTO>> restaurantSearchByOrdersCount( @RequestParam(defaultValue = "0") int minOrders, @RequestParam(defaultValue = "99999") int maxOrders) {
        List<RestaurantResponseDTO> result = restaurantService.searchByOrdersCountRestaurant(minOrders, maxOrders);
        return ResponseEntity.ok(result);
    }

    /**
     * Procura restaurantes por número de avaliações recebidas.
     * 
     * @param minReviews Número mínimo de avaliações.
     * @param maxReviews Número máximo de avaliações.
     * @return Resposta contendo a lista de restaurantes encontrados.
     */
    @GetMapping("/by-reviews-count")
    public ResponseEntity<List<RestaurantResponseDTO>> restaurantSearchByReviewsCount(@RequestParam(defaultValue = "0") int minReviews, @RequestParam(defaultValue = "5") int maxReviews) {
        List<RestaurantResponseDTO> result = restaurantService.searchByReviewsCountRestaurant(minReviews, maxReviews);
        return ResponseEntity.ok(result);
    }

    /**
     * Procura restaurantes por preço médio dos pratos.
     * 
     * @param minPrice Preço mínimo.
     * @param maxPrice Preço máximo.
     * @return Resposta contendo a lista de restaurantes encontrados.
     */
    @GetMapping("/by-average-price")
    public ResponseEntity<List<RestaurantResponseDTO>> restaurantSearchByAveragePrice(@RequestParam(defaultValue = "0.0") Double minPrice, @RequestParam(defaultValue = "999999.0") Double maxPrice) {
        List<RestaurantResponseDTO> result = restaurantService.searchByAveragePriceRestaurant(minPrice, maxPrice);
        return ResponseEntity.ok(result);
    }

    /**
     * Procura restaurantes por estado (aberto ou fechado).
     * 
     * @param isOpen Valor booleano indicando se o restaurante está aberto (true) ou fechado (false).
     * @return Resposta contendo a lista de restaurantes encontrados.
     */
    @GetMapping("/by-status")
    public ResponseEntity<List<RestaurantResponseDTO>> restaurantSearchByStatus(
            @RequestParam boolean isOpen) {
        List<RestaurantResponseDTO> result = restaurantService.searchByStatusRestaurant(isOpen);
        return ResponseEntity.ok(result);
    }
}
