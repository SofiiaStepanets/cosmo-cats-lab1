package lab1.repository;

import lab1.domain.Category;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryCategoryRepository implements CategoryRepository {

    // Category names are unique case-insensitively, so the normalized name is the key
    private final Map<String, Category> categoriesByName = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();

    @Override
    public Category save(Category category) {
        if (category.getId() == null) {
            category.setId(idSequence.incrementAndGet());
        }
        categoriesByName.put(key(category.getName()), category);
        return category;
    }

    @Override
    public Optional<Category> findByName(String name) {
        return Optional.ofNullable(categoriesByName.get(key(name)));
    }

    @Override
    public boolean existsByName(String name) {
        return categoriesByName.containsKey(key(name));
    }

    @Override
    public List<Category> findAll() {
        return categoriesByName.values().stream()
                .sorted(Comparator.comparing(Category::getId))
                .toList();
    }

    private static String key(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
