package pt.ul.fc.css.tascaeats.Dtos.Restaurant;

import pt.ul.fc.css.tascaeats.Enums.CuisineType;

public record RestaurantCreateDTO(
                String name,
                String nif,
                String street,
                String city,
                long adminId,
                CuisineType cuisineType) {
}
