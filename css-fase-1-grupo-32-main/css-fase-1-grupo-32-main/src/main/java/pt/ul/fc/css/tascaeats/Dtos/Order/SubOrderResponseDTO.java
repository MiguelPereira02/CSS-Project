package pt.ul.fc.css.tascaeats.Dtos.Order;

import pt.ul.fc.css.tascaeats.Entities.SubOrder;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;

public record SubOrderResponseDTO(
        long id,
        Long orderId,
        String restaurantName,
        float price,
        OrderStatus status,
        String clientName) {
    public SubOrderResponseDTO(SubOrder sub) {
        this(
                sub.getId(),
                sub.getOrder() != null ? sub.getOrder().getId() : null,
                sub.getRestaurant().getName(),
                sub.getPrice(),
                sub.getStatus(),
                sub.getClient().getName());
    }
}
