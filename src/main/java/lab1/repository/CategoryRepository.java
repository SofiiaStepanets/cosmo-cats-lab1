package lab1.repository;

import lab1.domain.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Category save(Category category);

    Optional<Category> findByName(String name);

    boolean existsByName(String name);

    List<Category> findAll();
}
