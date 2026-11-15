package lab1.repository;

import lab1.domain.Product;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryProductRepository implements ProductRepository {

    // Sorted by key (id): iteration order is deterministic, unlike HashMap
    private final ConcurrentNavigableMap<Long, Product> products = new ConcurrentSkipListMap<>();
    private final AtomicLong idSequence = new AtomicLong();

    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idSequence.incrementAndGet());
        }
        products.put(product.getId(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findPage(int page, int size) {
        return products.values().stream()
                .skip((long) page * size)
                .limit(size)
                .toList();
    }

    @Override
    public long count() {
        return products.size();
    }

    @Override
    public Optional<Product> findByNameAndCategoryName(String name, String categoryName) {
        return products.values().stream()
                .filter(product -> product.getName().equalsIgnoreCase(name)
                        && product.getCategory().getName().equalsIgnoreCase(categoryName))
                .findFirst();
    }

    @Override
    public void deleteById(Long id) {
        products.remove(id);
    }
}
