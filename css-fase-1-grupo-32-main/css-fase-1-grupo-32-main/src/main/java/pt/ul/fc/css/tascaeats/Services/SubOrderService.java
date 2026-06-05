package pt.ul.fc.css.tascaeats.Services;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pt.ul.fc.css.tascaeats.Dtos.Order.SubOrderResponseDTO;
import pt.ul.fc.css.tascaeats.Entities.Client;
import pt.ul.fc.css.tascaeats.Entities.Order;
import pt.ul.fc.css.tascaeats.Entities.Product;
import pt.ul.fc.css.tascaeats.Entities.Restaurant;
import pt.ul.fc.css.tascaeats.Entities.SubOrder;
import pt.ul.fc.css.tascaeats.Entities.User;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;
import pt.ul.fc.css.tascaeats.Repositories.RestaurantRepository;
import pt.ul.fc.css.tascaeats.Repositories.SubOrderRepository;

@Service
public class SubOrderService {

    @Autowired
    private SubOrderRepository subOrderRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private OrderService orderService;

    /**
     * Cria uma nova SubOrder para um cliente num restaurante.
     * Inicialmente não tem uma Order associada.
     */
    public SubOrderResponseDTO createSubOrder(Long clientId, Long restaurantId, List<Long> productIds) {
        User user = userService.getUserByIdEntity(clientId);
        if (!(user instanceof Client)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Utilizador não é um cliente");
        }
        Client client = (Client) user;

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));

        List<Product> products = productService.checkAvailable(productIds);

        SubOrder subOrder = new SubOrder(client, restaurant, products, OrderStatus.CREATED);
        return new SubOrderResponseDTO(subOrderRepository.save(subOrder));
    }

    /**
     * Adiciona um produto a uma SubOrder existente.
     */
    public SubOrderResponseDTO addProduct(Long subOrderId, Long productId) {
        SubOrder subOrder = subOrderRepository.findById(subOrderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sub-pedido não encontrado"));

        if (subOrder.getOrder() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Não é possível alterar uma sub-encomenda vinculada a uma encomenda");
        }

        Product product = productService.getProductById(productId);
        if (!product.getAvailable()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produto não disponível");
        }

        subOrder.getProducts().add(product);
        subOrder.updatePrice();
        return new SubOrderResponseDTO(subOrderRepository.save(subOrder));
    }

    /**
     * Remove um produto de uma SubOrder.
     */
    public SubOrderResponseDTO removeProduct(Long subOrderId, Long productId) {
        SubOrder subOrder = subOrderRepository.findById(subOrderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sub-pedido não encontrado"));

        if (subOrder.getOrder() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Não é possível alterar uma sub-encomenda vinculada a uma encomenda");
        }

        subOrder.getProducts().removeIf(p -> p.getId().equals(productId));
        subOrder.updatePrice();
        return new SubOrderResponseDTO(subOrderRepository.save(subOrder));
    }

    /**
     * Atualiza o estado do sub-pedido.
     * Se for o último a ficar num estado (ex: READY), a informação é passada para a
     * Order.
     */
    public SubOrderResponseDTO updateStatus(Long subOrderId, OrderStatus state) {
        SubOrder sub = subOrderRepository.findById(subOrderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sub-pedido não encontrado"));

        sub.setStatus(state);
        sub = subOrderRepository.save(sub);
        if (sub.getOrder() != null) {
            Order parentOrder = sub.getOrder();
            if (state.ordinal() != OrderStatus.PAID.ordinal() && state.ordinal() != OrderStatus.DELIVERED.ordinal()) {
                boolean allReady = parentOrder.getSubOrders().stream()
                        .allMatch(s -> s.getStatus().ordinal() >= state.ordinal());

                if (allReady) {
                    orderService.updateStatusOrder(parentOrder.getId(), state);
                }
            }
        }

        return new SubOrderResponseDTO(sub);
    }
}
