package lab1.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lab1.domain.Product;
import lab1.dto.PagedResponse;
import lab1.dto.ProductDetailsDTO;
import lab1.mapper.ProductMapper;
import lab1.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductController(ProductService productService, ProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

    @GetMapping
    public PagedResponse<ProductDetailsDTO> getProducts(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return productMapper.toProductPageDto(productService.getProducts(page, size));
    }

    @GetMapping("/{id}")
    public ProductDetailsDTO getProductById(@PathVariable Long id) {
        return productMapper.toProductDto(productService.getProductById(id));
    }

    @PostMapping
    public ResponseEntity<ProductDetailsDTO> createProduct(@RequestBody @Valid ProductDetailsDTO dto) {
        Product created = productService.createProduct(productMapper.toProduct(dto));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(productMapper.toProductDto(created));
    }

    @PutMapping("/{id}")
    public ProductDetailsDTO updateProduct(@PathVariable Long id, @RequestBody @Valid ProductDetailsDTO dto) {
        return productMapper.toProductDto(productService.updateProduct(id, productMapper.toProduct(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
