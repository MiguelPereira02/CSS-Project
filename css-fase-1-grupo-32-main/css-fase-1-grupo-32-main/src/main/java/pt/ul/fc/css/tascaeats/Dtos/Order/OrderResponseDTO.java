package pt.ul.fc.css.tascaeats.Dtos.Order;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;
import pt.ul.fc.css.tascaeats.Entities.Address;
import pt.ul.fc.css.tascaeats.Entities.Order;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;

public record OrderResponseDTO(
        Long id,
        LocalDate date,
        LocalTime hour,
        String paymentInfo,
        OrderStatus state,
        Address address,
        Float total,
        List<SubOrderResponseDTO> subOrders) {

    public OrderResponseDTO(Order order) {
        this(order.getId(), 
             order.getDate(), 
             order.getHour(), 
             order.getPayment() != null ? order.getPayment().getType().name() : "None", 
             order.getStatus(), 
             order.getAddress(),
             order.getTotal(),
             order.getSubOrders().stream().map(SubOrderResponseDTO::new).toList());
    }
}
