package pt.ul.fc.css.tascaeats.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pt.ul.fc.css.tascaeats.Dtos.Product.ProductCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductUpdateDTO;
import pt.ul.fc.css.tascaeats.Enums.ProductCategory;
import pt.ul.fc.css.tascaeats.Services.ProductService;

/**
 * Controlador responsável pelas operações relacionadas com os produtos.
 */
@RestController
@RequestMapping("/css/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * Cria um novo produto.
     * 
     * @param dto Dados para a criação do produto.
     * @return Resposta contendo o DTO do produto criado.
     */
    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(@RequestBody ProductCreateDTO dto) {
        ProductResponseDTO result = productService.createProduct(dto);
        return ResponseEntity.ok(result);
    }

    /**
     * Atualiza as informações num produto existente.
     * 
     * @param id Identificador do produto.
     * @param dto Novos dados para a atualização do produto.
     * @return Resposta contendo o DTO do produto atualizado.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable long id, @RequestBody ProductUpdateDTO dto) {
        ProductResponseDTO result = productService.productUpdate(id, dto);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra produtos por nome.
     * 
     * @param name Nome do produto a pesquisar.
     * @return Resposta contendo a lista de produtos encontrados.
     */
    @GetMapping("/by-name")
    public ResponseEntity<List<ProductResponseDTO>> searchByName(@RequestParam String name) {
        List<ProductResponseDTO> result = productService.searchByName(name);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra produtos por faixa de preço.
     * 
     * @param minPrice Preço mínimo.
     * @param maxPrice Preço máximo.
     * @return Resposta contendo a lista de produtos encontrados.
     */
    @GetMapping("/by-price")
    public ResponseEntity<List<ProductResponseDTO>> searchByPrice(
            @RequestParam(defaultValue = "0.0") float minPrice,
            @RequestParam(defaultValue = "999999.0") float maxPrice) {
        List<ProductResponseDTO> result = productService.searchByPrice(minPrice, maxPrice);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra produtos por categoria.
     * 
     * @param category Categoria do produto.
     * @return Resposta contendo a lista de produtos encontrados.
     */
    @GetMapping("/by-category")
    public ResponseEntity<List<ProductResponseDTO>> searchByCategory(@RequestParam ProductCategory category) {
        List<ProductResponseDTO> result = productService.searchByCategory(category);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra produtos por disponibilidade.
     * Apenas administradores e entregadores podem usar este filtro.
     * 
     * @param available True para produtos disponíveis, false para esgotados.
     * @return Resposta contendo a lista de produtos encontrados.
     */
    @GetMapping("/by-availability")
    public ResponseEntity<List<ProductResponseDTO>> searchByAvailability(@RequestParam boolean available) {
        List<ProductResponseDTO> result = productService.searchByAvailability(available);
        return ResponseEntity.ok(result);
    }

    /**
     * Filtra produtos por popularidade (número de vezes que foi pedido).
     * 
     * @param startDate Data inicial (formato: yyyy-MM-dd).
     * @param endDate Data final (formato: yyyy-MM-dd).
     * @param minPopularity Número mínimo de pedidos.
     * @param maxPopularity Número máximo de pedidos.
     * @return Resposta contendo a lista de produtos encontrados.
     */
    @GetMapping("/by-popularity")
    public ResponseEntity<List<ProductResponseDTO>> searchByPopularity(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "0") long minPopularity,
            @RequestParam(defaultValue = "999999") long maxPopularity) {
        List<ProductResponseDTO> result = productService.searchByPopularity(startDate, endDate, minPopularity, maxPopularity);
        return ResponseEntity.ok(result);
    }
}
