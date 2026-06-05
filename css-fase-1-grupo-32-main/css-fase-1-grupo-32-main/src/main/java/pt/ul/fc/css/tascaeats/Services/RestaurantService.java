package pt.ul.fc.css.tascaeats.Services;

import java.util.List;
import java.util.ArrayList;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pt.ul.fc.css.tascaeats.Dtos.Restaurant.RestaurantCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Restaurant.RestaurantResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.Restaurant.RestaurantUpdateDTO;
import pt.ul.fc.css.tascaeats.Entities.Address;
import pt.ul.fc.css.tascaeats.Entities.Restaurant;
import pt.ul.fc.css.tascaeats.Enums.CuisineType;
import pt.ul.fc.css.tascaeats.Repositories.RestaurantRepository;

/**
 * Serviço responsável por gerir os restaurantes.
 */
@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private pt.ul.fc.css.tascaeats.Repositories.UserRepository userRepository;

    /**
     * Efetua a pesquisa de restaurantes pelo nome
     * 
     * @param name Nome do(s) restaurante(s) a pesquisar.
     * @return Uma lista de restaurantes correspondentes em formato DTO.
     */
    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> searchByNameRestaurant(String name) {
        List<Restaurant> restaurants = restaurantRepository.findByName(name);
        if (restaurants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum restaurante encontrado");
        }
        return restaurants.stream().map(res -> new RestaurantResponseDTO(res)).toList();
    }

    /**
     * Pesquisa de restaurantes associados a uma dada cidade
     * 
     * @param city nome da cidade.
     * @return Lista de restaurantes associados à cidade.
     */
    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> searchByCityRestaurant(String city) {
        List<Restaurant> restaurants = restaurantRepository.findByCity(city);
        if (restaurants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum restaurante encontrado");
        }
        return restaurants.stream().map(res -> new RestaurantResponseDTO(res)).toList();
    }

    /**
     * Cria um novo restaurante
     * 
     * @param dto DTO com os atributos para criar um restaurente
     * @return DTO com atributos do restaurante.
     */
    public RestaurantResponseDTO createRestaurant(RestaurantCreateDTO dto) {
        if (dto.name() == null || dto.nif() == null || dto.street() == null || dto.city() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Atributos obrigatórios não preenchidos");
        if (dto.name().length() == 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome tem de ter pelo menos 1 caracter");
        if (dto.street().length() == 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A rua tem de ter pelo menos 1 caracter");
        if (dto.city().length() == 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A cidade tem de ter pelo menos 1 caracter");
        if (dto.nif().length() != 9 || !dto.nif().matches("\\d{9}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O NIF tem de conter exatamente 9 dígitos");
        if (restaurantRepository.findByNif(dto.nif()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um restaurante com este NIF");
        Restaurant newRestaurant = new Restaurant();
        newRestaurant.setName(dto.name());
        newRestaurant.setNif(dto.nif());
        Address morada = new Address();
        morada.setStreet(dto.street());
        morada.setCity(dto.city());
        newRestaurant.setAddress(morada);
        newRestaurant.setOpen(false);
        newRestaurant.setCuisineType(dto.cuisineType());

        pt.ul.fc.css.tascaeats.Entities.User user = userRepository.findById(dto.adminId()).orElse(null);
        if (user instanceof pt.ul.fc.css.tascaeats.Entities.Admin admin) {
            newRestaurant.setAdmin(admin);
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Administrador não encontrado");
        }

        restaurantRepository.save(newRestaurant);

        return new RestaurantResponseDTO(newRestaurant);
    }

    /**
     * Atualiza o estado do Restaurante (aberto/fechado)
     * 
     * @param id     ID do restaurante.
     * @param isOpen Boolean contendo o novo estado desejado.
     * @return DTO com atributos do restaurante.
     */
    public RestaurantResponseDTO changeStateRestaurant(long id, boolean isOpen) {
        Restaurant restaurant = restaurantRepository.findById(id).orElse(null);
        if (restaurant == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado");
        restaurant.setOpen(isOpen);
        restaurantRepository.save(restaurant);
        return new RestaurantResponseDTO(restaurant);
    }

    /**
     * Verifica se um restaurante está fechado e devolve o objeto que corresponde ao
     * ID
     * 
     * @param idRestaurant ID do restaurante.
     * @return Objeto ´Restaurant´ que corresponde ao ID.
     */
    Restaurant checkRestaurant(long idRestaurant) {
        Restaurant restaurant = restaurantRepository.findById(idRestaurant).orElse(null);
        if (restaurant == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado");
        if (!restaurant.getOpen())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Restaurante fechado");
        return restaurant;
    }

    /**
     * Pesquisa de restaurantes por tipo de cozinha
     * 
     * @param cuisineType Tipo de cozinha a pesquisar.
     * @return Lista de restaurantes com o tipo de cozinha especificado.
     */
    public List<RestaurantResponseDTO> searchByCuisineTypeRestaurant(CuisineType cuisineType) {
        List<Restaurant> restaurants = restaurantRepository.findByCuisineType(cuisineType);
        if (restaurants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum restaurante encontrado com esse tipo de cozinha");
        }
        return restaurants.stream().map(res -> new RestaurantResponseDTO(res)).toList();
    }

    /**
     * Pesquisa de restaurantes por número de pedidos realizados
     * 
     * @param minOrders Número mínimo de pedidos.
     * @param maxOrders Número máximo de pedidos.
     * @return Lista de restaurantes dentro do intervalo especificado.
     */
    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> searchByOrdersCountRestaurant(int minOrders, int maxOrders) {
        List<Restaurant> restaurants = restaurantRepository.findByOrders(minOrders, maxOrders);
        if (restaurants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum restaurante encontrado com esse número de pedidos");
        }
        return restaurants.stream().map(res -> new RestaurantResponseDTO(res)).toList();
    }

    /**
     * Pesquisa de restaurantes por número de avaliações recebidas
     * 
     * @param minReviews Número mínimo de avaliações.
     * @param maxReviews Número máximo de avaliações.
     * @return Lista de restaurantes dentro do intervalo especificado.
     */
    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> searchByReviewsCountRestaurant(int minReviews, int maxReviews) {
        List<Restaurant> restaurants = restaurantRepository.findByReviews(minReviews, maxReviews);
        if (restaurants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum restaurante encontrado com esse número de avaliações");
        }
        return restaurants.stream().map(res -> new RestaurantResponseDTO(res)).toList();
    }

    /**
     * Pesquisa de restaurantes por preço médio dos pratos
     * 
     * @param minPrice Preço mínimo.
     * @param maxPrice Preço máximo.
     * @return Lista de restaurantes dentro do intervalo de preço especificado.
     */
    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> searchByAveragePriceRestaurant(Double minPrice, Double maxPrice) {
        List<Restaurant> restaurants = restaurantRepository.findByAveragePriceRange(minPrice, maxPrice);
        if (restaurants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum restaurante encontrado com esse intervalo de preço");
        }
        return restaurants.stream().map(res -> new RestaurantResponseDTO(res)).toList();
    }

    /**
     * Pesquisa de restaurantes por estado (aberto/fechado)
     *
     * @param isOpen Boolean indicando se o restaurante está aberto (true) ou
     *               fechado (false).
     * @return Lista de restaurantes com o estado especificado.
     */
    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> searchByStatusRestaurant(Boolean isOpen) {
        List<Restaurant> restaurants = restaurantRepository.findByOpen(isOpen);
        if (restaurants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum restaurante encontrado com esse estado");
        }
        return restaurants.stream().map(res -> new RestaurantResponseDTO(res)).toList();
    }

    /**
     * Devolve os detalhes de um restaurante pelo seu ID.
     *
     * @param id ID do restaurante.
     * @return DTO com os atributos do restaurante.
     */
    @Transactional(readOnly = true)
    public RestaurantResponseDTO getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
        return new RestaurantResponseDTO(restaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> getRestaurantsByAdmin(long adminId) {
        return restaurantRepository.findByAdminId(adminId).stream()
                .map(RestaurantResponseDTO::new)
                .toList();
    }

    /**
     * Atribui um administrador a um restaurante.
     * Se o restaurante já tiver um administrador, lança erro.
     */
    public RestaurantResponseDTO assignAdmin(long restaurantId, long adminId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));

        if (restaurant.getAdmin() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este restaurante já tem um administrador");
        }

        pt.ul.fc.css.tascaeats.Entities.User user = userRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Administrador não encontrado"));

        if (user instanceof pt.ul.fc.css.tascaeats.Entities.Admin admin) {
            restaurant.setAdmin(admin);
            restaurantRepository.save(restaurant);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O utilizador especificado não é um administrador");
        }

        return new RestaurantResponseDTO(restaurant);
    }

    public RestaurantResponseDTO updateRestaurant(RestaurantUpdateDTO dto) {
        Restaurant restaurant = restaurantRepository.findById(dto.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));

        if (dto.name() != null && !dto.name().isEmpty())
            restaurant.setName(dto.name());
        if (dto.nif() != null && dto.nif().length() == 9 && dto.nif().matches("\\d{9}")) {
            if (!dto.nif().equals(restaurant.getNif()) && restaurantRepository.findByNif(dto.nif()).isPresent()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe outro restaurante com este NIF");
            }
            restaurant.setNif(dto.nif());
        }

        Address addr = restaurant.getAddress();
        if (addr == null)
            addr = new Address();
        if (dto.street() != null && !dto.street().isEmpty())
            addr.setStreet(dto.street());
        if (dto.city() != null && !dto.city().isEmpty())
            addr.setCity(dto.city());
        restaurant.setAddress(addr);

        restaurant.setOpen(dto.open());
        if (dto.cuisineType() != null)
            restaurant.setCuisineType(dto.cuisineType());

        restaurantRepository.save(restaurant);
        return new RestaurantResponseDTO(restaurant);
    }

    public void deleteRestaurant(long id) {
        if (!restaurantRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado");
        }
        restaurantRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> searchRestaurants(String name, String city, CuisineType cuisineType, Integer minStars,
                                                         Integer minOrders, Integer maxOrders,
                                                         Integer minReviews, Integer maxReviews,
                                                         Double minPrice, Double maxPrice,
                                                         Boolean isOpen) {
        Specification<Restaurant> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            List<Predicate> havingPredicates = new ArrayList<>();
            boolean needsGroupBy = false;

            if (name != null && !name.isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }
            if (city != null && !city.isEmpty()) {
                predicates.add(cb.equal(root.get("address").get("city"), city));
            }
            if (cuisineType != null) {
                predicates.add(cb.equal(root.get("cuisineType"), cuisineType));
            }
            if (minStars != null && minStars > 0) {
                needsGroupBy = true;
                havingPredicates.add(cb.greaterThanOrEqualTo(cb.avg(root.join("reviews").get("stars")), (double) minStars));
            }
            if (minOrders != null) {
                predicates.add(cb.greaterThanOrEqualTo(cb.size(root.get("subOrders")), minOrders));
            }
            if (maxOrders != null) {
                predicates.add(cb.lessThanOrEqualTo(cb.size(root.get("subOrders")), maxOrders));
            }
            if (minReviews != null) {
                predicates.add(cb.greaterThanOrEqualTo(cb.size(root.get("reviews")), minReviews));
            }
            if (maxReviews != null) {
                predicates.add(cb.lessThanOrEqualTo(cb.size(root.get("reviews")), maxReviews));
            }
            if (isOpen != null) {
                predicates.add(cb.equal(root.get("open"), isOpen));
            }
            if (minPrice != null || maxPrice != null) {
                needsGroupBy = true;
                var avgPrice = cb.avg(root.join("menu").join("products").get("price"));
                if (minPrice != null) havingPredicates.add(cb.greaterThanOrEqualTo(avgPrice, minPrice));
                if (maxPrice != null) havingPredicates.add(cb.lessThanOrEqualTo(avgPrice, maxPrice));
            }

            if (needsGroupBy) {
                query.groupBy(root.get("id"));
            }
            if (!havingPredicates.isEmpty()) {
                query.having(cb.and(havingPredicates.toArray(new Predicate[0])));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return restaurantRepository.findAll(spec).stream().map(RestaurantResponseDTO::new).toList();
    }
}
