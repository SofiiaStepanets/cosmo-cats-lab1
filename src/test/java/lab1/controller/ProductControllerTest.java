package lab1.controller;

import lab1.domain.Category;
import lab1.domain.Product;
import lab1.exception.CategoryNotFoundException;
import lab1.exception.GlobalExceptionHandler;
import lab1.exception.ProductAlreadyExistsException;
import lab1.exception.ProductNotFoundException;
import lab1.mapper.ProductMapper;
import lab1.service.PageResult;
import lab1.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {

    private static final String VALID_BODY = """
            {
                "name": "Star Cat",
                "description": "Food for cosmic cats",
                "price": 19.99,
                "category": "Food",
                "inStock": true
            }
            """;

    private ProductService productService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        productService = mock(ProductService.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new ProductController(productService, new ProductMapper()))
                .setValidator(validator)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static Product product(Long id, String name, String price) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription("Food for cosmic cats");
        product.setPrice(new BigDecimal(price));
        product.setInStock(true);
        product.setCategory(new Category(1L, "Food", null));
        return product;
    }

    // ---------- GET list ----------

    @Test
    void getProductsShouldReturnPageFromService() throws Exception {
        when(productService.getProducts(1, 1))
                .thenReturn(new PageResult<>(List.of(product(2L, "Galaxy Cat", "29.99")), 1, 1, 3));

        mockMvc.perform(get("/api/v1/products").param("page", "1").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Galaxy Cat"))
                .andExpect(jsonPath("$.content[0].category").value("Food"));
    }

    @Test
    void getProductsShouldUseDefaultPaging() throws Exception {
        when(productService.getProducts(0, 10)).thenReturn(new PageResult<>(List.of(), 0, 10, 0));

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void getProductsShouldRejectNegativePage() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("page")));
        verifyNoInteractions(productService);
    }

    @Test
    void getProductsShouldRejectZeroSize() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));
    }

    @Test
    void getProductsShouldRejectTooLargeSize() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("size", "101"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getProductsShouldRejectNonNumericPage() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("page", "abc"))
                .andExpect(status().isBadRequest());
    }

    // ---------- GET by id ----------

    @Test
    void getProductByIdShouldReturnProduct() throws Exception {
        when(productService.getProductById(1L)).thenReturn(product(1L, "Star Cat", "19.99"));

        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Star Cat"))
                .andExpect(jsonPath("$.price").value(19.99));
    }

    @Test
    void getProductByIdShouldReturnNotFoundProblem() throws Exception {
        when(productService.getProductById(999L)).thenThrow(new ProductNotFoundException(999L));

        mockMvc.perform(get("/api/v1/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/product-not-found"))
                .andExpect(jsonPath("$.detail").value("Product with id 999 not found."))
                .andExpect(jsonPath("$.instance").value("/api/v1/products/999"));
    }

    // ---------- POST ----------

    @Test
    void createProductShouldReturnCreatedWithLocation() throws Exception {
        when(productService.createProduct(any(Product.class))).thenAnswer(invocation -> {
            Product saved = invocation.getArgument(0);
            saved.setId(42L);
            saved.setCategory(new Category(1L, "Food", null));
            return saved;
        });

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/products/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.price").value(19.99));
    }

    @Test
    void createProductShouldReturnConflictForDuplicateName() throws Exception {
        when(productService.createProduct(any(Product.class)))
                .thenThrow(new ProductAlreadyExistsException("Star Cat", "Food"));

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/product-already-exists"));
    }

    @Test
    void createProductShouldReturnUnprocessableForUnknownCategory() throws Exception {
        when(productService.createProduct(any(Product.class))).thenThrow(new CategoryNotFoundException("Food"));

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/category-not-found"));
    }

    @Test
    void createProductShouldRejectNameWithoutCosmicWord() throws Exception {
        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY.replace("Star Cat", "Dog")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("name")));
        verifyNoInteractions(productService);
    }

    @Test
    void createProductShouldRejectMissingName() throws Exception {
        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\": 19.99, \"category\": \"Food\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("cosmic word")));
    }

    @Test
    void createProductShouldRejectPriceBelowMinimum() throws Exception {
        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY.replace("19.99", "5.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("price")));
    }

    @Test
    void createProductShouldRejectMissingCategory() throws Exception {
        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Star Cat\", \"price\": 19.99}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("category")));
    }

    @Test
    void createProductShouldRejectMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\": \"abc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/malformed-request"));
    }

    // ---------- PUT ----------

    @Test
    void updateProductShouldReturnUpdatedProduct() throws Exception {
        when(productService.updateProduct(eq(1L), any(Product.class))).thenAnswer(invocation -> {
            Product updated = invocation.getArgument(1);
            updated.setId(1L);
            updated.setCategory(new Category(1L, "Food", null));
            return updated;
        });

        mockMvc.perform(put("/api/v1/products/1").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY.replace("Star Cat", "Comet Cat")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Comet Cat"));
    }

    @Test
    void updateProductShouldRejectInvalidBody() throws Exception {
        mockMvc.perform(put("/api/v1/products/1").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY.replace("19.99", "-5")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(productService);
    }

    @Test
    void updateProductShouldReturnNotFoundForMissingProduct() throws Exception {
        when(productService.updateProduct(eq(999L), any(Product.class))).thenThrow(new ProductNotFoundException(999L));

        mockMvc.perform(put("/api/v1/products/999").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE ----------

    @Test
    void deleteProductShouldAlwaysReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/products/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(productService).deleteProduct(1L);
    }
}
