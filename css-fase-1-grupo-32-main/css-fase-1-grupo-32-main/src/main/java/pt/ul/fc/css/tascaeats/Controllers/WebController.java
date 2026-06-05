package pt.ul.fc.css.tascaeats.Controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pt.ul.fc.css.tascaeats.Enums.UserType;
import pt.ul.fc.css.tascaeats.Enums.CuisineType;
import pt.ul.fc.css.tascaeats.Enums.ProductCategory;

import pt.ul.fc.css.tascaeats.Dtos.Restaurant.*;
import pt.ul.fc.css.tascaeats.Dtos.User.*;
import pt.ul.fc.css.tascaeats.Dtos.Order.*;
import pt.ul.fc.css.tascaeats.Dtos.Product.*;

import pt.ul.fc.css.tascaeats.Entities.Address;

import pt.ul.fc.css.tascaeats.Services.MenuService;
import pt.ul.fc.css.tascaeats.Services.OrderService;
import pt.ul.fc.css.tascaeats.Services.RestaurantService;
import pt.ul.fc.css.tascaeats.Services.SubOrderService;
import pt.ul.fc.css.tascaeats.Services.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class WebController {
    private final UserService userService;
    private final OrderService orderService;
    private final SubOrderService subOrderService;
    private final RestaurantService restaurantService;
    private final MenuService menuService;

    public WebController(UserService userService, OrderService orderService,
            SubOrderService subOrderService, RestaurantService restaurantService,
            MenuService menuService) {

        this.userService = userService;
        this.orderService = orderService;
        this.subOrderService = subOrderService;
        this.restaurantService = restaurantService;
        this.menuService = menuService;
    }

    // Home
    @GetMapping("/")
    public String home() {
        return "redirect:/web/user/login";
    }

    // ----------------- User -----------------
    // User login
    @GetMapping("/web/user/login")
    public String loginForm() {
        return "user-login";
    }

    @PostMapping("/web/user/login")
    public String login(@RequestParam String username, @RequestParam String password,
            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            UserResponseDTO user = userService.loginUser(new UserLoginDTO(username, password));
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "Credenciais inválidas. Tente novamente.");
                return "redirect:/web/user/login";
            }
            session.setAttribute("loggedUser", user);
            return "redirect:/web/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Credenciais inválidas. Tente novamente.");
            return "redirect:/web/user/login";
        }
    }

    @GetMapping("/web/user/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/web/user/login";
    }

    // User sign-in
    @GetMapping("/web/user/sigin")
    public String siginForm() {
        return "user-sigin";
    }

    @PostMapping("/web/user/sigin")
    public String sigin(@RequestParam String username, @RequestParam String password,
            RedirectAttributes redirectAttributes) {
        try {
            UserResponseDTO user = userService.createUser(new UserCreateDTO(username, password, UserType.CLIENT));
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "Erro ao criar conta. Tente novamente.");
                return "redirect:/web/user/login";
            }
            redirectAttributes.addFlashAttribute("success", "Conta criada com sucesso. Por favor inicie sessão.");
            return "redirect:/web/user/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao criar conta: " + e.getMessage());
            return "redirect:/web/user/sigin";
        }
    }

    // ----------------- Dashboard -----------------

    @GetMapping("/web/dashboard")
    public String dashboard(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) CuisineType cuisineType,
            @RequestParam(required = false) Integer minOrders,
            @RequestParam(required = false) Integer maxOrders,
            @RequestParam(required = false) Integer minReviews,
            @RequestParam(required = false) Integer maxReviews,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Boolean isOpen,
            HttpSession session, Model model) {
        UserResponseDTO user = (UserResponseDTO) session.getAttribute("loggedUser");
        if (user == null)
            return "redirect:/web/user/login";

        model.addAttribute("user", user);

        try {
            boolean hasFilter = (name != null && !name.isBlank()) || (city != null && !city.isBlank())
                    || cuisineType != null ||
                    minOrders != null || maxOrders != null || minReviews != null || maxReviews != null ||
                    minPrice != null || maxPrice != null || isOpen != null;

            if (hasFilter) {
                List<RestaurantResponseDTO> restaurants = restaurantService.searchRestaurants(
                        name, city, cuisineType, null, minOrders, maxOrders, minReviews, maxReviews, minPrice, maxPrice,
                        isOpen);
                model.addAttribute("restaurants", restaurants);
                model.addAttribute("searched", true);
            } else {
                model.addAttribute("restaurants", List.of());
                model.addAttribute("searched", false);
            }

            model.addAttribute("name", name);
            model.addAttribute("city", city);
            model.addAttribute("cuisineType", cuisineType);
            model.addAttribute("minOrders", minOrders);
            model.addAttribute("maxOrders", maxOrders);
            model.addAttribute("minReviews", minReviews);
            model.addAttribute("maxReviews", maxReviews);
            model.addAttribute("minPrice", minPrice);
            model.addAttribute("maxPrice", maxPrice);
            model.addAttribute("isOpen", isOpen);
            model.addAttribute("cuisineTypes", CuisineType.values());

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "dashboard";
    }

    @GetMapping({ "/web/dashboard/by-name", "/web/dashboard/by-city", "/web/dashboard/by-cuisine",
            "/web/dashboard/by-orders-count", "/web/dashboard/by-reviews-count", "/web/dashboard/by-average-price",
            "/web/dashboard/by-status" })
    public String searchRedirect(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) CuisineType cuisineType,
            @RequestParam(required = false) Integer minOrders,
            @RequestParam(required = false) Integer maxOrders,
            @RequestParam(required = false) Integer minReviews,
            @RequestParam(required = false) Integer maxReviews,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Boolean isOpen,
            RedirectAttributes ra) {
        if (name != null)
            ra.addAttribute("name", name);
        if (city != null)
            ra.addAttribute("city", city);
        if (cuisineType != null)
            ra.addAttribute("cuisineType", cuisineType);
        if (minOrders != null)
            ra.addAttribute("minOrders", minOrders);
        if (maxOrders != null)
            ra.addAttribute("maxOrders", maxOrders);
        if (minReviews != null)
            ra.addAttribute("minReviews", minReviews);
        if (maxReviews != null)
            ra.addAttribute("maxReviews", maxReviews);
        if (minPrice != null)
            ra.addAttribute("minPrice", minPrice);
        if (maxPrice != null)
            ra.addAttribute("maxPrice", maxPrice);
        if (isOpen != null)
            ra.addAttribute("isOpen", isOpen);
        return "redirect:/web/dashboard";
    }

    // ----------------- Restaurante e Produtos -----------------

    @GetMapping("/web/restaurant/{id}")
    public String viewRestaurantDetail(
            @PathVariable Long id,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) Float minPrice,
            @RequestParam(required = false) Float maxPrice,
            @RequestParam(required = false) ProductCategory category,
            @RequestParam(required = false) Boolean available,
            @RequestParam(defaultValue = "") String productFilter,
            HttpSession session,
            Model model) {
        try {
            RestaurantResponseDTO restaurant = restaurantService.getRestaurantById(id);
            model.addAttribute("restaurant", restaurant);
            model.addAttribute("productFilter", productFilter);
            model.addAttribute("categories", ProductCategory.values());

            if (restaurant.menuId() == null) {
                model.addAttribute("products", List.of());
                model.addAttribute("noMenu", true);
                return "restaurant-detail";
            }

            List<ProductResponseDTO> allProducts = menuService
                    .getProductsByMenuId(restaurant.menuId());

            List<ProductResponseDTO> products = allProducts.stream()
                    .filter(p -> productName == null || productName.isBlank()
                            || (p.name() != null && p.name().toLowerCase().contains(productName.toLowerCase())))
                    .filter(p -> minPrice == null || p.price() >= minPrice)
                    .filter(p -> maxPrice == null || p.price() <= maxPrice)
                    .filter(p -> category == null || (p.category() != null && p.category() == category))
                    .filter(p -> available == null || (p.available() != null && p.available().equals(available)))
                    .toList();

            model.addAttribute("productName", productName);
            model.addAttribute("minPrice", minPrice);
            model.addAttribute("maxPrice", maxPrice);
            model.addAttribute("selectedCategory", category);
            model.addAttribute("selectedAvailability", available);

            model.addAttribute("products", products);

            Map<Long, List<Long>> cart = getSessionCart(session);
            List<Long> cartProductIds = cart.getOrDefault(id, new ArrayList<>());
            model.addAttribute("cartProductIds", cartProductIds);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "restaurant-detail";
    }

    // ----------------- Carrinho e Pedido -----------------

    private Map<Long, List<Long>> getSessionCart(HttpSession session) {
        @SuppressWarnings("unchecked")
        Map<Long, List<Long>> cart = (Map<Long, List<Long>>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @PostMapping("/web/cart/add")
    public String addToCart(
            @RequestParam Long restaurantId,
            @RequestParam Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserResponseDTO user = (UserResponseDTO) session.getAttribute("loggedUser");
        if (user == null)
            return "redirect:/web/user/login";

        Map<Long, List<Long>> cart = getSessionCart(session);
        if (!cart.computeIfAbsent(restaurantId, k -> new ArrayList<>()).contains(productId)) {
            cart.get(restaurantId).add(productId);
        }

        redirectAttributes.addFlashAttribute("success", "Produto adicionado ao carrinho!");
        return "redirect:/web/restaurant/" + restaurantId;
    }

    @PostMapping("/web/cart/remove")
    public String removeFromCart(
            @RequestParam Long restaurantId,
            @RequestParam Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserResponseDTO user = (UserResponseDTO) session.getAttribute("loggedUser");
        if (user == null)
            return "redirect:/web/user/login";

        Map<Long, List<Long>> cart = getSessionCart(session);
        if (cart.containsKey(restaurantId)) {
            cart.get(restaurantId).remove(productId);
            if (cart.get(restaurantId).isEmpty()) {
                cart.remove(restaurantId);
            }
        }

        redirectAttributes.addFlashAttribute("success", "Produto removido do carrinho!");
        return "redirect:/web/restaurant/" + restaurantId;
    }

    @GetMapping("/web/cart")
    public String viewCart(HttpSession session, Model model) {
        UserResponseDTO user = (UserResponseDTO) session.getAttribute("loggedUser");
        if (user == null)
            return "redirect:/web/user/login";

        Map<Long, List<Long>> cart = getSessionCart(session);
        Map<RestaurantResponseDTO, List<ProductResponseDTO>> cartDetails = new HashMap<>();
        float total = 0;

        for (Map.Entry<Long, List<Long>> entry : cart.entrySet()) {
            try {
                RestaurantResponseDTO restaurant = restaurantService.getRestaurantById(entry.getKey());
                List<ProductResponseDTO> menuProducts = menuService
                        .getProductsByMenuId(restaurant.menuId());
                List<ProductResponseDTO> selectedProducts = new ArrayList<>();

                for (Long pId : entry.getValue()) {
                    menuProducts.stream().filter(p -> p.id().equals(pId)).findFirst().ifPresent(selectedProducts::add);
                }

                for (ProductResponseDTO p : selectedProducts) {
                    total += p.price();
                }

                if (!selectedProducts.isEmpty()) {
                    cartDetails.put(restaurant, selectedProducts);
                }
            } catch (Exception e) {
            }
        }

        model.addAttribute("cartDetails", cartDetails);
        model.addAttribute("total", total);
        return "cart";
    }

    // ----------------- Checkout -----------------
    @GetMapping("/web/order/create")
    public String checkoutForm(
            @RequestParam(defaultValue = "list") String mode,
            HttpSession session, Model model) {

        UserResponseDTO user = (UserResponseDTO) session.getAttribute("loggedUser");
        if (user == null)
            return "redirect:/web/user/login";

        if (getSessionCart(session).isEmpty())
            return "redirect:/web/cart";

        try {
            List<Address> userAddresses = userService.getClientAddresses(user.id());

            if (userAddresses == null || userAddresses.isEmpty()) {
                mode = "new";
            }

            model.addAttribute("userAddresses", userAddresses);
            model.addAttribute("mode", mode);
        } catch (Exception e) {
            model.addAttribute("error", "Erro ao carregar endereços: " + e.getMessage());
        }

        return "order-create";
    }

    @PostMapping("/web/order/create")
    public String submitOrder(
            @RequestParam(defaultValue = "list") String mode,
            @RequestParam(required = false) Integer addressIndex,
            @RequestParam(required = false) String street,
            @RequestParam(required = false) String city,
            HttpSession session, RedirectAttributes redirectAttributes) {

        UserResponseDTO user = (UserResponseDTO) session.getAttribute("loggedUser");
        if (user == null)
            return "redirect:/web/user/login";

        Map<Long, List<Long>> cart = getSessionCart(session);
        if (cart.isEmpty())
            return "redirect:/web/cart";

        try {
            Address address = null;

            if ("list".equals(mode)) {
                if (addressIndex != null && addressIndex >= 0) {
                    List<Address> userAddresses = userService.getClientAddresses(user.id());
                    if (addressIndex < userAddresses.size()) {
                        Address selectedAddr = userAddresses.get(addressIndex);
                        address = new Address(selectedAddr.getStreet(), selectedAddr.getCity());
                    } else {
                        redirectAttributes.addFlashAttribute("error", "Morada selecionada inválida.");
                        return "redirect:/web/order/create?mode=" + mode;
                    }
                } else {
                    redirectAttributes.addFlashAttribute("error", "Selecione uma morada.");
                    return "redirect:/web/order/create?mode=" + mode;
                }
            } else if ("new".equals(mode)) {
                if (street == null || street.isBlank() || city == null || city.isBlank()) {
                    redirectAttributes.addFlashAttribute("error", "Preencha todos os campos da nova morada.");
                    return "redirect:/web/order/create?mode=" + mode;
                }
                address = new Address(street, city);
                userService.addClientAddress(user.id(), address);
            } else {
                redirectAttributes.addFlashAttribute("error", "Modo inválido.");
                return "redirect:/web/order/create";
            }

            // Criar pedido
            LocalDate currentDate = LocalDate.now();
            LocalTime currentHour = LocalTime.now();

            List<Long> subOrderIds = new ArrayList<>();
            for (Map.Entry<Long, List<Long>> entry : cart.entrySet()) {
                SubOrderResponseDTO sub = subOrderService.createSubOrder(user.id(),
                        entry.getKey(), entry.getValue());
                subOrderIds.add(sub.id());
            }

            OrderCreateDTO orderDto = new OrderCreateDTO(
                    currentDate, currentHour, address, user.id(), subOrderIds);
            OrderResponseDTO newOrder = orderService.createOrder(orderDto);

            session.removeAttribute("cart");
            redirectAttributes.addFlashAttribute("success", "Pedido #" + newOrder.id() + " efetuado com sucesso!");
            return "redirect:/web/orders";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao criar pedido: " + e.getMessage());
            return "redirect:/web/order/create?mode=" + mode;
        }
    }

    // ----------------- Pedidos -----------------
    @GetMapping("/web/orders")
    public String listOrders(HttpSession session, Model model) {
        UserResponseDTO user = (UserResponseDTO) session.getAttribute("loggedUser");
        if (user == null)
            return "redirect:/web/user/login";

        try {
            List<OrderResponseDTO> orders = orderService.getOrdersByClient(user.id());
            model.addAttribute("orders", orders);
        } catch (Exception e) {
            model.addAttribute("error", "Erro ao carregar pedidos: " + e.getMessage());
        }
        return "orders";
    }

    @PostMapping("/web/orders/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, HttpSession session,
            RedirectAttributes redirectAttributes) {
        UserResponseDTO user = (UserResponseDTO) session.getAttribute("loggedUser");
        if (user == null)
            return "redirect:/web/user/login";

        try {
            orderService.cancelOrder(id);
            redirectAttributes.addFlashAttribute("success", "Pedido #" + id + " cancelado com sucesso.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Não foi possível cancelar o pedido: " + e.getMessage());
        }
        return "redirect:/web/orders";
    }
}
