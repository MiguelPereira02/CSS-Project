package pt.ul.fc.css.tascaeats.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pt.ul.fc.css.tascaeats.Entities.Address;
import pt.ul.fc.css.tascaeats.Dtos.User.UserCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.User.UserLoginDTO;
import pt.ul.fc.css.tascaeats.Dtos.User.UserResponseDTO;
import pt.ul.fc.css.tascaeats.Entities.Admin;
import pt.ul.fc.css.tascaeats.Entities.Client;
import pt.ul.fc.css.tascaeats.Entities.User;
import pt.ul.fc.css.tascaeats.Enums.UserType;
import pt.ul.fc.css.tascaeats.kafka.KafkaCourierProducer;
import pt.ul.fc.css.tascaeats.Repositories.UserRepository;

/**
 * Serviço que gere os utilizadores
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KafkaCourierProducer kafkaCourierProducer;

    /**
     * Valida um pedido de login baseado no Nome do Utilizador.
     * 
     * @param dto DTO com os detalhes de credenciais.
     * @return DTO contendo a informação do utilizador.
     */
    public UserResponseDTO loginUser(UserLoginDTO dto) {
        User user = userRepository.findByName(dto.name()).orElse(null);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não existe");
        }
        String type = getUserTypeStr(user);
        return new UserResponseDTO(user.getId(), user.getName(), type);
    }

    /**
     * Adiciona um novo utilizador válido ao sistema
     * 
     * @param dto Informação de registo de utilizador.
     * @return DTO contendo a informação do utilizador.
     */
    public UserResponseDTO createUser(UserCreateDTO dto) {
        if (dto.name() == null || dto.password() == null || dto.type() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Atributos obrigatórios não preenchidos");
        User checkUser = userRepository.findByName(dto.name()).orElse(null);
        if (checkUser != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nome de utilizador já existente");
        if (dto.name().length() == 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O nome de utilizador deve ter pelo menos 1 caracter");
        if (dto.password().length() == 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A palavra-passe deve ter pelo menos 1 caracter");
        
        User newUser;
        switch (dto.type()) {
            case ADMIN:
                newUser = new Admin();
                break;
            case COURIER:
                newUser = new User();
                break;
            default:
                newUser = new Client();
        }
        newUser.setName(dto.name());
        newUser.setPassword(dto.password());
        userRepository.save(newUser);

        if (dto.type().equals(UserType.COURIER)) {
            kafkaCourierProducer.sendCourierCreated(newUser.getId(), newUser.getName(), newUser.getPassword());
        }

        return new UserResponseDTO(newUser.getId(), newUser.getName(), dto.type().name());
    }

    /**
     * Remove inteiramente um utilizador recorrendo ao seu repositório.
     * 
     * @param id O identificador do utilizador.
     */
    public void deleteUser(long id) {
        User userDelete = userRepository.findById(id).orElse(null);
        if (userDelete == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado");
        }
        if ("COURIER".equals(getUserTypeStr(userDelete))) {
            kafkaCourierProducer.sendCourierDeleted(id);
        }
        userRepository.delete(userDelete);
    }

    /**
     * Retorna a informação do utilizador.
     * 
     * @param id O identificador do utilizador buscado.
     *           * @return DTO contendo a informação do utilizador.
     */
    public UserResponseDTO checkUser(long id) {
        User checkUser = getUserByIdEntity(id);
        String type = getUserTypeStr(checkUser);
        return new UserResponseDTO(checkUser.getId(), checkUser.getName(), type);
    }

    /**
     * Edita os atributos de um utilizador.
     * 
     * @param id  ID do utilizador alvo.
     * @param dto Detalhes novos.
     * @return DTO contendo a informação do utilizador.
     */
    public UserResponseDTO updateUser(long id, UserLoginDTO dto) {
        User updateUser = getUserByIdEntity(id);
        boolean changed = false;
        if (dto.name() != null) {
            String newName = dto.name().trim();
            if (newName.isEmpty())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "O nome de utilizador deve ter pelo menos 1 caracter");
            if (!newName.equalsIgnoreCase(updateUser.getName().trim())) {
                User user = userRepository.findByName(newName).orElse(null);
                if (user != null)
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Existe um utilizador com esse nome");
                updateUser.setName(newName);
                changed = true;
            }
        }
        if (dto.password() != null) {
            updateUser.setPassword(dto.password());
            changed = true;
        }
        userRepository.save(updateUser);
        if (changed && "COURIER".equals(getUserTypeStr(updateUser))) {
            kafkaCourierProducer.sendCourierUpdated(updateUser.getId(), updateUser.getName(), updateUser.getPassword());
        }
        String type = getUserTypeStr(updateUser);
        return new UserResponseDTO(updateUser.getId(), updateUser.getName(), type);
    }

    /**
     * Procura um utilizador por ID e devolve o DTO com o tipo correto.
     * 
     * @param id ID do utilizador.
     * @return DTO com informação do utilizador.
     */
    public UserResponseDTO getUserById(long id) {
        User user = getUserByIdEntity(id);
        String type = getUserTypeStr(user);
        return new UserResponseDTO(user.getId(), user.getName(), type);
    }

    /**
     * Método interno para obter a entidade User.
     */
    User getUserByIdEntity(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
    }

    /**
     * Filtra utilizadores por nome
     * 
     * @param name Nome do utilizador a pesquisar.
     * @return Lista de DTOs de utilizadores encontrados.
     */
    public UserResponseDTO searchByName(String name) {
        User user = userRepository.findByName(name).orElse(null);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum utilizador encontrado com esse nome");
        }
        String type = getUserTypeStr(user);
        return new UserResponseDTO(user.getId(), user.getName(), type);
    }

    private String getUserTypeStr(User user) {
        if (user instanceof Admin) {
            return "ADMIN";
        } else if (user instanceof Client) {
            return "CLIENT";
        } else {
            return "COURIER";
        }
    }

    /**
     * Filtra utilizadores por tipo
     * 
     * @param type Tipo de utilizador (CLIENT, COURIER, ADMIN).
     * @return Lista de DTOs de utilizadores encontrados.
     */
    public List<UserResponseDTO> searchByUserType(UserType type) {
        Class<?> userClass;
        switch (type) {
            case CLIENT:
                userClass = Client.class;
                break;
            case ADMIN:
                userClass = Admin.class;
                break;
            default:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de utilizador inválido");
        }
        List<User> users = userRepository.findByUserType(userClass);
        if (users.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum utilizador encontrado desse tipo");
        }
        return users.stream().map(u -> new UserResponseDTO(u.getId(), u.getName(), type.name())).toList();
    }

    /**
     * Filtra clientes por número de pedidos realizados
     * 
     * @param minOrders Número mínimo de pedidos.
     * @param maxOrders Número máximo de pedidos.
     * @return Lista de DTOs de clientes encontrados.
     */
    public List<UserResponseDTO> searchClientsByOrderCount(int minOrders, int maxOrders) {
        if (minOrders < 0 || maxOrders < 0 || minOrders > maxOrders) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valores de pedidos inválidos");
        }
        List<User> users = userRepository.findClientsByOrderCount(minOrders, maxOrders);
        if (users.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nenhum cliente encontrado com esse número de pedidos");
        }
        return users.stream().map(u -> new UserResponseDTO(u.getId(), u.getName(), "CLIENT")).toList();
    }

    public List<Address> getClientAddresses(long clientId) {
        User user = getUserByIdEntity(clientId);
        if (!(user instanceof Client)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O utilizador não é um cliente");
        }
        Client client = (Client) user;
        List<Address> addresses = client.getAddresses();
        return addresses != null ? addresses : List.of();
    }

    public void addClientAddress(long clientId, Address address) {
        User user = getUserByIdEntity(clientId);
        if (!(user instanceof Client)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O utilizador não é um cliente");
        }
        Client client = (Client) user;
        List<Address> addresses = client.getAddresses();
        if (addresses == null) {
            addresses = new java.util.ArrayList<>();
        }
        if (!addressExists(addresses, address)) {
            addresses.add(address);
        }
        client.setAddresses(addresses);
        userRepository.save(client);
    }

    private boolean addressExists(List<Address> addresses, Address newAddress) {
        for (Address a : addresses) {
            if (a.getStreet().equalsIgnoreCase(newAddress.getStreet())
                    && a.getCity().equalsIgnoreCase(newAddress.getCity())) {
                return true;
            }
        }
        return false;
    }
}
