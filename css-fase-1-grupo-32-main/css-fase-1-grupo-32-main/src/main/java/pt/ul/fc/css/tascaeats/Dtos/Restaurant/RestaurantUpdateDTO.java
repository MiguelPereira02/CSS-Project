package pt.ul.fc.css.tascaeats.Dtos.Restaurant;

import pt.ul.fc.css.tascaeats.Enums.CuisineType;

public record RestaurantUpdateDTO(
        long id,
        String name,
        String nif,
        String street,
        String city,
        boolean open,
        CuisineType cuisineType) {
}
