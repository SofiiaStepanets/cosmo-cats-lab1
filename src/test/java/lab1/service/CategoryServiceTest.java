package lab1.service;

import lab1.domain.Category;
import lab1.exception.CategoryAlreadyExistsException;
import lab1.exception.CategoryNotFoundException;
import lab1.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createCategoryShouldSaveNewCategoryIgnoringId() {
        when(categoryRepository.existsByName("Food")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        Category created = categoryService.createCategory(new Category(99L, "Food", "Space food"));

        assertNull(created.getId());
        verify(categoryRepository).save(created);
    }

    @Test
    void createCategoryShouldRejectExistingName() {
        when(categoryRepository.existsByName("Food")).thenReturn(true);

        CategoryAlreadyExistsException ex = assertThrows(CategoryAlreadyExistsException.class,
                () -> categoryService.createCategory(new Category(null, "Food", null)));
        assertEquals("Food", ex.getCategoryName());
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void getCategoryByNameShouldReturnOrThrow() {
        Category food = new Category(1L, "Food", null);
        when(categoryRepository.findByName("Food")).thenReturn(Optional.of(food));
        when(categoryRepository.findByName("Nope")).thenReturn(Optional.empty());

        assertSame(food, categoryService.getCategoryByName("Food"));
        assertThrows(CategoryNotFoundException.class, () -> categoryService.getCategoryByName("Nope"));
    }

    @Test
    void getAllCategoriesShouldReturnRepositoryResult() {
        List<Category> categories = List.of(new Category(1L, "Food", null));
        when(categoryRepository.findAll()).thenReturn(categories);

        assertEquals(categories, categoryService.getAllCategories());
    }
}
