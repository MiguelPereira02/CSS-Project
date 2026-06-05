package pt.ul.fc.css.tascaeats.Services;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.transaction.Transactional;
import pt.ul.fc.css.tascaeats.Dtos.Order.OrderCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Order.OrderResponseDTO;
import pt.ul.fc.css.tascaeats.Entities.CashPayment;
import pt.ul.fc.css.tascaeats.Entities.Client;
import pt.ul.fc.css.tascaeats.Entities.MBWayPayment;
import pt.ul.fc.css.tascaeats.Entities.MultibancoPayment;
import pt.ul.fc.css.tascaeats.Entities.Order;
import pt.ul.fc.css.tascaeats.Entities.SubOrder;
import pt.ul.fc.css.tascaeats.Entities.User;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;
import pt.ul.fc.css.tascaeats.Enums.PaymentType;
import pt.ul.fc.css.tascaeats.Repositories.OrderRepository;
import pt.ul.fc.css.tascaeats.Repositories.SubOrderRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private SubOrderRepository subOrderRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private pt.ul.fc.css.tascaeats.kafka.KafkaOrderProducer kafkaOrderProducer;

    /**
     * Cria uma nova encomenda associando sub-encomendas (carrinhos) já existentes.
     */
    public OrderResponseDTO createOrder(OrderCreateDTO dto) {
        if (dto.date() == null || dto.hour() == null || dto.address() == null || dto.clientId() == null
                || dto.subOrdersIds() == null || dto.subOrdersIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Atributos obrigatórios não preenchidos");
        }
        Order newOrder = new Order();
        newOrder.setDate(dto.date());
        newOrder.setHour(dto.hour());
        newOrder.setStatus(OrderStatus.CREATED);
        newOrder.setAddress(dto.address());
        User user = userService.getUserByIdEntity(dto.clientId());
        if (!(user instanceof Client)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O utilizador não é um Cliente");
        }
        Client client = (Client) user;

        newOrder.setClient(client);
        List<SubOrder> subOrders = new ArrayList<>();
        float calculatedTotal = 0;
        for (Long subOrderId : dto.subOrdersIds()) {
            SubOrder sub = subOrderRepository.findById(subOrderId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Sub-pedido " + subOrderId + " não encontrado"));
            if (sub.getOrder() != null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "O sub-pedido do restaurante " + sub.getRestaurant().getName()
                                + " já pertence a outra encomenda");
            }
            if (!sub.getClient().getId().equals(client.getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "O sub-pedido do restaurante " + sub.getRestaurant().getName()
                                + " não pertence a este cliente");
            }
            List<Long> productsIds = sub.getProducts().stream().map(p -> p.getId()).toList();
            productService.checkAvailable(productsIds);
            sub.setOrder(newOrder);
            subOrders.add(sub);
            calculatedTotal += sub.getPrice();
        }
        newOrder.setSubOrders(subOrders);
        newOrder.setTotal(calculatedTotal);
        newOrder = orderRepository.save(newOrder);
        return new OrderResponseDTO(newOrder);
    }

    /**
     * Regista o pagamento e atualiza para PAID.
     */
    @Transactional
    public OrderResponseDTO registPaymentOrder(long id, PaymentType type, String detail) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada"));

        switch (type) {
            case MBWAY -> order.setPayment(new MBWayPayment(detail));
            case CARD -> order.setPayment(new MultibancoPayment(detail));
            case CASH -> order.setPayment(new CashPayment(Float.parseFloat(detail)));
        }

        order.setStatus(OrderStatus.PAID);
        for (SubOrder sub : order.getSubOrders()) {
            sub.setStatus(OrderStatus.PAID);
            subOrderRepository.save(sub);
        }

        Order savedOrder = orderRepository.save(order);
        try {
            String addressStr = savedOrder.getAddress() != null ? (savedOrder.getAddress().getStreet() + ", " + savedOrder.getAddress().getCity()) : "";
            kafkaOrderProducer.sendOrderPaidEvent(savedOrder.getId(), addressStr, savedOrder.getTotal());
        } catch (Exception e) {
            System.err.println("Failed to send Kafka OrderPaid event: " + e.getMessage());
        }
        return new OrderResponseDTO(savedOrder);
    }

    /**
     * Atualiza o estado da encomenda global.
     */
    @Transactional
    public OrderResponseDTO updateStatusOrder(long id, OrderStatus state) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada"));

        OrderStatus oldState = order.getStatus();
        order.setStatus(state);
        // Propagate status to all sub-orders for PAID, READY, DELIVERING, DELIVERED
        if (state == OrderStatus.PAID || state == OrderStatus.READY 
                || state == OrderStatus.DELIVERING || state == OrderStatus.DELIVERED) {
            for (SubOrder sub : order.getSubOrders()) {
                sub.setStatus(state);
                subOrderRepository.save(sub);
            }
        }

        orderRepository.save(order);

        if (state == OrderStatus.READY && oldState != OrderStatus.READY) {
            try {
                String addressStr = order.getAddress() != null ? (order.getAddress().getStreet() + ", " + order.getAddress().getCity()) : "";
                kafkaOrderProducer.sendOrderReadyEvent(order.getId(), addressStr, order.getTotal());
            } catch (Exception e) {
                System.err.println("Failed to send Kafka OrderReady event: " + e.getMessage());
            }
        } else if (state == OrderStatus.DELIVERED && oldState != OrderStatus.DELIVERED) {
            try {
                kafkaOrderProducer.sendOrderDeliveredEvent(order.getId());
            } catch (Exception e) {
                System.err.println("Failed to send Kafka OrderDelivered event: " + e.getMessage());
            }
        }

        return new OrderResponseDTO(order);
    }

    @Transactional
    public void updateOrderDeliveryInfo(long id, OrderStatus state, Long courierId) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            order.setStatus(state);
            order.setCourierId(courierId);
            if (state == OrderStatus.DELIVERING || state == OrderStatus.DELIVERED || state == OrderStatus.PAID) {
                for (SubOrder sub : order.getSubOrders()) {
                    sub.setStatus(state);
                    subOrderRepository.save(sub);
                }
            }
            orderRepository.save(order);
        }
    }

    /**
     * Cancela a encomenda e apaga-a da base de dados (juntamente com as
     * sub-encomendas via Cascade).
     */
    @Transactional
    public OrderResponseDTO cancelOrder(long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada"));

        if (order.getStatus().ordinal() >= OrderStatus.PREPARING.ordinal()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Encomenda em preparação não pode ser cancelada.");
        }

        order.setStatus(OrderStatus.CANCELLED);
        for (SubOrder sub : order.getSubOrders()) {
            sub.setStatus(OrderStatus.CANCELLED);
            subOrderRepository.save(sub);
        }
        return new OrderResponseDTO(orderRepository.save(order));
    }

    public List<OrderResponseDTO> getOrdersByClient(Long clientId) {
        Client client = (Client) userService.getUserByIdEntity(clientId);
        return client.getOrders().stream().map(OrderResponseDTO::new).toList();
    }

    /**
     * Devolve uma encomenda pelo respetivo ID.
     *
     * @param id ID da encomenda.
     * @return DTO com os dados da encomenda.
     */
    public OrderResponseDTO getOrderById(long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada"));
        return new OrderResponseDTO(order);
    }

    public List<pt.ul.fc.css.tascaeats.Dtos.Order.SubOrderResponseDTO> getRestaurantSubOrders(long restaurantId) {
        return subOrderRepository.findByRestaurantId(restaurantId).stream()
                .map(pt.ul.fc.css.tascaeats.Dtos.Order.SubOrderResponseDTO::new)
                .toList();
    }

    @Transactional
    public pt.ul.fc.css.tascaeats.Dtos.Order.SubOrderResponseDTO updateSubOrderStatus(long subOrderId,
            OrderStatus status) {
        SubOrder sub = subOrderRepository.findById(subOrderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sub-encomenda não encontrada"));

        OrderStatus current = sub.getStatus();
        if (status == OrderStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Restaurante não pode marcar como PAGO");
        }
        if (status == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Sub-encomenda não pode ser cancelada individualmente");
        }
        if (status == OrderStatus.DELIVERED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Estado ENTREGUE só pode ser definido pela encomenda global");
        }
        if (status == OrderStatus.PREPARING && current != OrderStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Apenas encomendas PAGAS podem entrar em preparação");
        }
        if (status == OrderStatus.READY && current != OrderStatus.PREPARING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Apenas encomendas em PREPARAÇÃO podem ficar PRONTAS");
        }
        if (status == OrderStatus.DELIVERING) {
            if (sub.getOrder() == null || (sub.getOrder().getStatus() != OrderStatus.READY && sub.getOrder().getStatus() != OrderStatus.DELIVERING)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Só pode iniciar a entrega quando a encomenda global estiver PRONTA");
            }
        }

        sub.setStatus(status);
        subOrderRepository.save(sub);

        if (sub.getOrder() != null) {
            Order parentOrder = sub.getOrder();
            boolean allAtLeastStatus = parentOrder.getSubOrders().stream()
                    .allMatch(s -> s.getStatus().ordinal() >= status.ordinal());
            if (allAtLeastStatus && status.ordinal() > parentOrder.getStatus().ordinal()) {
                OrderStatus oldState = parentOrder.getStatus();
                parentOrder.setStatus(status);
                orderRepository.save(parentOrder);
                
                if (status == OrderStatus.READY && oldState != OrderStatus.READY) {
                    try {
                        String addressStr = parentOrder.getAddress() != null ? (parentOrder.getAddress().getStreet() + ", " + parentOrder.getAddress().getCity()) : "";
                        kafkaOrderProducer.sendOrderReadyEvent(parentOrder.getId(), addressStr, parentOrder.getTotal());
                    } catch (Exception e) {
                        System.err.println("Failed to send Kafka OrderReady event: " + e.getMessage());
                    }
                }
            }
        }

        return new pt.ul.fc.css.tascaeats.Dtos.Order.SubOrderResponseDTO(sub);
    }

    public List<pt.ul.fc.css.tascaeats.Dtos.Order.OrderResponseDTO> getOrdersByCourier(Long courierId) {
        return orderRepository.findByCourierId(courierId).stream()
                .map(pt.ul.fc.css.tascaeats.Dtos.Order.OrderResponseDTO::new)
                .toList();
    }
}
