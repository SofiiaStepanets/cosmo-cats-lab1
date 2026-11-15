package lab1.repository;

import lab1.domain.Category;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryCategoryRepositoryTest {

    private final InMemoryCategoryRepository repository = new InMemoryCategoryRepository();

    @Test
    void namesShouldBeCaseInsensitiveAndOrderedById() {
        repository.save(new Category(null, "Toys", null));
        repository.save(new Category(null, "Food", null));

        assertTrue(repository.existsByName(" food "));
        assertEquals("Food", repository.findByName("FOOD").orElseThrow().getName());
        assertTrue(repository.findByName("Gadgets").isEmpty());
        assertEquals("Toys", repository.findAll().get(0).getName());
        assertEquals(2L, repository.findAll().get(1).getId());
    }
}
