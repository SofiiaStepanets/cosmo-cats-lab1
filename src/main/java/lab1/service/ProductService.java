package lab1.service;

import lab1.domain.Category;
import lab1.domain.Product;
import lab1.exception.ProductAlreadyExistsException;
import lab1.exception.ProductNotFoundException;
import lab1.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public Product createProduct(Product product) {
        Category category = categoryService.getCategoryByName(product.getCategory().getName());
        ensureNameIsFreeInCategory(product.getName(), category, null);
        product.setId(null);
        product.setCategory(category);
        return productRepository.save(product);
    }

    public PageResult<Product> getProducts(int page, int size) {
        return new PageResult<>(
                productRepository.findPage(page, size),
                page,
                size,
                productRepository.count());
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public Product updateProduct(Long id, Product product) {
        getProductById(id);
        Category category = categoryService.getCategoryByName(product.getCategory().getName());
        ensureNameIsFreeInCategory(product.getName(), category, id);
        product.setId(id);
        product.setCategory(category);
        return productRepository.save(product);
    }

    @Transactional
    /** Idempotent: deleting a product that does not exist leaves the state unchanged. */
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    private void ensureNameIsFreeInCategory(String name, Category category, Long currentProductId) {
        productRepository.findByNameAndCategoryName(name, category.getName())
                .filter(existing -> !existing.getId().equals(currentProductId))
                .ifPresent(existing -> {
                    throw new ProductAlreadyExistsException(name, category.getName());
                });
    }
}
