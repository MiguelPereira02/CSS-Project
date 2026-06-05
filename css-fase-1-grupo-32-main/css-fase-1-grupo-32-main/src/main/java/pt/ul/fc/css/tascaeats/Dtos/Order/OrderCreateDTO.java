package pt.ul.fc.css.tascaeats.Dtos.Order;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;
import pt.ul.fc.css.tascaeats.Entities.Address;

public record OrderCreateDTO(
        LocalDate date,
        LocalTime hour,
        Address address,
        Long clientId,
        List<Long> subOrdersIds) {
}