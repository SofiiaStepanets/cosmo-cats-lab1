package lab1.repository;

import lab1.domain.Product;
import lab1.repository.projection.ProductSummaryView;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Same storage contract as in Lab 1 (save, findById, findPage, count, findByNameAndCategoryName, deleteById),
 * now implemented by Spring Data JPA, so ProductService did not have to change.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** One page ordered by id; LIMIT/OFFSET is executed by the database, not in memory. */
    default List<Product> findPage(int page, int size) {
        return findAllBy(PageRequest.of(page, size, Sort.by("id")));
    }

    /** Page content only, without the extra count query that findAll(Pageable) runs. */
    List<Product> findAllBy(Pageable pageable);

    Optional<Product> findByNameAndCategoryName(String name, String categoryName);

    boolean existsByCategoryId(Long categoryId);

    @Query("""
            select p.id as id, p.name as name, p.price as price
            from Product p
            where p.category.name = :categoryName and p.inStock = true
            order by p.price asc
            """)
    List<ProductSummaryView> findInStockByCategory(@Param("categoryName") String categoryName);

    List<ProductSummaryView> findByPriceBetweenOrderByPriceAsc(BigDecimal min, BigDecimal max);
}
