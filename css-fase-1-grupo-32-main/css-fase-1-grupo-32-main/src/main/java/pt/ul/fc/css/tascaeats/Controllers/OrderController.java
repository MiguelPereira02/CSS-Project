package pt.ul.fc.css.tascaeats.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pt.ul.fc.css.tascaeats.Dtos.Order.OrderCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Order.OrderResponseDTO;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;
import pt.ul.fc.css.tascaeats.Enums.PaymentType;
import pt.ul.fc.css.tascaeats.Services.OrderService;

/**
 * Controlador responsável pelas operações relacionadas com os pedidos.
 */
@RestController
@RequestMapping("/css/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * Cria um novo pedido.
     * 
     * @param dto Dados necessários para a criação do pedido.
     * @return Resposta contendo o DTO do pedido criado.
     */
    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(@RequestBody OrderCreateDTO dto) {
        OrderResponseDTO result = orderService.createOrder(dto);
        return ResponseEntity.ok(result);
    }

    /**
     * Regista e processa o pagamento de um pedido.
     * 
     * @param id      Identificador do pedido.
     * @param payType Tipo de pagamento a ser efetuado.
     * @param detail  Detalhe do pagamento (telemóvel, bandeira ou troco).
     * @return Resposta contendo o DTO do pedido atualizado.
     */
    @PatchMapping("/{id}/payment")
    public ResponseEntity<OrderResponseDTO> registProcessPaymentOrder(@PathVariable long id,
            @RequestParam PaymentType payType, @RequestParam String detail) {
        OrderResponseDTO result = orderService.registPaymentOrder(id, payType, detail);
        return ResponseEntity.ok(result);
    }

    /**
     * Atualiza o estado de um pedido.
     * 
     * @param id     Identificador do pedido.
     * @param status Novo estado do pedido.
     * @return Resposta contendo o DTO do pedido atualizado.
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponseDTO> updateStateOrder(@PathVariable long id, @RequestParam OrderStatus status) {
        OrderResponseDTO result = orderService.updateStatusOrder(id, status);
        return ResponseEntity.ok(result);
    }

    /**
     * Cancela um pedido.
     * 
     * @param id Identificador do pedido a cancelar.
     * @return Resposta contendo o DTO do pedido cancelado.
     */
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponseDTO> cancelOrder(@PathVariable long id) {
        OrderResponseDTO result = orderService.cancelOrder(id);
        return ResponseEntity.ok(result);
    }
}
