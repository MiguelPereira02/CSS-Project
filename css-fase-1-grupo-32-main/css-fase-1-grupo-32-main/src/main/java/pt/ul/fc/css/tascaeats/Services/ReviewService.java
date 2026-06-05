package pt.ul.fc.css.tascaeats.Services;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pt.ul.fc.css.tascaeats.Dtos.Review.ReviewCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Review.ReviewResponseDTO;
import pt.ul.fc.css.tascaeats.Entities.Order;
import pt.ul.fc.css.tascaeats.Entities.Restaurant;
import pt.ul.fc.css.tascaeats.Entities.Review;
import pt.ul.fc.css.tascaeats.Entities.SubOrder;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;
import pt.ul.fc.css.tascaeats.Repositories.OrderRepository;
import pt.ul.fc.css.tascaeats.Repositories.RestaurantRepository;
import pt.ul.fc.css.tascaeats.Repositories.ReviewRepository;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private RestaurantRepository restaurantRepository;
    @Autowired
    private OrderRepository orderRepository;

    public ReviewResponseDTO createReview(ReviewCreateDTO dto){
        Review newReview = new Review();
        if (dto.stars() < 1 || dto.stars() > 5 || dto.comment() == null || dto.orderId() == null || dto.restaurantId() == null || dto.clientId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Atributos obrigatórios não preenchidos");
        
        Restaurant newRestaurant = restaurantRepository.findById(dto.restaurantId()).orElse(null);
        if (newRestaurant == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado");
        
        Order newOrder = orderRepository.findById(dto.orderId()).orElse(null);
        if (newOrder == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order não existe");
        
        if (!newOrder.getClient().getId().equals(dto.clientId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas o cliente que fez o pedido pode fazer uma review");
        
        if (newOrder.getStatus().ordinal() < OrderStatus.PAID.ordinal())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order ainda não foi paga");
        
        List<SubOrder> subOrders = newOrder.getSubOrders();
        boolean restaurantInOrder = false;
        for (SubOrder subOrder : subOrders) {
            if (subOrder.getRestaurant().getId().equals(dto.restaurantId())) {
                restaurantInOrder = subOrder.getProducts().stream()
                .anyMatch(p -> p.getMenu() != null && newRestaurant.getMenu() != null && 
                               p.getMenu().getId().equals(newRestaurant.getMenu().getId()));
            }
        }
        if (!restaurantInOrder)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este restaurante não tem produtos neste pedido");
        
        reviewRepository.findByOrderIdAndRestaurantId(dto.orderId(), dto.restaurantId())
                .ifPresent(r -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Este restaurante já foi avaliado neste pedido.");
                });
        
        newReview.setStars(dto.stars());
        newReview.setComment(dto.comment());
        newReview.setOrder(newOrder);
        newReview.setRestaurant(newRestaurant);
        newReview.setClient(newOrder.getClient());
        newReview = reviewRepository.save(newReview);
        return new ReviewResponseDTO(newReview);
    }

}
