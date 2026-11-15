package lab1.repository;

import lab1.domain.Product;

import java.util.List;
import java.util.Optional;

/**
 * Storage port for products. Lab 1 uses an in-memory implementation;
 * the service depends only on this interface, so the storage can be replaced by a database later.
 */
public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(Long id);

    /** One page of products ordered by id ascending, so pages are stable between requests. */
    List<Product> findPage(int page, int size);

    long count();

    Optional<Product> findByNameAndCategoryName(String name, String categoryName);

    void deleteById(Long id);
}
