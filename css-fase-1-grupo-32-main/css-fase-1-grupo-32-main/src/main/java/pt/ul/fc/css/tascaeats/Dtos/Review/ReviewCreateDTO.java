package pt.ul.fc.css.tascaeats.Dtos.Review;

public record ReviewCreateDTO(
                int stars,
                String comment,
                Long orderId,
                Long restaurantId,
                Long clientId) {
}
