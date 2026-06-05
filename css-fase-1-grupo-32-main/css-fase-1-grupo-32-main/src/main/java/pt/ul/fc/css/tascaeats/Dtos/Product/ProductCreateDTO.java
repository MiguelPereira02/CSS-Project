package pt.ul.fc.css.tascaeats.Dtos.Product;

public record ProductCreateDTO(
        String name,
        String description,
        Boolean available,
        Float price,
        pt.ul.fc.css.tascaeats.Enums.ProductCategory category) {

}
