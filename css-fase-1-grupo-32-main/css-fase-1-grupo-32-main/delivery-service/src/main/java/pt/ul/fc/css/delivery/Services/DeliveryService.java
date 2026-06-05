package pt.ul.fc.css.delivery.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pt.ul.fc.css.delivery.Entities.Courier;
import pt.ul.fc.css.delivery.Entities.Delivery;
import pt.ul.fc.css.delivery.Enums.DeliveryStatus;
import pt.ul.fc.css.delivery.Repositories.DeliveryRepository;
import pt.ul.fc.css.delivery.Repositories.CourierRepository;

import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService {
    
    @Autowired
    private DeliveryRepository deliveryRepository;
    
    @Autowired
    private CourierRepository courierRepository;

    @Autowired
    private pt.ul.fc.css.delivery.Kafka.KafkaDeliveryProducer kafkaDeliveryProducer;

    private String mapStatusToMonolith(DeliveryStatus status) {
        return switch (status) {
            case IN_PROGRESS -> "DELIVERING";
            case DELIVERED -> "DELIVERED";
            case CANCELLED -> "CANCELLED";
        };
    }

    public Delivery assignAutomaticDelivery(Long orderId, String address) {
        Optional<Courier> availableCourier = courierRepository.findFirstByAvailableTrue();
        
        if (availableCourier.isPresent()) {
            Courier courier = availableCourier.get();
            Delivery delivery = new Delivery(courier, orderId, address);
            courier.setAvailable(false);
            courierRepository.save(courier);
            Delivery saved = deliveryRepository.save(delivery);

            kafkaDeliveryProducer.sendDeliveryStatusUpdatedEvent(
                saved.getOrderId(), saved.getId(), mapStatusToMonolith(saved.getStatus()), saved.getCourier().getId()
            );
            return saved;
        } else {
            Delivery delivery = new Delivery(null, orderId, address);
            Delivery saved = deliveryRepository.save(delivery);
            System.out.println("Delivery Service: Created unassigned delivery for order " + orderId + " because no courier was available.");
            return saved;
        }
    }

    public void assignPendingDeliveries() {
        List<Delivery> unassigned = deliveryRepository.findByCourierIsNull();
        for (Delivery d : unassigned) {
            Optional<Courier> availableCourier = courierRepository.findFirstByAvailableTrue();
            if (availableCourier.isPresent()) {
                Courier courier = availableCourier.get();
                d.setCourier(courier);
                courier.setAvailable(false);
                courierRepository.save(courier);
                Delivery saved = deliveryRepository.save(d);
                
                kafkaDeliveryProducer.sendDeliveryStatusUpdatedEvent(
                    saved.getOrderId(), saved.getId(), mapStatusToMonolith(saved.getStatus()), saved.getCourier().getId()
                );
            } else {
                break; // No more couriers available
            }
        }
    }

    public Delivery assignManualDelivery(Long courierId, Long orderId, String address) {
        Optional<Courier> courier = courierRepository.findById(courierId);
        if (courier.isPresent()) {
            Courier c = courier.get();
            Delivery delivery = new Delivery(c, orderId, address);
            c.setAvailable(false);
            courierRepository.save(c);
            Delivery saved = deliveryRepository.save(delivery);

            kafkaDeliveryProducer.sendDeliveryStatusUpdatedEvent(
                saved.getOrderId(), saved.getId(), mapStatusToMonolith(saved.getStatus()), saved.getCourier().getId()
            );
            return saved;
        }
        return null;
    }

    public Delivery updateDeliveryStatus(Long deliveryId, DeliveryStatus status) {
        Optional<Delivery> delivery = deliveryRepository.findById(deliveryId);
        
        if (delivery.isPresent()) {
            Delivery d = delivery.get();
            if (d.getStatus() == status) {
                return d;
            }
            d.setStatus(status);
            
            if (status == DeliveryStatus.DELIVERED) {
                d.setDeliveredAt(java.time.LocalDateTime.now());
                Courier courier = d.getCourier();
                if (courier != null) {
                    courier.setAvailable(true);
                    courierRepository.save(courier);
                }
            }
            
            Delivery saved = deliveryRepository.save(d);

            if (saved.getCourier() != null) {
                kafkaDeliveryProducer.sendDeliveryStatusUpdatedEvent(
                    saved.getOrderId(), saved.getId(), mapStatusToMonolith(saved.getStatus()), saved.getCourier().getId()
                );
            }
            return saved;
        }
        return null;
    }

    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    public Optional<Delivery> getDeliveryById(Long id) {
        return deliveryRepository.findById(id);
    }

    public List<Delivery> getDeliveriesByCourier(Long courierId) {
        return deliveryRepository.findByCourierId(courierId);
    }

    public List<Delivery> getDeliveriesByOrder(Long orderId) {
        return deliveryRepository.findByOrderId(orderId);
    }

    public List<Delivery> getDeliveriesByStatus(DeliveryStatus status) {
        return deliveryRepository.findByStatus(status);
    }

    public List<Delivery> getActiveDeliveriesForCourier(Long courierId) {
        return deliveryRepository.findByCourierIdAndStatus(courierId, DeliveryStatus.IN_PROGRESS);
    }

    public Delivery cancelDelivery(Long deliveryId) {
        Optional<Delivery> delivery = deliveryRepository.findById(deliveryId);
        
        if (delivery.isPresent()) {
            Delivery d = delivery.get();
            d.setStatus(DeliveryStatus.CANCELLED);
            
            Courier c = d.getCourier();
            if (c != null) {
                c.setAvailable(true);
                courierRepository.save(c);
            }
            
            Delivery saved = deliveryRepository.save(d);
            
            if (saved.getCourier() != null) {
                kafkaDeliveryProducer.sendDeliveryStatusUpdatedEvent(
                    saved.getOrderId(), saved.getId(), mapStatusToMonolith(saved.getStatus()), saved.getCourier().getId()
                );
            }
            return saved;
        }
        return null;
    }
}
