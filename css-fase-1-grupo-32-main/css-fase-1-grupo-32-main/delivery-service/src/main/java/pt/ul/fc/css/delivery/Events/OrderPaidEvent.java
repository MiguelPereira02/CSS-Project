package pt.ul.fc.css.delivery.Events;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

/**
 * Event publicado quando uma encomenda é paga.
 */
public class OrderPaidEvent implements Serializable {

    @JsonProperty("orderId")
    private Long orderId;

    @JsonProperty("address")
    private String address;

    @JsonProperty("totalCost")
    private Double totalCost;

    public OrderPaidEvent() {
    }

    public OrderPaidEvent(Long orderId, String address, Double totalCost) {
        this.orderId = orderId;
        this.address = address;
        this.totalCost = totalCost;
    }
    
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    @Override
    public String toString() {
        return "OrderPaidEvent{" +
                "orderId=" + orderId +
                ", address='" + address + "'" +
                ", totalCost=" + totalCost +
                '}';
    }
}
