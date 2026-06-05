package pt.ul.fc.css.delivery.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pt.ul.fc.css.delivery.Dtos.CourierCreateDTO;
import pt.ul.fc.css.delivery.Dtos.CourierResponseDTO;
import pt.ul.fc.css.delivery.Entities.Courier;
import pt.ul.fc.css.delivery.Repositories.CourierRepository;

@Service
public class CourierService {

    @Autowired
    private CourierRepository courierRepository;

    @Autowired
    private DeliveryService deliveryService;

    public CourierResponseDTO registerCourier(CourierCreateDTO dto) {
        if (dto.name() == null || dto.password() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Atributos obrigatórios não preenchidos");
        }

        if (dto.name().length() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O nome de utilizador deve ter pelo menos 1 caracter");
        }
        if (dto.password().length() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A palavra-passe deve ter pelo menos 1 caracter");
        }

        Courier check = courierRepository.findByNameContainingIgnoreCase(dto.name()).stream().findFirst().orElse(null);
        if (check != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nome de utilizador já existente");
        }

        Courier newCourier = new Courier();
        newCourier.setName(dto.name());
        newCourier.setPassword(dto.password());
        newCourier.setAvailable(true);

        Courier saved = courierRepository.save(newCourier);
        return toResponseDTO(saved);
    }

    public void registerCourierWithId(Long id, String name, String password) {
        courierRepository.insertWithPredefinedId(
            id,
            name,
            password,
            true,
            java.time.LocalDateTime.now(),
            java.time.LocalDateTime.now()
        );
    }

    public CourierResponseDTO getCourierById(long id) {
        Courier courier = getCourierByIdEntity(id);
        return toResponseDTO(courier);
    }

    public List<CourierResponseDTO> getAllCouriers() {
        return courierRepository.findAll().stream().map(this::toResponseDTO).toList();
    }

    public CourierResponseDTO updateCourierProfile(long id, CourierCreateDTO dto) {
        Courier updateCourier = getCourierByIdEntity(id);

        if (dto != null) {
            if (dto.name() != null) {
                String newName = dto.name().trim();
                if (newName.isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "O nome de utilizador deve ter pelo menos 1 caracter");
                }
                if (!newName.equalsIgnoreCase(updateCourier.getName().trim())) {
                    Courier existingSameName = courierRepository.findByNameContainingIgnoreCase(newName).stream()
                            .findFirst()
                            .orElse(null);
                    if (existingSameName != null) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Existe um utilizador com esse nome");
                    }
                    updateCourier.setName(newName);
                }
            }

            if (dto.password() != null) {
                if (dto.password().trim().isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "A palavra-passe deve ter pelo menos 1 caracter");
                }
                updateCourier.setPassword(dto.password());
            }
        }

        Courier saved = courierRepository.save(updateCourier);
        return toResponseDTO(saved);
    }

    public void deleteCourier(long id) {
        Courier courierDelete = courierRepository.findById(id).orElse(null);
        if (courierDelete == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado");
        }
        courierRepository.delete(courierDelete);
    }

    public List<CourierResponseDTO> getAvailableCouriers() {
        return courierRepository.findByAvailableTrue().stream().map(this::toResponseDTO).toList();
    }

    public CourierResponseDTO getFirstAvailableCourier() {
        Courier courier = courierRepository.findFirstByAvailableTrue().orElse(null);
        if (courier == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum entregador disponível");
        }
        return toResponseDTO(courier);
    }

    public List<CourierResponseDTO> searchCouriersByName(String name) {
        List<Courier> couriers = courierRepository.findByNameContainingIgnoreCase(name);
        if (couriers == null || couriers.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum entregador encontrado com esse nome");
        }
        return couriers.stream().map(this::toResponseDTO).toList();
    }

    public CourierResponseDTO updateAvailability(long id, Boolean available) {
        Courier updateCourier = getCourierByIdEntity(id);
        updateCourier.setAvailable(available);
        Courier saved = courierRepository.save(updateCourier);
        if (available) {
            deliveryService.assignPendingDeliveries();
        }
        return toResponseDTO(saved);
    }

    public List<CourierResponseDTO> searchCouriersByDeliveryCount(int minDeliveries, int maxDeliveries) {
        if (minDeliveries < 0 || maxDeliveries < 0 || minDeliveries > maxDeliveries) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valores de entregas inválidos");
        }
        List<Courier> couriers = courierRepository.findCouriersByDeliveryCount(minDeliveries, maxDeliveries);
        if (couriers.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum entregador encontrado com esse número de entregas");
        }
        return couriers.stream().map(this::toResponseDTO).toList();
    }

    private Courier getCourierByIdEntity(long id) {
        return courierRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
    }

    private CourierResponseDTO toResponseDTO(Courier courier) {
        return new CourierResponseDTO(courier.getId(), courier.getName());
    }
}
