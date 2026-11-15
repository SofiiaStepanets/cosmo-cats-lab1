package lab1.service;

import lab1.exception.CategoryAlreadyExistsException;
import lab1.repository.InMemoryCategoryRepository;
import lab1.repository.InMemoryProductRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MockDataInitializerTest {

    @Test
    void shouldSeedCategoriesAndProductsOnce() {
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        ProductService productService = new ProductService(new InMemoryProductRepository(), categoryService);
        MockDataInitializer initializer = new MockDataInitializer(categoryService, productService);

        initializer.run(null);

        assertEquals(3, categoryService.getAllCategories().size());
        assertEquals(3, productService.getProducts(0, 10).totalElements());
        assertEquals("Star Tuna", productService.getProductById(1L).getName());
        // the same category cannot be created twice
        assertThrows(CategoryAlreadyExistsException.class, () -> initializer.run(null));
    }
}
