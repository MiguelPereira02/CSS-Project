package pt.ul.fc.css.JavaFX.Java.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import pt.ul.fc.css.JavaFX.Java.Models.Courier;
import pt.ul.fc.css.tascaeats.grpc.*;

public class ApiClient {
    private static final String HOST = "localhost";
    private static final int PORT = 9090;
    private static final String DELIVERY_BASE_URL = System.getenv().getOrDefault(
            "DELIVERY_SERVICE_BASE_URL",
            "http://localhost:8081/delivery/api/couriers");

    private static final ManagedChannel channel = ManagedChannelBuilder
            .forAddress(HOST, PORT)
            .usePlaintext()
            .build();

    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final TascaEatsServiceGrpc.TascaEatsServiceBlockingStub stub = TascaEatsServiceGrpc
            .newBlockingStub(channel);

    public static LoginResponse login(String name, String password) {
        LoginRequest req = LoginRequest.newBuilder().setName(name).setPassword(password).build();
        return stub.login(req);
    }

    public static UserResponse registerUser(String name, String password, UserType type) {
        RegisterUserRequest req = RegisterUserRequest.newBuilder()
                .setName(name)
                .setPassword(password)
                .setType(type)
                .build();
        return stub.registerUser(req);
    }

    public static UserResponse updateUser(long id, String name, String password) {
        UpdateUserRequest.Builder builder = UpdateUserRequest.newBuilder().setId(id);
        if (name != null && !name.isEmpty()) builder.setName(name);
        if (password != null && !password.isEmpty()) builder.setPassword(password);
        return stub.updateUser(builder.build());
    }

    public static OrderListResponse getAllClientOrders(long clientId) {
        ClientOrderRequest req = ClientOrderRequest.newBuilder().setClientId(clientId).build();
        return stub.getAllClientOrders(req);
    }

    public static OrderListResponse getCourierOrders(long courierId) {
        UserIdRequest req = UserIdRequest.newBuilder().setId(courierId).build();
        return stub.getCourierOrders(req);
    }

    public static OrderResponse processPayment(long orderId, PaymentType type, String detail) {
        PaymentRequest req = PaymentRequest.newBuilder().setOrderId(orderId).setType(type).setDetail(detail).build();
        return stub.processPayment(req);
    }

    public static OrderResponse cancelOrder(long orderId) {
        OrderIdRequest req = OrderIdRequest.newBuilder().setId(orderId).build();
        return stub.cancelOrder(req);
    }

    public static MenuResponse createMenu(String name, long restaurantId) {
        MenuRequest req = MenuRequest.newBuilder().setName(name).setRestaurantId(restaurantId).build();
        return stub.createMenu(req);
    }

    public static MenuResponse updateMenuName(long id, String name) {
        MenuRequest req = MenuRequest.newBuilder().setId(id).setName(name).build();
        return stub.updateMenu(req);
    }

    public static MenuResponse getRestaurantMenu(long restaurantId) {
        RestaurantIdRequest req = RestaurantIdRequest.newBuilder().setId(restaurantId).build();
        return stub.getRestaurantMenu(req);
    }

    public static MenuResponse getMenu(long menuId) {
        MenuIdRequest req = MenuIdRequest.newBuilder().setId(menuId).build();
        return stub.getMenu(req);
    }

    public static MenuResponse attachMenuToRestaurant(long menuId, long restaurantId) {
        AttachMenuRequest req = AttachMenuRequest.newBuilder().setMenuId(menuId).setRestaurantId(restaurantId).build();
        return stub.attachMenuToRestaurant(req);
    }

    public static ProductResponse updateProduct(long id, String name, String description, float price, boolean available) {
        ProductRequest req = ProductRequest.newBuilder()
                .setId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .build();
        return stub.updateProduct(req);
    }

    public static ProductResponse getProduct(long id) {
        ProductIdRequest req = ProductIdRequest.newBuilder().setId(id).build();
        return stub.getProduct(req);
    }

    public static ProductListResponse getMenuProducts(long menuId) {
        MenuIdRequest req = MenuIdRequest.newBuilder().setId(menuId).build();
        return stub.getMenuProducts(req);
    }

    public static ProductResponse createProduct(String name, String description, boolean available, float price,
            String category, long menuId, long restaurantId) {
        ProductRequest req = ProductRequest.newBuilder()
                .setName(name)
                .setDescription(description)
                .setAvailable(available)
                .setPrice(price)
                .setCategory(category)
                .setMenuId(menuId)
                .setRestaurantId(restaurantId)
                .build();
        return stub.createProduct(req);
    }

    public static MenuResponse addProductToMenu(long menuId, long productId) {
        MenuProductRequest req = MenuProductRequest.newBuilder().setMenuId(menuId).setProductId(productId).build();
        return stub.addProductToMenu(req);
    }

    public static MenuResponse removeProductFromMenu(long menuId, long productId) {
        MenuProductRequest req = MenuProductRequest.newBuilder().setMenuId(menuId).setProductId(productId).build();
        return stub.removeProductFromMenu(req);
    }

    public static MenuResponse detachMenuFromRestaurant(long menuId, long restaurantId) {
        AttachMenuRequest req = AttachMenuRequest.newBuilder().setMenuId(menuId).setRestaurantId(restaurantId).build();
        return stub.detachMenuFromRestaurant(req);
    }

    public static void deleteProduct(long id) {
        ProductIdRequest req = ProductIdRequest.newBuilder().setId(id).build();
        stub.deleteProduct(req);
    }

    public static void deleteMenu(long id) {
        MenuIdRequest req = MenuIdRequest.newBuilder().setId(id).build();
        stub.deleteMenu(req);
    }

    public static RestaurantResponse createRestaurant(String name, String nif, String street, String city, long adminId,
            CuisineType cuisineType) {
        RestaurantRequest req = RestaurantRequest.newBuilder()
                .setName(name)
                .setNif(nif)
                .setStreet(street)
                .setCity(city)
                .setAdminId(adminId)
                .setCuisineType(cuisineType)
                .build();
        return stub.createRestaurant(req);
    }

    public static RestaurantResponse assignAdminToRestaurant(long restaurantId, long adminId) {
        AssignAdminRequest req = AssignAdminRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .setAdminId(adminId)
                .build();
        return stub.assignAdminToRestaurant(req);
    }

    public static RestaurantResponse updateRestaurant(long id, String name, String nif, String street, String city,
            boolean open, CuisineType cuisineType) {
        RestaurantRequest req = RestaurantRequest.newBuilder()
                .setId(id)
                .setName(name)
                .setNif(nif)
                .setStreet(street)
                .setCity(city)
                .setOpen(open)
                .setCuisineType(cuisineType)
                .build();
        return stub.updateRestaurant(req);
    }

    public static void deleteRestaurant(long id) {
        RestaurantIdRequest req = RestaurantIdRequest.newBuilder().setId(id).build();
        stub.deleteRestaurant(req);
    }

    public static RestaurantResponse getAdminRestaurant(long restaurantId) {
        RestaurantIdRequest req = RestaurantIdRequest.newBuilder().setId(restaurantId).build();
        return stub.getAdminRestaurant(req);
    }

    public static UserListResponse getAllUsers() {
        return stub.getAllUsers(Empty.newBuilder().build());
    }

    public static void deleteUser(long id) {
        UserIdRequest req = UserIdRequest.newBuilder().setId(id).build();
        stub.deleteUser(req);
    }

    public static UserResponse updateUser(long id, String name) {
        UpdateUserRequest req = UpdateUserRequest.newBuilder().setId(id).setName(name).build();
        return stub.updateUser(req);
    }

    public static RestaurantListResponse getAdminRestaurants(long adminId) {
        UserIdRequest req = UserIdRequest.newBuilder().setId(adminId).build();
        return stub.getAdminRestaurants(req);
    }

    public static void shutdown() {
        channel.shutdownNow();
    }
    public static SubOrderListResponse getRestaurantSubOrders(long restaurantId) {
        RestaurantIdRequest req = RestaurantIdRequest.newBuilder().setId(restaurantId).build();
        return stub.getRestaurantSubOrders(req);
    }

    public static SubOrderResponse updateSubOrderStatus(long subOrderId, OrderStatus status) {
        UpdateSubOrderStatusRequest req = UpdateSubOrderStatusRequest.newBuilder()
                .setSubOrderId(subOrderId)
                .setStatus(status)
                .build();
        return stub.updateSubOrderStatus(req);
    }

    public static RestaurantListResponse searchRestaurants(String name, String city, CuisineType cuisineType, Integer minStars,
                                                           Integer minOrders, Integer maxOrders,
                                                           Integer minReviews, Integer maxReviews,
                                                           Double minPrice, Double maxPrice,
                                                           Boolean isOpen) {
        RestaurantSearchRequest.Builder builder = RestaurantSearchRequest.newBuilder();
        if (name != null) builder.setName(name);
        if (city != null) builder.setCity(city);
        if (cuisineType != null) builder.setCuisineType(cuisineType);
        if (minStars != null) builder.setMinStars(minStars);
        if (minOrders != null) builder.setMinOrders(minOrders);
        if (maxOrders != null) builder.setMaxOrders(maxOrders);
        if (minReviews != null) builder.setMinReviews(minReviews);
        if (maxReviews != null) builder.setMaxReviews(maxReviews);
        if (minPrice != null) builder.setMinAveragePrice(minPrice);
        if (maxPrice != null) builder.setMaxAveragePrice(maxPrice);
        if (isOpen != null) builder.setOpen(isOpen);
        return stub.searchRestaurants(builder.build());
    }

    // ─── Statistics ───

    public static double getAverageChange() {
        return stub.getAverageChange(Empty.newBuilder().build()).getValue();
    }

    public static ProductResponse getMostRequestedProduct(long restaurantId) {
        RestaurantIdRequest req = RestaurantIdRequest.newBuilder().setId(restaurantId).build();
        return stub.getMostRequestedProduct(req);
    }

    public static UserResponse getTopCourierForRestaurant(long restaurantId) {
        RestaurantIdRequest req = RestaurantIdRequest.newBuilder().setId(restaurantId).build();
        return stub.getTopCourierForRestaurant(req);
    }

    public static RestaurantResponse getMostPopularRestaurantInFranchise(String name) {
        RestaurantNameRequest req = RestaurantNameRequest.newBuilder().setName(name).build();
        return stub.getMostPopularRestaurantInFranchise(req);
    }

    public static UserResponse getTopClientInInterval(String startDate, String endDate) {
        TimeIntervalRequest req = TimeIntervalRequest.newBuilder()
                .setStartDate(startDate)
                .setEndDate(endDate)
                .build();
        return stub.getTopClientInInterval(req);
    }

    public static void updateCourierAvailability(long courierId, boolean available) {
        CourierAvailabilityRequest req = CourierAvailabilityRequest.newBuilder()
                .setCourierId(courierId)
                .setAvailable(available)
                .build();
        stub.updateCourierAvailability(req);
    }

    public static List<Courier> getAllCouriers() {
        return fetchCouriers(DELIVERY_BASE_URL);
    }

    public static List<Courier> getAvailableCouriers() {
        return fetchCouriers(DELIVERY_BASE_URL + "/available");
    }

    public static List<Courier> searchCouriersByName(String name) {
        return fetchCouriers(DELIVERY_BASE_URL + "/search/name?name=" + encodeQueryValue(name));
    }

    public static List<Courier> searchCouriersByDeliveryCount(int minDeliveries, int maxDeliveries) {
        String url = DELIVERY_BASE_URL + "/couriers/by-deliveries-count?minDeliveries=" + minDeliveries
                + "&maxDeliveries=" + maxDeliveries;
        return fetchCouriers(url);
    }

    private static List<Courier> fetchCouriers(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                // No couriers found for this query - return empty list so UI clears results
                return java.util.Collections.emptyList();
            }

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IOException(buildCourierErrorMessage(url, response.statusCode(), response.body()));
            }

            return parseCouriers(response.body());
        } catch (Exception e) {
            throw new RuntimeException("Erro ao obter entregadores: " + e.getMessage(), e);
        }
    }

    private static String buildCourierErrorMessage(String url, int statusCode, String body) {
        if (statusCode == 404) {
            if (url.contains("/search/name")) {
                return "Não existe nenhum entregador com esse nome.";
            }
            if (url.contains("/couriers/by-deliveries-count")) {
                return "Não existe nenhum entregador com esse número de entregas.";
            }
            if (url.endsWith("/available")) {
                return "Não existe nenhum entregador disponível.";
            }
            return "Não existe nenhum entregador.";
        }

        if (body != null && !body.isBlank()) {
            return "Erro ao obter entregadores: " + body;
        }

        return "Erro ao obter entregadores (HTTP " + statusCode + ").";
    }

    private static List<Courier> parseCouriers(String json) throws IOException {
        JsonNode root = objectMapper.readTree(json);
        List<Courier> couriers = new ArrayList<>();

        if (root.isArray()) {
            for (JsonNode node : root) {
                long id = node.path("id").asLong();
                String name = node.path("name").asText("");
                couriers.add(new Courier(id, name, "", false));
            }
        }

        return couriers;
    }

    private static String encodeQueryValue(String value) {
        try {
            return java.net.URLEncoder.encode(value == null ? "" : value, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    public static OrderResponse updateOrderStatus(long orderId, OrderStatus status) {
        UpdateOrderStatusRequest req = UpdateOrderStatusRequest.newBuilder()
                .setOrderId(orderId)
                .setStatus(status)
                .build();
        return stub.updateOrderStatus(req);
    }
}
