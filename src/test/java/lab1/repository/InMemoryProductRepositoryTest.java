package lab1.repository;

import lab1.domain.Category;
import lab1.domain.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryProductRepositoryTest {

    private InMemoryProductRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository();
    }

    private static Product product(String name, String categoryName) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(new BigDecimal("19.99"));
        product.setCategory(new Category(1L, categoryName, null));
        return product;
    }

    @Test
    void saveShouldAssignSequentialIdsAndKeepExistingId() {
        Product first = repository.save(product("Star Tuna", "Food"));
        Product second = repository.save(product("Galaxy Milk", "Food"));

        assertEquals(1L, first.getId());
        assertEquals(2L, second.getId());

        first.setName("Star Tuna XL");
        repository.save(first);
        assertEquals(2, repository.count());
        assertEquals("Star Tuna XL", repository.findById(1L).orElseThrow().getName());
    }

    @Test
    void findPageShouldReturnStableOrderById() {
        for (int i = 1; i <= 5; i++) {
            repository.save(product("Star " + i, "Food"));
        }
        repository.deleteById(2L);

        List<Long> firstPage = repository.findPage(0, 2).stream().map(Product::getId).toList();
        List<Long> secondPage = repository.findPage(1, 2).stream().map(Product::getId).toList();
        List<Long> lastPage = repository.findPage(2, 2).stream().map(Product::getId).toList();

        assertEquals(List.of(1L, 3L), firstPage);
        assertEquals(List.of(4L, 5L), secondPage);
        assertTrue(lastPage.isEmpty());
        assertEquals(firstPage, repository.findPage(0, 2).stream().map(Product::getId).toList());
    }

    @Test
    void findByNameAndCategoryNameShouldIgnoreCase() {
        repository.save(product("Star Tuna", "Food"));

        assertTrue(repository.findByNameAndCategoryName("star tuna", "FOOD").isPresent());
        assertTrue(repository.findByNameAndCategoryName("Star Tuna", "Toys").isEmpty());
    }

    @Test
    void deleteByIdShouldBeIdempotent() {
        repository.save(product("Star Tuna", "Food"));

        repository.deleteById(1L);
        repository.deleteById(1L);

        assertTrue(repository.findById(1L).isEmpty());
        assertEquals(0, repository.count());
    }
}
