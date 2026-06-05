package pt.ul.fc.css.tascaeats.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pt.ul.fc.css.tascaeats.Entities.Address;
import pt.ul.fc.css.tascaeats.Entities.Admin;
import pt.ul.fc.css.tascaeats.Entities.Client;
import pt.ul.fc.css.tascaeats.Entities.Menu;
import pt.ul.fc.css.tascaeats.Entities.Product;
import pt.ul.fc.css.tascaeats.Entities.Restaurant;
import pt.ul.fc.css.tascaeats.Enums.CuisineType;
import pt.ul.fc.css.tascaeats.Enums.ProductCategory;
import pt.ul.fc.css.tascaeats.Repositories.MenuRepository;
import pt.ul.fc.css.tascaeats.Repositories.ProductRepository;
import pt.ul.fc.css.tascaeats.Repositories.RestaurantRepository;
import pt.ul.fc.css.tascaeats.Repositories.UserRepository;
import pt.ul.fc.css.tascaeats.Repositories.OrderRepository;
import pt.ul.fc.css.tascaeats.Repositories.SubOrderRepository;
import pt.ul.fc.css.tascaeats.Repositories.ReviewRepository;
import pt.ul.fc.css.tascaeats.Entities.Order;
import pt.ul.fc.css.tascaeats.Entities.SubOrder;
import pt.ul.fc.css.tascaeats.Entities.Review;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalTime;

@Configuration
public class DatabaseSeeder {

        @Bean
        CommandLineRunner initDatabase(
                        UserRepository userRepository,
                        RestaurantRepository restaurantRepository,
                        ProductRepository productRepository,
                        MenuRepository menuRepository,
                        OrderRepository orderRepository,
                        SubOrderRepository subOrderRepository,
                        ReviewRepository reviewRepository) {

                return args -> {
                        System.out.println("A limpar base de dados e a iniciar preenchimento com dados de teste...");

                        reviewRepository.deleteAll();
                        subOrderRepository.deleteAll();
                        orderRepository.deleteAll();
                        productRepository.deleteAll();
                        menuRepository.deleteAll();
                        restaurantRepository.deleteAll();
                        userRepository.deleteAll();

                        Client client1 = new Client("Mota", "pass123", List.of(
                                        new Address("Rua Augusta", "Lisboa"),
                                        new Address("Avenida da Liberdade", "Lisboa")));
                        Client client2 = new Client("Martim", "pass123", List.of(
                                        new Address("Av. Aliados", "Porto"),
                                        new Address("Rua de Santa Catarina", "Porto")));
                        userRepository.save(client1);
                        userRepository.save(client2);

                        Menu menu1 = new Menu("Menu Tradicional");
                        menuRepository.save(menu1);

                        Admin admin = new Admin("Admin", "adminpass", new ArrayList<>());
                        userRepository.save(admin);

                        Admin admin2 = new Admin("Admin2", "admin2pass", new ArrayList<>());
                        userRepository.save(admin2);

                        Restaurant rest1 = new Restaurant("Tasca do Zé", "123456789", true, menu1,
                                        new Address("Rua da Alfândega", "Lisboa"), CuisineType.PORTUGUESA);
                        rest1.setAdmin(admin);
                        restaurantRepository.save(rest1);
                        Restaurant rest2 = new Restaurant("Tasca do Zezoca", "123456788", true, menu1,
                                        new Address("Rua da Alfândega", "Lisboa"), CuisineType.PORTUGUESA);
                        rest2.setAdmin(admin2);
                        restaurantRepository.save(rest2);

                        admin.getRestaurants().add(rest1);
                        userRepository.save(admin);

                        Product p1 = new Product("Bife", "Bife da vazia", true, 10f, ProductCategory.PRATO_PRINCIPAL);
                        p1.setMenu(menu1);

                        Product p2 = new Product("Sopa", "Sopa de legumes frescos", true, 2f, ProductCategory.SOPA);
                        p2.setMenu(menu1);

                        productRepository.save(p1);
                        productRepository.save(p2);

                        // ========================= NOVO RESTAURANTE : ITALIANO =========================
                        Menu menu2 = new Menu("Menu Italiano");
                        menuRepository.save(menu2);

                        Restaurant rest3 = new Restaurant("Bella Roma", "987654321", true, menu2,
                                        new Address("Rua Augusta", "Lisboa"), CuisineType.ITALIANA);
                        rest3.setAdmin(admin);
                        restaurantRepository.save(rest3);
                        admin.getRestaurants().add(rest3);

                        Product p3 = new Product("Pizza Margherita", "Pizza tradicional com queijo e tomate", true, 12.50f, ProductCategory.PRATO_PRINCIPAL);
                        p3.setMenu(menu2);
                        Product p4 = new Product("Pasta Carbonara", "Massa com molho branco e bacon", true, 14.0f, ProductCategory.PRATO_PRINCIPAL);
                        p4.setMenu(menu2);
                        productRepository.save(p3);
                        productRepository.save(p4);

                        // ========================= NOVO RESTAURANTE : JAPONÊS =========================
                        Menu menu3 = new Menu("Menu Sushi");
                        menuRepository.save(menu3);

                        Restaurant rest4 = new Restaurant("Sushi Zen", "111222333", false, menu3,
                                        new Address("Avenida Boavista", "Porto"), CuisineType.JAPONESA);
                        rest4.setAdmin(admin);
                        restaurantRepository.save(rest4);
                        admin.getRestaurants().add(rest4);

                        Product p5 = new Product("Sushi Combo", "Combinado de 16 peças", true, 20.0f, ProductCategory.PRATO_PRINCIPAL);
                        p5.setMenu(menu3);
                        Product p6 = new Product("Yakisoba", "Massa salteada com frango e vegetais", true, 13.0f, ProductCategory.PRATO_PRINCIPAL);
                        p6.setMenu(menu3);
                        productRepository.save(p5);
                        productRepository.save(p6);

                        // ========================= NOVO RESTAURANTE : CHINÊS =========================
                        Menu menu4 = new Menu("Menu Cantão");
                        menuRepository.save(menu4);

                        Restaurant rest5 = new Restaurant("Dragão Dourado", "444555666", true, menu4,
                                        new Address("Parque das Nações", "Lisboa"), CuisineType.CHINESA);
                        rest5.setAdmin(admin);
                        restaurantRepository.save(rest5);
                        admin.getRestaurants().add(rest5);

                        Product p7 = new Product("Chop Suey", "Massa e legumes", true, 9.50f, ProductCategory.PRATO_PRINCIPAL);
                        p7.setMenu(menu4);
                        Product p8 = new Product("Crepe Chinês", "Crepes de vegetais", true, 3.50f, ProductCategory.ENTRADA);
                        p8.setMenu(menu4);
                        productRepository.save(p7);
                        productRepository.save(p8);

                        userRepository.save(admin);

                        Order order1 = new Order();
                        order1.setClient(client1);
                        order1.setAddress(client1.getAddresses().get(0));
                        order1.setDate(LocalDate.of(2024, 5, 1));
                        order1.setHour(LocalTime.of(12, 30));
                        order1.setStatus(OrderStatus.CREATED);
                        order1.setTotal(12.0f);
                        orderRepository.save(order1);

                        SubOrder sub1 = new SubOrder(client1, rest1, List.of(p1, p2), OrderStatus.CREATED);
                        sub1.setOrder(order1);
                        sub1.setProducts(List.of(p1, p2));
                        subOrderRepository.save(sub1);

                        Order order2 = new Order();
                        order2.setClient(client2);
                        order2.setAddress(client2.getAddresses().get(0));
                        order2.setDate(LocalDate.of(2024, 5, 2));
                        order2.setHour(LocalTime.of(19, 0));
                        order2.setStatus(OrderStatus.CREATED);
                        order2.setTotal(10.0f);
                        orderRepository.save(order2);

                        SubOrder sub2 = new SubOrder(client2, rest1, List.of(p1, p2), OrderStatus.CREATED);
                        sub2.setOrder(order2);
                        sub2.setProducts(List.of(p1, p2));
                        subOrderRepository.save(sub2);

                        Order order3 = new Order();
                        order3.setClient(client1);
                        order3.setAddress(client1.getAddresses().get(1));
                        order3.setDate(LocalDate.of(2024, 5, 3));
                        order3.setHour(LocalTime.of(20, 30));
                        order3.setStatus(OrderStatus.CREATED);
                        order3.setTotal(26.5f);
                        orderRepository.save(order3);

                        SubOrder sub3 = new SubOrder(client1, rest2, List.of(p3, p4), OrderStatus.CREATED);
                        sub3.setOrder(order3);
                        sub3.setProducts(List.of(p3, p4));
                        subOrderRepository.save(sub3);
                        
                        Order order4 = new Order();
                        order4.setClient(client2);
                        order4.setAddress(client2.getAddresses().get(1));
                        order4.setDate(LocalDate.of(2024, 5, 4));
                        order4.setHour(LocalTime.of(21, 0));
                        order4.setStatus(OrderStatus.CREATED);
                        order4.setTotal(20.0f);
                        orderRepository.save(order4);

                        SubOrder sub4 = new SubOrder(client2, rest3, List.of(p5), OrderStatus.CREATED);
                        sub4.setOrder(order4);
                        sub4.setProducts(List.of(p5));
                        subOrderRepository.save(sub4);

                        // ========================= REVIEWS =========================
                        Review rev1 = new Review(5, "Comida fantástica, adorei o bife!", order1, rest1, client1);
                        reviewRepository.save(rev1);

                        Review rev2 = new Review(4, "Muito bom, mas achei a sopa morna.", order2, rest1, client2);
                        reviewRepository.save(rev2);

                        Review rev3 = new Review(5, "Melhor pizza que já comi em Lisboa!", order3, rest2, client1);
                        reviewRepository.save(rev3);

                        Review rev4 = new Review(3, "O sushi não estava muito fresco.", order4, rest3, client2);
                        reviewRepository.save(rev4);

                        System.out.println("Base de dados preenchida com sucesso!");
                };
        }
}
