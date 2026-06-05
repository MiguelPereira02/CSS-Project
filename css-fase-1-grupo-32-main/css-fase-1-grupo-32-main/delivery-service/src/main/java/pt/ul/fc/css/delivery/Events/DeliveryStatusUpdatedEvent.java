package pt.ul.fc.css.delivery.Events;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

public class DeliveryStatusUpdatedEvent implements Serializable {

    @JsonProperty("orderId")
    private Long orderId;

    @JsonProperty("deliveryId")
    private Long deliveryId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("courierId")
    private Long courierId;

    public DeliveryStatusUpdatedEvent() {
    }

    public DeliveryStatusUpdatedEvent(Long orderId, Long deliveryId, String status, Long courierId) {
        this.orderId = orderId;
        this.deliveryId = deliveryId;
        this.status = status;
        this.courierId = courierId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(Long deliveryId) {
        this.deliveryId = deliveryId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCourierId() {
        return courierId;
    }

    public void setCourierId(Long courierId) {
        this.courierId = courierId;
    }

    @Override
    public String toString() {
        return "DeliveryStatusUpdatedEvent{" +
                "orderId=" + orderId +
                ", deliveryId=" + deliveryId +
                ", status='" + status + "'" +
                ", courierId=" + courierId +
                '}';
    }
}
