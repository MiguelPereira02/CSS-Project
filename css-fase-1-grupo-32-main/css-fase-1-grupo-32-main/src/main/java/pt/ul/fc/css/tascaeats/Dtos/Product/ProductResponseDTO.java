package pt.ul.fc.css.tascaeats.Dtos.Product;

import pt.ul.fc.css.tascaeats.Entities.Product;
import pt.ul.fc.css.tascaeats.Enums.ProductCategory;

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        Float price,
        Boolean available,
        ProductCategory category) {

    public ProductResponseDTO(Product product) {
        this(product.getId(),
             product.getName(),
             product.getDescription(),
             product.getPrice(),
             product.getAvailable(),
             product.getCategory());
    }
}
