package lab1.service;

import lab1.domain.Category;
import lab1.domain.Product;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Fills the in-memory storage with mock data on startup (no database in Lab 1). */
@Component
public class MockDataInitializer implements ApplicationRunner {

    private final CategoryService categoryService;
    private final ProductService productService;

    public MockDataInitializer(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @Override
    public void run(ApplicationArguments args) {
        categoryService.createCategory(new Category(null, "Food", "Space food for cats"));
        categoryService.createCategory(new Category(null, "Toys", "Anti-gravity toys"));
        categoryService.createCategory(new Category(null, "Gadgets", "Cosmic gadgets"));

        productService.createProduct(product("Star Tuna", "Freeze-dried tuna for cats in orbit", "19.99", "Food"));
        productService.createProduct(product("Galaxy Milk", "Cosmic milk from the Milky Way", "12.50", "Food"));
        productService.createProduct(product("Comet Yarn Ball", "Anti-gravity yarn ball", "24.00", "Toys"));
    }

    private static Product product(String name, String description, String price, String categoryName) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setCategory(new Category(null, categoryName, null));
        product.setInStock(true);
        return product;
    }
}
