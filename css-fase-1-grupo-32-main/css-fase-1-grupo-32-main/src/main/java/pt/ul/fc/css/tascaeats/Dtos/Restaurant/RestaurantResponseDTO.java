package pt.ul.fc.css.tascaeats.Dtos.Restaurant;

import pt.ul.fc.css.tascaeats.Entities.Restaurant;
import pt.ul.fc.css.tascaeats.Enums.CuisineType;

public record RestaurantResponseDTO(
        Long id,
        String name,
        String city,
        String street,
        Boolean open,
        CuisineType cuisineType,
        Long menuId,
        String menuName,
        String nif,
        Double averagePrice) {

    public RestaurantResponseDTO(Restaurant res) {
        this(res.getId(),
             res.getName(),
             res.getAddress().getCity(),
             res.getAddress().getStreet(),
             res.getOpen(),
             res.getCuisineType(),
             res.getMenu() != null ? res.getMenu().getId() : null,
             res.getMenu() != null ? res.getMenu().getName() : null,
             res.getNif(),
             res.getAveragePrice());
    }
}