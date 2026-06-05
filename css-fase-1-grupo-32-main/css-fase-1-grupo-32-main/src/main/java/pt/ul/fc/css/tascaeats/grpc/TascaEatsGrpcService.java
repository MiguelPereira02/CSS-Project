package pt.ul.fc.css.tascaeats.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.tascaeats.Dtos.Order.OrderResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductUpdateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Restaurant.RestaurantResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.Restaurant.RestaurantUpdateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Restaurant.RestaurantCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.User.UserLoginDTO;
import pt.ul.fc.css.tascaeats.Dtos.User.UserResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.User.UserCreateDTO;
import pt.ul.fc.css.tascaeats.Entities.Menu;
import pt.ul.fc.css.tascaeats.Services.MenuService;
import pt.ul.fc.css.tascaeats.Services.OrderService;
import pt.ul.fc.css.tascaeats.Services.ProductService;
import pt.ul.fc.css.tascaeats.Services.RestaurantService;
import pt.ul.fc.css.tascaeats.Services.UserService;

import java.util.List;

@GrpcService
@Transactional
public class TascaEatsGrpcService extends TascaEatsServiceGrpc.TascaEatsServiceImplBase {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private MenuService menuService;

    @Autowired
    private pt.ul.fc.css.tascaeats.Services.StatisticsService statisticsService;

    @Autowired
    private GrpcMapper grpcMapper;

    @Autowired
    private pt.ul.fc.css.tascaeats.kafka.KafkaCourierProducer kafkaCourierProducer;

    // ─── Login ────────────────────────────────────────────────────────────────

    @Override
    public void login(LoginRequest request, StreamObserver<LoginResponse> responseObserver) {
        try {
            UserLoginDTO dto = new UserLoginDTO(request.getName(), request.getPassword());
            UserResponseDTO result = userService.loginUser(dto);

            LoginResponse.Builder builder = LoginResponse.newBuilder()
                    .setId(result.id())
                    .setName(result.name())
                    .setType(grpcMapper.mapUserType(result.type()))
                    .setAuthenticated(true);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── RegisterUser ─────────────────────────────────────────────────────────

    @Override
    public void registerUser(RegisterUserRequest request, StreamObserver<UserResponse> responseObserver) {
        try {
            UserCreateDTO dto = new UserCreateDTO(
                    request.getName(),
                    request.getPassword(),
                    convertGrpcUserTypeToLocal(request.getType()));
            UserResponseDTO result = userService.createUser(dto);
            UserResponse response = grpcMapper.mapUserToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── UpdateUser ───────────────────────────────────────────────────────────

    @Override
    public void updateUser(UpdateUserRequest request, StreamObserver<UserResponse> responseObserver) {
        try {
            UserLoginDTO dto = new UserLoginDTO(
                    request.getName(),
                    request.getPassword());
            UserResponseDTO result = userService.updateUser(request.getId(), dto);
            UserResponse response = grpcMapper.mapUserToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── Statistics ──────────────────────────────────────────────────────────

    @Override
    public void getAverageChange(Empty request, StreamObserver<StatsValueResponse> responseObserver) {
        try {
            Double avg = statisticsService.getAverageCashChange();
            responseObserver.onNext(StatsValueResponse.newBuilder().setValue(avg).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getMostRequestedProduct(RestaurantIdRequest request, StreamObserver<ProductResponse> responseObserver) {
        try {
            var product = statisticsService.getMostRequestedProductInRestaurant(request.getId());
            if (product == null) {
                responseObserver.onError(Status.NOT_FOUND.withDescription("No products found").asRuntimeException());
                return;
            }
            responseObserver.onNext(grpcMapper.mapProductEntityToResponse(product));
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getTopCourierForRestaurant(RestaurantIdRequest request, StreamObserver<UserResponse> responseObserver) {
        try {
            var courier = statisticsService.getTopCourierForRestaurant(request.getId());
            if (courier == null) {
                responseObserver.onError(Status.NOT_FOUND.withDescription("No courier found").asRuntimeException());
                return;
            }
            responseObserver.onNext(grpcMapper.mapUserEntityToResponse(courier));
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getMostPopularRestaurantInFranchise(RestaurantNameRequest request,
            StreamObserver<RestaurantResponse> responseObserver) {
        try {
            var rest = statisticsService.getMostPopularRestaurantInFranchise(request.getName());
            if (rest == null) {
                responseObserver.onError(Status.NOT_FOUND.withDescription("No restaurant found").asRuntimeException());
                return;
            }
            responseObserver.onNext(grpcMapper.mapRestaurantEntityToResponse(rest));
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getTopClientInInterval(TimeIntervalRequest request, StreamObserver<UserResponse> responseObserver) {
        try {
            java.time.LocalDate start = java.time.LocalDate.parse(request.getStartDate());
            java.time.LocalDate end = java.time.LocalDate.parse(request.getEndDate());
            var client = statisticsService.getTopClientInInterval(start, end);
            if (client == null) {
                responseObserver.onError(Status.NOT_FOUND.withDescription("No client found").asRuntimeException());
                return;
            }
            responseObserver.onNext(grpcMapper.mapUserEntityToResponse(client));
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── DeleteUser ───────────────────────────────────────────────────────────

    @Override
    public void deleteUser(UserIdRequest request, StreamObserver<Empty> responseObserver) {
        try {
            userService.deleteUser(request.getId());
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── GetCourierOrders ─────────────────────────────────────────────────────

    @Transactional
    @Override
    public void getCourierOrders(UserIdRequest request, StreamObserver<OrderListResponse> responseObserver) {
        try {
            List<OrderResponseDTO> orders = orderService.getOrdersByCourier(request.getId());
            OrderListResponse response = OrderListResponse.newBuilder()
                    .addAllOrders(grpcMapper.mapOrdersToResponse(orders))
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── GetCourier ───────────────────────────────────────────────────────────

    @Override
    public void getCourier(UserIdRequest request, StreamObserver<UserResponse> responseObserver) {
        try {
            UserResponseDTO result = userService.getUserById(request.getId());
            UserResponse response = grpcMapper.mapUserToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── GetAdminRestaurants ──────────────────────────────────────────────────
    @Override
    public void getAdminRestaurants(UserIdRequest request, StreamObserver<RestaurantListResponse> responseObserver) {
        try {
            List<RestaurantResponseDTO> restaurants = restaurantService.getRestaurantsByAdmin(request.getId());

            RestaurantListResponse.Builder builder = RestaurantListResponse.newBuilder();
            for (RestaurantResponseDTO r : restaurants) {
                RestaurantResponse response = grpcMapper.mapRestaurantToResponse(r);
                builder.addRestaurants(response);
            }

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();

        } catch (org.springframework.web.server.ResponseStatusException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getReason()).asRuntimeException());
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            responseObserver.onError(
                    Status.INTERNAL.withDescription("Erro ao listar: " + msg).asRuntimeException());
        }
    }

    // ─── GetAdminRestaurant ───────────────────────────────────────────────────

    @Override
    public void getAdminRestaurant(RestaurantIdRequest request, StreamObserver<RestaurantResponse> responseObserver) {
        try {
            RestaurantResponseDTO result = restaurantService.getRestaurantById(request.getId());
            RestaurantResponse response = grpcMapper.mapRestaurantToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── CreateRestaurant ─────────────────────────────────────────────────────

    @Override
    public void createRestaurant(RestaurantRequest request, StreamObserver<RestaurantResponse> responseObserver) {
        try {
            RestaurantCreateDTO dto = new RestaurantCreateDTO(
                    request.getName(),
                    request.getNif(),
                    request.getStreet(),
                    request.getCity(),
                    request.getAdminId(),
                    convertGrpcCuisineTypeToLocal(request.getCuisineType()));
            RestaurantResponseDTO result = restaurantService.createRestaurant(dto);
            RestaurantResponse response = grpcMapper.mapRestaurantToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (org.springframework.web.server.ResponseStatusException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getReason()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            responseObserver.onError(
                    Status.INTERNAL.withDescription("Erro Interno: " + msg).asRuntimeException());
        }
    }

    // ─── AssignAdminToRestaurant ─────────────────────────────────────────────
    @Override
    public void assignAdminToRestaurant(AssignAdminRequest request,
            StreamObserver<RestaurantResponse> responseObserver) {
        try {
            RestaurantResponseDTO result = restaurantService.assignAdmin(request.getRestaurantId(),
                    request.getAdminId());
            RestaurantResponse response = grpcMapper.mapRestaurantToResponse(result);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── UpdateRestaurant ─────────────────────────────────────────────────────

    @Override
    public void updateRestaurant(RestaurantRequest request, StreamObserver<RestaurantResponse> responseObserver) {
        try {
            RestaurantUpdateDTO dto = new RestaurantUpdateDTO(
                    request.getId(),
                    request.getName(),
                    request.getNif(),
                    request.getStreet(),
                    request.getCity(),
                    request.getOpen(),
                    convertGrpcCuisineTypeToLocal(request.getCuisineType()));
            RestaurantResponseDTO result = restaurantService.updateRestaurant(dto);
            RestaurantResponse response = grpcMapper.mapRestaurantToResponse(result);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (org.springframework.web.server.ResponseStatusException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getReason()).asRuntimeException());
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            responseObserver.onError(
                    Status.INTERNAL.withDescription("Erro ao atualizar: " + msg).asRuntimeException());
        }
    }

    // ─── DeleteRestaurant ─────────────────────────────────────────────────────

    @Override
    public void deleteRestaurant(RestaurantIdRequest request, StreamObserver<Empty> responseObserver) {
        try {
            restaurantService.deleteRestaurant(request.getId());
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (org.springframework.web.server.ResponseStatusException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getReason()).asRuntimeException());
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            responseObserver.onError(
                    Status.INTERNAL.withDescription("Erro ao remover: " + msg).asRuntimeException());
        }
    }

    // ─── ChangeRestaurantState ────────────────────────────────────────────────

    @Override
    public void changeRestaurantState(RestaurantStateRequest request,
            StreamObserver<RestaurantResponse> responseObserver) {
        try {
            RestaurantResponseDTO result = restaurantService.changeStateRestaurant(request.getId(), request.getOpen());
            RestaurantResponse response = grpcMapper.mapRestaurantToResponse(result);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── GetMenu ───────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public void getMenu(MenuIdRequest request, StreamObserver<MenuResponse> responseObserver) {
        try {
            Menu menu = menuService.getMenuById(request.getId());
            MenuResponse response = grpcMapper.mapMenuToResponse(menu);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── GetRestaurantMenu ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public void getRestaurantMenu(RestaurantIdRequest request, StreamObserver<MenuResponse> responseObserver) {
        try {
            RestaurantResponseDTO restaurant = restaurantService.getRestaurantById(request.getId());
            if (restaurant.menuId() != null) {
                Menu menu = menuService.getMenuById(restaurant.menuId());
                MenuResponse response = grpcMapper.mapMenuToResponse(menu);
                responseObserver.onNext(response);
                responseObserver.onCompleted();
            } else {
                responseObserver.onError(
                        Status.NOT_FOUND.withDescription("Restaurant does not have a menu").asRuntimeException());
            }
        } catch (Exception e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void createMenu(pt.ul.fc.css.tascaeats.grpc.MenuRequest request,
            StreamObserver<MenuResponse> responseObserver) {
        try {
            pt.ul.fc.css.tascaeats.Entities.Menu menu = menuService.createMenu(request.getName());
            if (request.getRestaurantId() > 0) {
                menuService.associateMenuToRestaurant(menu.getId(), request.getRestaurantId());
            }
            MenuResponse response = grpcMapper.mapMenuToResponse(menu);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void updateMenu(pt.ul.fc.css.tascaeats.grpc.MenuRequest request,
            StreamObserver<MenuResponse> responseObserver) {
        try {
            pt.ul.fc.css.tascaeats.Entities.Menu menu = menuService.updateMenuName(request.getId(), request.getName());
            MenuResponse response = grpcMapper.mapMenuToResponse(menu);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void deleteMenu(pt.ul.fc.css.tascaeats.grpc.MenuIdRequest request, StreamObserver<Empty> responseObserver) {
        try {
            menuService.deleteMenu(request.getId());
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void attachMenuToRestaurant(pt.ul.fc.css.tascaeats.grpc.AttachMenuRequest request,
            StreamObserver<MenuResponse> responseObserver) {
        try {
            menuService.associateMenuToRestaurant(request.getMenuId(), request.getRestaurantId());
            pt.ul.fc.css.tascaeats.Entities.Menu menu = menuService.getMenuById(request.getMenuId());
            MenuResponse response = grpcMapper.mapMenuToResponse(menu);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void addProductToMenu(pt.ul.fc.css.tascaeats.grpc.MenuProductRequest request,
            StreamObserver<MenuResponse> responseObserver) {
        try {
            menuService.addProductToMenu(request.getMenuId(), request.getProductId());
            pt.ul.fc.css.tascaeats.Entities.Menu menu = menuService.getMenuById(request.getMenuId());
            MenuResponse response = grpcMapper.mapMenuToResponse(menu);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void removeProductFromMenu(pt.ul.fc.css.tascaeats.grpc.MenuProductRequest request,
            StreamObserver<MenuResponse> responseObserver) {
        try {
            menuService.removeProductFromMenu(request.getMenuId(), request.getProductId());
            pt.ul.fc.css.tascaeats.Entities.Menu menu = menuService.getMenuById(request.getMenuId());
            MenuResponse response = grpcMapper.mapMenuToResponse(menu);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void detachMenuFromRestaurant(pt.ul.fc.css.tascaeats.grpc.AttachMenuRequest request,
            StreamObserver<MenuResponse> responseObserver) {
        try {
            menuService.detachMenuFromRestaurant(request.getRestaurantId());
            pt.ul.fc.css.tascaeats.Entities.Menu menu = menuService.getMenuById(request.getMenuId());
            MenuResponse response = grpcMapper.mapMenuToResponse(menu);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── GetProduct ────────────────────────────────────────────────────────────

    @Override
    public void getProduct(ProductIdRequest request, StreamObserver<ProductResponse> responseObserver) {
        try {
            ProductResponseDTO result = new ProductResponseDTO(productService.getProductById(request.getId()));
            ProductResponse response = grpcMapper.mapProductToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── GetMenuProducts ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public void getMenuProducts(MenuIdRequest request, StreamObserver<ProductListResponse> responseObserver) {
        try {
            List<ProductResponseDTO> products = menuService.getProductsByMenuId(request.getId());

            ProductListResponse.Builder builder = ProductListResponse.newBuilder();
            for (ProductResponseDTO p : products) {
                ProductResponse response = grpcMapper.mapProductToResponse(p);
                builder.addProducts(response);
            }

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── CreateProduct ────────────────────────────────────────────────────────

    @Override
    public void createProduct(ProductRequest request,
            StreamObserver<ProductResponse> responseObserver) {
        try {
            ProductCreateDTO dto = new ProductCreateDTO(
                    request.getName(),
                    request.getDescription(),
                    request.getAvailable(),
                    (float) request.getPrice(),
                    pt.ul.fc.css.tascaeats.Enums.ProductCategory.valueOf(request.getCategory()));
            ProductResponseDTO result = productService.createProduct(dto);

            if (request.getMenuId() > 0) {
                menuService.addProductToMenu(request.getMenuId(), result.id());
            }

            ProductResponse response = grpcMapper.mapProductToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── UpdateProduct ────────────────────────────────────────────────────────

    @Override
    public void updateProduct(ProductRequest request,
            StreamObserver<ProductResponse> responseObserver) {
        try {
            ProductUpdateDTO dto = new ProductUpdateDTO(
                    request.getName(),
                    request.getDescription(),
                    (float) request.getPrice(),
                    request.getAvailable());
            ProductResponseDTO result = productService.productUpdate(request.getId(), dto);
            ProductResponse response = grpcMapper.mapProductToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── DeleteProduct ────────────────────────────────────────────────────────
    // ver
    @Override
    public void deleteProduct(ProductIdRequest request, StreamObserver<Empty> responseObserver) {
        try {
            productService.deleteProduct(request.getId());
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getOrder(OrderIdRequest request, StreamObserver<OrderResponse> responseObserver) {
        try {
            OrderResponseDTO result = orderService.getOrderById(request.getId());
            OrderResponse response = grpcMapper.mapOrderToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── GetAllClientOrders ───────────────────────────────────────────────────

    @Transactional
    @Override
    public void getAllClientOrders(pt.ul.fc.css.tascaeats.grpc.ClientOrderRequest request,
            StreamObserver<OrderListResponse> responseObserver) {
        try {
            List<OrderResponseDTO> orders = orderService.getOrdersByClient(request.getClientId());

            OrderListResponse.Builder builder = OrderListResponse.newBuilder();
            for (OrderResponseDTO o : orders) {
                OrderResponse response = grpcMapper.mapOrderToResponse(o);
                builder.addOrders(response);
            }

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void searchRestaurants(pt.ul.fc.css.tascaeats.grpc.RestaurantSearchRequest request,
            StreamObserver<pt.ul.fc.css.tascaeats.grpc.RestaurantListResponse> responseObserver) {
        try {
            String name = request.hasName() ? request.getName() : null;
            String city = request.hasCity() ? request.getCity() : null;
            pt.ul.fc.css.tascaeats.Enums.CuisineType cuisineType = request.hasCuisineType()
                    ? pt.ul.fc.css.tascaeats.Enums.CuisineType.valueOf(request.getCuisineType().name())
                    : null;
            Integer minStars = request.hasMinStars() ? request.getMinStars() : null;
            Integer minOrders = request.hasMinOrders() ? request.getMinOrders() : null;
            Integer maxOrders = request.hasMaxOrders() ? request.getMaxOrders() : null;
            Integer minReviews = request.hasMinReviews() ? request.getMinReviews() : null;
            Integer maxReviews = request.hasMaxReviews() ? request.getMaxReviews() : null;
            Double minPrice = request.hasMinAveragePrice() ? request.getMinAveragePrice() : null;
            Double maxPrice = request.hasMaxAveragePrice() ? request.getMaxAveragePrice() : null;
            Boolean isOpen = request.hasOpen() ? request.getOpen() : null;

            List<RestaurantResponseDTO> results = restaurantService.searchRestaurants(name, city, cuisineType, minStars,
                    minOrders, maxOrders, minReviews, maxReviews, minPrice, maxPrice, isOpen);

            pt.ul.fc.css.tascaeats.grpc.RestaurantListResponse.Builder builder = pt.ul.fc.css.tascaeats.grpc.RestaurantListResponse
                    .newBuilder();
            for (RestaurantResponseDTO r : results) {
                builder.addRestaurants(grpcMapper.mapRestaurantToResponse(r));
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── ProcessPayment ───────────────────────────────────────────────────────

    @Override
    public void processPayment(pt.ul.fc.css.tascaeats.grpc.PaymentRequest request,
            StreamObserver<pt.ul.fc.css.tascaeats.grpc.OrderResponse> responseObserver) {
        try {
            pt.ul.fc.css.tascaeats.Enums.PaymentType paymentType = convertGrpcPaymentTypeToLocal(request.getType());
            OrderResponseDTO result = orderService.registPaymentOrder(request.getOrderId(), paymentType,
                    request.getDetail());
            pt.ul.fc.css.tascaeats.grpc.OrderResponse response = grpcMapper.mapOrderToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── UpdateOrderStatus ────────────────────────────────────────────────────

    @Override
    public void updateOrderStatus(pt.ul.fc.css.tascaeats.grpc.UpdateOrderStatusRequest request,
            StreamObserver<pt.ul.fc.css.tascaeats.grpc.OrderResponse> responseObserver) {
        try {
            pt.ul.fc.css.tascaeats.Enums.OrderStatus status = convertGrpcOrderStatusToLocal(request.getStatus());
            OrderResponseDTO result = orderService.updateStatusOrder(request.getOrderId(), status);
            pt.ul.fc.css.tascaeats.grpc.OrderResponse response = grpcMapper.mapOrderToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    // ─── CancelOrder ──────────────────────────────────────────────────────────

    @Override
    public void cancelOrder(OrderIdRequest request, StreamObserver<OrderResponse> responseObserver) {
        try {
            OrderResponseDTO result = orderService.cancelOrder(request.getId());
            OrderResponse response = grpcMapper.mapOrderToResponse(result);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Transactional
    @Override
    public void getRestaurantSubOrders(RestaurantIdRequest request,
            StreamObserver<SubOrderListResponse> responseObserver) {
        try {
            List<pt.ul.fc.css.tascaeats.Dtos.Order.SubOrderResponseDTO> results = orderService
                    .getRestaurantSubOrders(request.getId());
            SubOrderListResponse.Builder builder = SubOrderListResponse.newBuilder();
            for (pt.ul.fc.css.tascaeats.Dtos.Order.SubOrderResponseDTO dto : results) {
                builder.addSubOrders(grpcMapper.mapSubOrderToResponse(dto));
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Transactional
    @Override
    public void updateSubOrderStatus(UpdateSubOrderStatusRequest request,
            StreamObserver<SubOrderResponse> responseObserver) {
        try {
            pt.ul.fc.css.tascaeats.Dtos.Order.SubOrderResponseDTO result = orderService.updateSubOrderStatus(
                    request.getSubOrderId(),
                    pt.ul.fc.css.tascaeats.Enums.OrderStatus.valueOf(request.getStatus().name()));
            responseObserver.onNext(grpcMapper.mapSubOrderToResponse(result));
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    private pt.ul.fc.css.tascaeats.Enums.PaymentType convertGrpcPaymentTypeToLocal(
            pt.ul.fc.css.tascaeats.grpc.PaymentType type) {
        return switch (type) {
            case MBWAY -> pt.ul.fc.css.tascaeats.Enums.PaymentType.MBWAY;
            case CASH -> pt.ul.fc.css.tascaeats.Enums.PaymentType.CASH;
            case CARD -> pt.ul.fc.css.tascaeats.Enums.PaymentType.CARD;
            default -> pt.ul.fc.css.tascaeats.Enums.PaymentType.CASH;
        };
    }

    private pt.ul.fc.css.tascaeats.Enums.OrderStatus convertGrpcOrderStatusToLocal(
            pt.ul.fc.css.tascaeats.grpc.OrderStatus status) {
        return switch (status) {
            case CREATED -> pt.ul.fc.css.tascaeats.Enums.OrderStatus.CREATED;
            case PAID -> pt.ul.fc.css.tascaeats.Enums.OrderStatus.PAID;
            case PREPARING -> pt.ul.fc.css.tascaeats.Enums.OrderStatus.PREPARING;
            case READY -> pt.ul.fc.css.tascaeats.Enums.OrderStatus.READY;
            case DELIVERING -> pt.ul.fc.css.tascaeats.Enums.OrderStatus.DELIVERING;
            case DELIVERED -> pt.ul.fc.css.tascaeats.Enums.OrderStatus.DELIVERED;
            case CANCELLED -> pt.ul.fc.css.tascaeats.Enums.OrderStatus.CANCELLED;
            default -> pt.ul.fc.css.tascaeats.Enums.OrderStatus.CREATED;
        };
    }

    private pt.ul.fc.css.tascaeats.Enums.UserType convertGrpcUserTypeToLocal(
            pt.ul.fc.css.tascaeats.grpc.UserType type) {
        return switch (type) {
            case CLIENT -> pt.ul.fc.css.tascaeats.Enums.UserType.CLIENT;
            case COURIER -> pt.ul.fc.css.tascaeats.Enums.UserType.COURIER;
            case ADMIN -> pt.ul.fc.css.tascaeats.Enums.UserType.ADMIN;
            default -> pt.ul.fc.css.tascaeats.Enums.UserType.CLIENT;
        };
    }

    private pt.ul.fc.css.tascaeats.Enums.CuisineType convertGrpcCuisineTypeToLocal(
            pt.ul.fc.css.tascaeats.grpc.CuisineType type) {
        if (type == null)
            return pt.ul.fc.css.tascaeats.Enums.CuisineType.PORTUGUESA;
        return switch (type) {
            case PORTUGUESA -> pt.ul.fc.css.tascaeats.Enums.CuisineType.PORTUGUESA;
            case CHINESA -> pt.ul.fc.css.tascaeats.Enums.CuisineType.CHINESA;
            case ITALIANA -> pt.ul.fc.css.tascaeats.Enums.CuisineType.ITALIANA;
            case FRANCESA -> pt.ul.fc.css.tascaeats.Enums.CuisineType.FRANCESA;
            case JAPONESA -> pt.ul.fc.css.tascaeats.Enums.CuisineType.JAPONESA;
            default -> pt.ul.fc.css.tascaeats.Enums.CuisineType.PORTUGUESA;
        };
    }

    @Override
    public void updateCourierAvailability(CourierAvailabilityRequest request,
            StreamObserver<Empty> responseObserver) {
        try {
            kafkaCourierProducer.sendCourierAvailabilityUpdated(request.getCourierId(), request.getAvailable());
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }
}