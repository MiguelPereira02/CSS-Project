package pt.ul.fc.css.tascaeats.grpc;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import pt.ul.fc.css.tascaeats.Dtos.Order.OrderResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.Restaurant.RestaurantResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.User.UserResponseDTO;
import pt.ul.fc.css.tascaeats.Entities.Menu;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GrpcMapper {

    // ─── User Mappings ────────────────────────────────────────────────────────

    @Mapping(target = "type", qualifiedByName = "mapUserType")
    UserResponse mapUserToResponse(UserResponseDTO dto);

    List<UserResponse> mapUsersToResponse(List<UserResponseDTO> dtos);

    @Mapping(target = "type", expression = "java(mapUserType(user instanceof pt.ul.fc.css.tascaeats.Entities.Admin ? \"ADMIN\" : (user instanceof pt.ul.fc.css.tascaeats.Entities.Client ? \"CLIENT\" : \"COURIER\")))")
    UserResponse mapUserEntityToResponse(pt.ul.fc.css.tascaeats.Entities.User user);

    // ─── Product Mappings ─────────────────────────────────────────────────────

    @Mapping(target = "category", source = "category", qualifiedByName = "mapProductCategory")
    @Mapping(target = "price", source = "price", qualifiedByName = "mapPrice")
    ProductResponse mapProductToResponse(ProductResponseDTO dto);

    List<ProductResponse> mapProductsToResponse(List<ProductResponseDTO> dtos);

    @Mapping(target = "category", expression = "java(product.getCategory().toString())")
    @Mapping(target = "price", source = "price", qualifiedByName = "mapPrice")
    @Mapping(target = "menuId", expression = "java(product.getMenu() != null ? product.getMenu().getId() : 0)")
    ProductResponse mapProductEntityToResponse(pt.ul.fc.css.tascaeats.Entities.Product product);

    // ─── Restaurant Mappings ──────────────────────────────────────────────────

    @Mapping(target = "cuisineType", source = "cuisineType", qualifiedByName = "mapCuisineType")
    @Mapping(target = "menuId", expression = "java(dto.menuId() != null ? dto.menuId() : 0)")
    @Mapping(target = "menuName", expression = "java(dto.menuName() != null ? dto.menuName() : \"\")")
    @Mapping(target = "averagePrice", source = "averagePrice")
    RestaurantResponse mapRestaurantToResponse(RestaurantResponseDTO dto);

    List<RestaurantResponse> mapRestaurantsToResponse(List<RestaurantResponseDTO> dtos);

    @Mapping(target = "cuisineType", source = "cuisineType", qualifiedByName = "mapCuisineType")
    @Mapping(target = "street", source = "address.street")
    @Mapping(target = "city", source = "address.city")
    @Mapping(target = "menuId", expression = "java(restaurant.getMenu() != null ? restaurant.getMenu().getId() : 0)")
    @Mapping(target = "menuName", expression = "java(restaurant.getMenu() != null ? restaurant.getMenu().getName() : \"\")")
    @Mapping(target = "averagePrice", expression = "java(restaurant.getAveragePrice())")
    RestaurantResponse mapRestaurantEntityToResponse(pt.ul.fc.css.tascaeats.Entities.Restaurant restaurant);

    // ─── Menu Mappings ────────────────────────────────────────────────────────

    MenuResponse mapMenuToResponse(Menu menu);

    List<MenuResponse> mapMenusToResponse(List<Menu> menus);

    // ─── Order Mappings ───────────────────────────────────────────────────────

    @Mapping(target = "state", source = "state", qualifiedByName = "mapOrderStatus")
    @Mapping(target = "addressStreet", source = "address", qualifiedByName = "mapAddressStreet")
    @Mapping(target = "addressCity", source = "address", qualifiedByName = "mapAddressCity")
    @Mapping(target = "total", source = "total", qualifiedByName = "mapTotal")
    OrderResponse mapOrderToResponse(OrderResponseDTO dto);

    List<OrderResponse> mapOrdersToResponse(List<OrderResponseDTO> dtos);

    // ─── Enum Conversion Helper Methods ───────────────────────────────────────

    @org.mapstruct.Named("mapUserType")
    default UserType mapUserType(String typeStr) {
        if (typeStr == null) {
            return UserType.CLIENT;
        }

        return switch (typeStr.toUpperCase()) {
            case "CLIENT" -> UserType.CLIENT;
            case "COURIER" -> UserType.COURIER;
            case "ADMIN" -> UserType.ADMIN;
            default -> UserType.CLIENT;
        };
    }

    @org.mapstruct.Named("mapProductCategory")
    default String mapProductCategory(Object category) {
        return category != null ? category.toString() : "";
    }

    @org.mapstruct.Named("mapPrice")
    default double mapPrice(Number price) {
        return price != null ? price.doubleValue() : 0.0d;
    }

    @org.mapstruct.Named("mapCuisineType")
    default CuisineType mapCuisineType(pt.ul.fc.css.tascaeats.Enums.CuisineType cuisineType) {
        if (cuisineType == null) {
            return CuisineType.CUISINE_TYPE_UNSPECIFIED;
        }

        return switch (cuisineType) {
            case PORTUGUESA -> CuisineType.PORTUGUESA;
            case CHINESA -> CuisineType.CHINESA;
            case ITALIANA -> CuisineType.ITALIANA;
            case FRANCESA -> CuisineType.FRANCESA;
            case JAPONESA -> CuisineType.JAPONESA;
        };
    }

    @org.mapstruct.Named("mapOrderStatus")
    default OrderStatus mapOrderStatus(pt.ul.fc.css.tascaeats.Enums.OrderStatus status) {
        if (status == null) {
            return OrderStatus.ORDER_STATUS_UNSPECIFIED;
        }

        return switch (status) {
            case CREATED -> OrderStatus.CREATED;
            case PAID -> OrderStatus.PAID;
            case PREPARING -> OrderStatus.PREPARING;
            case READY -> OrderStatus.READY;
            case DELIVERING -> OrderStatus.DELIVERING;
            case DELIVERED -> OrderStatus.DELIVERED;
            case CANCELLED -> OrderStatus.CANCELLED;
        };
    }

    @org.mapstruct.Named("mapAddressStreet")
    default String mapAddressStreet(Object address) {
        return address != null && address instanceof pt.ul.fc.css.tascaeats.Entities.Address addr
                ? addr.getStreet()
                : "";
    }

    @org.mapstruct.Named("mapAddressCity")
    default String mapAddressCity(Object address) {
        return address != null && address instanceof pt.ul.fc.css.tascaeats.Entities.Address addr
                ? addr.getCity()
                : "";
    }

    @org.mapstruct.Named("mapTotal")
    default double mapTotal(Number total) {
        return total != null ? total.doubleValue() : 0.0d;
    }

    default String mapLocalDate(java.time.LocalDate date) {
        return date != null ? date.toString() : "";
    }

    default String mapLocalTime(java.time.LocalTime time) {
        return time != null ? time.toString() : "";
    }

    default pt.ul.fc.css.tascaeats.grpc.SubOrderResponse mapSubOrderToResponse(
            pt.ul.fc.css.tascaeats.Dtos.Order.SubOrderResponseDTO dto) {
        return pt.ul.fc.css.tascaeats.grpc.SubOrderResponse.newBuilder()
                .setId(dto.id())
                .setOrderId(dto.orderId() != null ? dto.orderId() : 0)
                .setRestaurantName(dto.restaurantName())
                .setPrice(dto.price())
                .setStatus(pt.ul.fc.css.tascaeats.grpc.OrderStatus.valueOf(dto.status().name()))
                .setClientName(dto.clientName())
                .build();
    }
}
