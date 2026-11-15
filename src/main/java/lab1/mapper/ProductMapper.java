package lab1.mapper;

import lab1.domain.Category;
import lab1.domain.Product;
import lab1.dto.PagedResponse;
import lab1.dto.ProductDetailsDTO;
import lab1.service.PageResult;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    /** A product always belongs to a category: the service resolves it before saving. */
    public ProductDetailsDTO toProductDto(Product product) {
        ProductDetailsDTO dto = new ProductDetailsDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setCategory(product.getCategory().getName());
        dto.setInStock(product.isInStock());
        return dto;
    }

    /** The id is not copied: it comes from the server (POST) or from the URL (PUT). */
    public Product toProduct(ProductDetailsDTO dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(new Category(null, dto.getCategory(), null));
        product.setInStock(dto.isInStock());
        return product;
    }

    public PagedResponse<ProductDetailsDTO> toProductPageDto(PageResult<Product> page) {
        return new PagedResponse<>(
                page.content().stream().map(this::toProductDto).toList(),
                page.page(),
                page.size(),
                page.totalElements());
    }
}
