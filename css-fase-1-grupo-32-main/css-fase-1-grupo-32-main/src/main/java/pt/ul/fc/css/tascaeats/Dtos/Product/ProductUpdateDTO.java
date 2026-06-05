package pt.ul.fc.css.tascaeats.Dtos.Product;

public record ProductUpdateDTO(
        String name,
        String description,
        Float price,
        Boolean available) {
}
