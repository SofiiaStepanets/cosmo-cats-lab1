package lab1.service;

import lab1.domain.Category;
import lab1.domain.Product;
import lab1.exception.CategoryNotFoundException;
import lab1.exception.ProductAlreadyExistsException;
import lab1.exception.ProductNotFoundException;
import lab1.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private ProductService productService;

    private Category food;

    @BeforeEach
    void setUp() {
        food = new Category(1L, "Food", "Space food");
    }

    private static Product product(Long id, String name) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(new BigDecimal("19.99"));
        product.setCategory(new Category(null, "Food", null));
        return product;
    }

    @Test
    void createProductShouldResolveCategoryAndIgnoreIdFromRequest() {
        when(categoryService.getCategoryByName("Food")).thenReturn(food);
        when(productRepository.findByNameAndCategoryName("Star Tuna", "Food")).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product created = productService.createProduct(product(777L, "Star Tuna"));

        assertNull(created.getId());
        assertSame(food, created.getCategory());
        verify(productRepository).save(created);
    }

    @Test
    void createProductShouldRejectDuplicateNameInCategory() {
        when(categoryService.getCategoryByName("Food")).thenReturn(food);
        when(productRepository.findByNameAndCategoryName("Star Tuna", "Food"))
                .thenReturn(Optional.of(product(1L, "Star Tuna")));

        assertThrows(ProductAlreadyExistsException.class, () -> productService.createProduct(product(null, "Star Tuna")));
        verify(productRepository, never()).save(any());
    }

    @Test
    void createProductShouldPropagateUnknownCategory() {
        when(categoryService.getCategoryByName("Food")).thenThrow(new CategoryNotFoundException("Food"));

        assertThrows(CategoryNotFoundException.class, () -> productService.createProduct(product(null, "Star Tuna")));
        verifyNoInteractions(productRepository);
    }

    @Test
    void getProductsShouldReturnRequestedPageWithTotal() {
        List<Product> content = List.of(product(3L, "Comet Ball"));
        when(productRepository.findPage(1, 2)).thenReturn(content);
        when(productRepository.count()).thenReturn(3L);

        PageResult<Product> page = productService.getProducts(1, 2);

        assertEquals(content, page.content());
        assertEquals(1, page.page());
        assertEquals(2, page.size());
        assertEquals(3L, page.totalElements());
    }

    @Test
    void getProductByIdShouldReturnProduct() {
        Product product = product(1L, "Star Tuna");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertSame(product, productService.getProductById(1L));
    }

    @Test
    void getProductByIdShouldThrowWhenNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        ProductNotFoundException ex = assertThrows(ProductNotFoundException.class,
                () -> productService.getProductById(999L));
        assertEquals(999L, ex.getProductId());
    }

    @Test
    void updateProductShouldKeepPathIdAndResolveCategory() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(1L, "Star Tuna")));
        when(categoryService.getCategoryByName("Food")).thenReturn(food);
        when(productRepository.findByNameAndCategoryName("Star Tuna", "Food"))
                .thenReturn(Optional.of(product(1L, "Star Tuna")));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product updated = productService.updateProduct(1L, product(555L, "Star Tuna"));

        assertEquals(1L, updated.getId());
        assertSame(food, updated.getCategory());
    }

    @Test
    void updateProductShouldRejectNameOfAnotherProduct() {
        when(productRepository.findById(2L)).thenReturn(Optional.of(product(2L, "Galaxy Milk")));
        when(categoryService.getCategoryByName("Food")).thenReturn(food);
        when(productRepository.findByNameAndCategoryName("Star Tuna", "Food"))
                .thenReturn(Optional.of(product(1L, "Star Tuna")));

        assertThrows(ProductAlreadyExistsException.class,
                () -> productService.updateProduct(2L, product(null, "Star Tuna")));
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateProductShouldThrowWhenProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.updateProduct(999L, product(null, "Star Tuna")));
        verifyNoInteractions(categoryService);
    }

    @Test
    void deleteProductShouldDelegateToRepository() {
        productService.deleteProduct(1L);

        verify(productRepository).deleteById(1L);
    }
}
