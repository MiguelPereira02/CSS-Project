package pt.ul.fc.css.tascaeats.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pt.ul.fc.css.tascaeats.Dtos.User.UserCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.User.UserLoginDTO;
import pt.ul.fc.css.tascaeats.Dtos.User.UserResponseDTO;
import pt.ul.fc.css.tascaeats.Enums.UserType;
import pt.ul.fc.css.tascaeats.Services.UserService;

//Falta o @ApiOperation

/**
 * Controlador responsável pelas operações relacionadas com os utilizadores.
 */
@RestController
@RequestMapping("/css/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Autentica um utilizador verificando a sua credencial (username) através de
     * login.
     * 
     * @param dto Dados de login (username e password).
     * @return Resposta contendo a informação do perfil do utilizador autenticado.
     */
    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> loginUser(@RequestBody UserLoginDTO dto) {
        UserResponseDTO result = userService.loginUser(dto);
        return ResponseEntity.ok(result);
    }

    /**
     * Cria um novo utilizador na plataforma.
     * 
     * @param dto Estrutura de dados com os detalhes a usar na criação do
     *            utilizador.
     * @return Resposta contendo o DTO do novo utilizador.
     */
    @PostMapping("/")
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody UserCreateDTO dto) {
        UserResponseDTO result = userService.createUser(dto);
        return ResponseEntity.ok(result);
    }

    /**
     * Remove um utilizador do sistema dado o seu id.
     * 
     * @param id Identificador do utilizador a remover.
     */
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable long id) {
        userService.deleteUser(id);
    }

    /**
     * Verifica e obtém os detalhes de um utilizador existente pelo seu id.
     * 
     * @param id Identificador do utilizador a consultar.
     * @return Resposta contendo os dados recolhidos num DTO.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> checkUser(@PathVariable long id) {
        UserResponseDTO result = userService.checkUser(id);
        return ResponseEntity.ok(result);
    }

    /**
     * Atualiza dados de um utilizador.
     * 
     * @param id  Identificador do utilizador a atualizar.
     * @param dto Os novos dados do utilizador.
     * @return Resposta contendo o DTO do utilizador atualizado.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable long id, @RequestBody UserLoginDTO dto) {
        UserResponseDTO result = userService.updateUser(id, dto);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra utilizadores por nome.
     * 
     * @param name Nome do utilizador a pesquisar.
     * @return Resposta contendo a lista de utilizadores encontrados.
     */
    @GetMapping("/by-name")
    public ResponseEntity<UserResponseDTO> searchByName(@RequestParam String name) {
        UserResponseDTO result = userService.searchByName(name);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra utilizadores por tipo.
     * 
     * @param type Tipo de utilizador (CLIENT, COURIER, ADMIN).
     * @return Resposta contendo a lista de utilizadores encontrados.
     */
    @GetMapping("/by-type")
    public ResponseEntity<List<UserResponseDTO>> searchByUserType(@RequestParam UserType type) {
        List<UserResponseDTO> result = userService.searchByUserType(type);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra clientes por número de pedidos realizados.
     * 
     * @param minOrders Número mínimo de pedidos.
     * @param maxOrders Número máximo de pedidos.
     * @return Resposta contendo a lista de clientes encontrados.
     */
    @GetMapping("/clients/by-orders-count")
    public ResponseEntity<List<UserResponseDTO>> searchClientsByOrderCount(
            @RequestParam(defaultValue = "0") int minOrders,
            @RequestParam(defaultValue = "99999") int maxOrders) {
        List<UserResponseDTO> result = userService.searchClientsByOrderCount(minOrders, maxOrders);
        return ResponseEntity.ok(result);
    }
}