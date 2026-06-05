package pt.ul.fc.css.tascaeats.Dtos.Review;

import pt.ul.fc.css.tascaeats.Entities.Review;

public record ReviewResponseDTO(
        Long id,
        int stars,
        String comment,
        Long orderId,
        Long restaurantId,
        Long clientId) {

    public ReviewResponseDTO(Review review) {
        this(review.getId(), review.getStars(), review.getComment(), review.getOrder().getId(), review.getRestaurant().getId(), review.getClient().getId());
    }
}
