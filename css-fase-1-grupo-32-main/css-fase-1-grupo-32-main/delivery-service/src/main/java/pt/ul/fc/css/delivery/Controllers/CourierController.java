package pt.ul.fc.css.delivery.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.ul.fc.css.delivery.Dtos.CourierCreateDTO;
import pt.ul.fc.css.delivery.Dtos.CourierResponseDTO;
import pt.ul.fc.css.delivery.Services.CourierService;

import java.util.List;

@RestController
@RequestMapping("/api/couriers")
public class CourierController {

    @Autowired
    private CourierService courierService;

    @PostMapping
    public ResponseEntity<CourierResponseDTO> registerCourier(@RequestBody CourierCreateDTO dto) {
        return ResponseEntity.ok(courierService.registerCourier(dto));
    }

    @GetMapping
    public ResponseEntity<List<CourierResponseDTO>> getAllCouriers() {
        return ResponseEntity.ok(courierService.getAllCouriers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourierResponseDTO> getCourierById(@PathVariable Long id) {
        return ResponseEntity.ok(courierService.getCourierById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourierResponseDTO> updateCourierProfile(@PathVariable Long id,
                                                                      @RequestBody CourierCreateDTO dto) {
        return ResponseEntity.ok(courierService.updateCourierProfile(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourier(@PathVariable Long id) {
        courierService.deleteCourier(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/available")
    public ResponseEntity<List<CourierResponseDTO>> getAvailableCouriers() {
        return ResponseEntity.ok(courierService.getAvailableCouriers());
    }

    @GetMapping("/search/name")
    public ResponseEntity<List<CourierResponseDTO>> searchCouriersByName(@RequestParam String name) {
        return ResponseEntity.ok(courierService.searchCouriersByName(name));
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<CourierResponseDTO> updateAvailability(@PathVariable Long id,
                                                                 @RequestParam Boolean available) {
        return ResponseEntity.ok(courierService.updateAvailability(id, available));
    }

    /**
     * Filtra entregadores por número de entregas realizadas.
     *
     * @param minDeliveries Número mínimo de entregas.
     * @param maxDeliveries Número máximo de entregas.
     * @return Resposta contendo a lista de entregadores encontrados.
     */
    @GetMapping("/couriers/by-deliveries-count")
    public ResponseEntity<List<CourierResponseDTO>> searchCouriersByDeliveryCount(
            @RequestParam(defaultValue = "0") int minDeliveries,
            @RequestParam(defaultValue = "99999") int maxDeliveries) {
        return ResponseEntity.ok(courierService.searchCouriersByDeliveryCount(minDeliveries, maxDeliveries));
    }
}

