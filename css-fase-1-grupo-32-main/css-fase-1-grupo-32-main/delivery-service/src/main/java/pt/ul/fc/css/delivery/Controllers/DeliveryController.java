package pt.ul.fc.css.delivery.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ul.fc.css.delivery.Entities.Delivery;
import pt.ul.fc.css.delivery.Enums.DeliveryStatus;
import pt.ul.fc.css.delivery.Services.DeliveryService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {
    
    @Autowired
    private DeliveryService deliveryService;
    
    @PostMapping("/auto")
    public ResponseEntity<Delivery> createDeliveryAuto(@RequestParam Long orderId, 
                                                       @RequestParam String address) {
        Delivery delivery = deliveryService.assignAutomaticDelivery(orderId, address);
        if (delivery != null) {
            return ResponseEntity.ok(delivery);
        }
        return ResponseEntity.status(503).build();
    }
    
    @PostMapping("/manual")
    public ResponseEntity<Delivery> createDeliveryManual(@RequestParam Long courierId,
                                                         @RequestParam Long orderId, 
                                                         @RequestParam String address) {
        Delivery delivery = deliveryService.assignManualDelivery(courierId, orderId, address);
        if (delivery != null) {
            return ResponseEntity.ok(delivery);
        }
        return ResponseEntity.status(503).build();
    }
    
    @GetMapping
    public ResponseEntity<List<Delivery>> getAllDeliveries() {
        List<Delivery> deliveries = deliveryService.getAllDeliveries();
        return ResponseEntity.ok(deliveries);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Delivery> getDeliveryById(@PathVariable Long id) {
        Optional<Delivery> delivery = deliveryService.getDeliveryById(id);
        return delivery.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<Delivery> updateDeliveryStatus(@PathVariable Long id,
                                                         @RequestParam DeliveryStatus status) {
        Delivery delivery = deliveryService.updateDeliveryStatus(id, status);
        if (delivery != null) {
            return ResponseEntity.ok(delivery);
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/courier/{courierId}")
    public ResponseEntity<List<Delivery>> getDeliveriesByCourier(@PathVariable Long courierId) {
        List<Delivery> deliveries = deliveryService.getDeliveriesByCourier(courierId);
        return ResponseEntity.ok(deliveries);
    }
    
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Delivery>> getDeliveriesByOrder(@PathVariable Long orderId) {
        List<Delivery> deliveries = deliveryService.getDeliveriesByOrder(orderId);
        return ResponseEntity.ok(deliveries);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Delivery>> getDeliveriesByStatus(@PathVariable DeliveryStatus status) {
        List<Delivery> deliveries = deliveryService.getDeliveriesByStatus(status);
        return ResponseEntity.ok(deliveries);
    }
    
    @GetMapping("/courier/{courierId}/active")
    public ResponseEntity<List<Delivery>> getActiveDeliveriesForCourier(@PathVariable Long courierId) {
        List<Delivery> deliveries = deliveryService.getActiveDeliveriesForCourier(courierId);
        return ResponseEntity.ok(deliveries);
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Delivery> cancelDelivery(@PathVariable Long id) {
        Delivery delivery = deliveryService.cancelDelivery(id);
        if (delivery != null) {
            return ResponseEntity.ok(delivery);
        }
        return ResponseEntity.notFound().build();
    }
}
