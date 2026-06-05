package pt.ul.fc.css.tascaeats.Services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pt.ul.fc.css.tascaeats.Dtos.Product.ProductCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductResponseDTO;
import pt.ul.fc.css.tascaeats.Dtos.Product.ProductUpdateDTO;
import pt.ul.fc.css.tascaeats.Entities.Product;
import pt.ul.fc.css.tascaeats.Enums.ProductCategory;
import pt.ul.fc.css.tascaeats.Repositories.ProductRepository;

/**
 * Serviço responsável por gerir o catálogo de produtos.
 */
@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    /**
     * Regista um novo produto no sistema
     * 
     * @param dto Criação simples com dados chave do produto.
     * @return Atributos do produto.
     */
    public ProductResponseDTO createProduct(ProductCreateDTO dto) {
        if (dto.name() == null || dto.price() == null || dto.available() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Atributos obrigatórios não preenchidos");
        Product newProduct = new Product();
        newProduct.setName(dto.name());
        newProduct.setDescription(dto.description());
        newProduct.setPrice(dto.price());
        newProduct.setAvailable(dto.available());
        newProduct.setCategory(dto.category());
        productRepository.save(newProduct);
        return new ProductResponseDTO(newProduct);
    }

    /**
     * Atualiza os campos submetidos de um produto que já existe.
     * 
     * @param id  ID do produto.
     * @param dto Atributos que são intencionados a atualizar.
     * @return Atributos do produto.
     */
    public ProductResponseDTO productUpdate(long id, ProductUpdateDTO dto) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
        }
        if (dto.name() != null) {
            if (dto.name().length() == 0)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome tem de ter pelo menos 1 caracter");
            product.setName(dto.name());
        }
        if (dto.available() != null) {
            product.setAvailable(dto.available());
        }
        if (dto.description() != null) {
            product.setDescription(dto.description());
        }
        if (dto.price() != null) {
            product.setPrice(dto.price());
        }
        productRepository.save(product);
        return new ProductResponseDTO(product);
    }

    /**
     * Devolve o objeto ´Product´ que corresponde ao ID
     * 
     * @param id ID do restaurante.
     * @return Objeto ´Product´ que corresponde ao ID.
     */
    public Product getProductById(long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
        }
        return product;
    }

    /**
     * Adiciona/Atualiza um produto
     * 
     * @param id ID do restaurante.
     */
    void saveProduct(Product product) {
        if (product != null)
            productRepository.save(product);
    }

    /**
     * Apaga um produto
     * 
     * @param id ID do restaurante.
     */
    public void deleteProduct(long id) {
        productRepository.deleteById(id);
    }

    /**
     * Consulta se todos os produtos estão disponiveis
     * 
     * @param productsIds Uma lista com os IDs dos produtos.
     * @return Uma lista com os produtos.
     */
    List<Product> checkAvailable(List<Long> productsIds) {
        List<Product> result = new ArrayList<>();
        for (Long id : productsIds) {
            if (id == null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Id não pode ser null");
            Product p = productRepository.findById(id).orElse(null);
            if (p == null)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
            if (!p.getAvailable())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "O produto " + p.getName() + " não está disponível");
            result.add(p);
        }
        return result;
    }

    /**
     * Filtra produtos por nome
     * 
     * @param name Nome do produto a pesquisar.
     * @return Lista de DTOs de produtos encontrados.
     */
    public List<ProductResponseDTO> searchByName(String name) {
        List<Product> products = productRepository.findByName(name);
        if (products.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum produto encontrado com esse nome");
        }
        return products.stream().map(ProductResponseDTO::new).toList();
    }

    /**
     * Filtra produtos por faixa de preço
     * 
     * @param minPrice Preço mínimo.
     * @param maxPrice Preço máximo.
     * @return Lista de DTOs de produtos encontrados.
     */
    public List<ProductResponseDTO> searchByPrice(float minPrice, float maxPrice) {
        if (minPrice < 0 || maxPrice < 0 || minPrice > maxPrice) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preços inválidos");
        }
        List<Product> products = productRepository.findByPriceBetween(minPrice, maxPrice);
        if (products.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum produto encontrado nessa faixa de preço");
        }
        return products.stream().map(ProductResponseDTO::new).toList();
    }

    /**
     * Filtra produtos por categoria
     * 
     * @param category Categoria do produto.
     * @return Lista de DTOs de produtos encontrados.
     */
    public List<ProductResponseDTO> searchByCategory(ProductCategory category) {
        List<Product> products = productRepository.findByCategory(category);
        if (products.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum produto encontrado nessa categoria");
        }
        return products.stream().map(ProductResponseDTO::new).toList();
    }

    /**
     * Filtra produtos por disponibilidade
     * 
     * @param available True para produtos disponíveis, false para esgotados.
     * @return Lista de DTOs de produtos encontrados.
     */
    public List<ProductResponseDTO> searchByAvailability(Boolean available) {
        List<Product> products = productRepository.findByAvailable(available);
        if (products.isEmpty()) {
            String status = available ? "disponíveis" : "esgotados";
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum produto " + status + " encontrado");
        }
        return products.stream().map(ProductResponseDTO::new).toList();
    }

    /**
     * Filtra produtos por popularidade (número de vezes que foi pedido)
     * 
     * @param startDate     Data inicial (formato: yyyy-MM-dd).
     * @param endDate       Data final (formato: yyyy-MM-dd).
     * @param minPopularity Número mínimo de pedidos.
     * @param maxPopularity Número máximo de pedidos.
     * @return Lista de DTOs de produtos encontrados.
     */
    public List<ProductResponseDTO> searchByPopularity(String startDate, String endDate,
            long minPopularity, long maxPopularity) {
        if (minPopularity < 0 || maxPopularity < 0 || minPopularity > maxPopularity) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valores de popularidade inválidos");
        }
        List<Product> products = productRepository.findByPopularity(startDate, endDate, minPopularity, maxPopularity);
        if (products.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum produto encontrado com essa popularidade");
        }
        return products.stream().map(ProductResponseDTO::new).toList();
    }
}
