package lab1.service;

import lab1.domain.Category;
import lab1.exception.CategoryAlreadyExistsException;
import lab1.exception.CategoryInUseException;
import lab1.exception.CategoryNotFoundException;
import lab1.repository.CategoryRepository;
import lab1.repository.ProductRepository;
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

    @Mock
    private ProductRepository productRepository;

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

        assertThrows(CategoryAlreadyExistsException.class,
                () -> categoryService.createCategory(new Category(null, "Food", null)));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void getCategoryByNameAndByIdShouldReturnOrThrow() {
        Category food = new Category(1L, "Food", null);
        when(categoryRepository.findByName("Food")).thenReturn(Optional.of(food));
        when(categoryRepository.findByName("Nope")).thenReturn(Optional.empty());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(food));
        when(categoryRepository.findById(9L)).thenReturn(Optional.empty());

        assertSame(food, categoryService.getCategoryByName("Food"));
        assertSame(food, categoryService.getCategoryById(1L));
        assertThrows(CategoryNotFoundException.class, () -> categoryService.getCategoryByName("Nope"));
        assertThrows(CategoryNotFoundException.class, () -> categoryService.getCategoryById(9L));
    }

    @Test
    void getAllCategoriesShouldReturnRepositoryResult() {
        List<Category> categories = List.of(new Category(1L, "Food", null));
        when(categoryRepository.findAll()).thenReturn(categories);

        assertEquals(categories, categoryService.getAllCategories());
    }

    @Test
    void updateCategoryShouldKeepPathIdWhenNameIsUnchanged() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(new Category(1L, "Food", null)));
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        Category updated = categoryService.updateCategory(1L, new Category(5L, "food", "New description"));

        assertEquals(1L, updated.getId());
        verify(categoryRepository, never()).existsByName(any());
    }

    @Test
    void updateCategoryShouldRejectRenameToExistingName() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(new Category(1L, "Food", null)));
        when(categoryRepository.existsByName("Toys")).thenReturn(true);

        assertThrows(CategoryAlreadyExistsException.class,
                () -> categoryService.updateCategory(1L, new Category(null, "Toys", null)));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void updateCategoryShouldThrowWhenNotFound() {
        when(categoryRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class,
                () -> categoryService.updateCategory(9L, new Category(null, "Toys", null)));
    }

    @Test
    void deleteCategoryShouldRefuseWhenCategoryHasProducts() {
        when(productRepository.existsByCategoryId(1L)).thenReturn(true);

        assertThrows(CategoryInUseException.class, () -> categoryService.deleteCategory(1L));
        verify(categoryRepository, never()).deleteById(any());
    }

    @Test
    void deleteCategoryShouldDeleteEmptyCategory() {
        when(productRepository.existsByCategoryId(1L)).thenReturn(false);

        categoryService.deleteCategory(1L);

        verify(categoryRepository).deleteById(1L);
    }
}
