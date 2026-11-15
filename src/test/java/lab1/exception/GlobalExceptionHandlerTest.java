package lab1.exception;

import lab1.controller.ProductController;
import lab1.dto.ProductDetailsDTO;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void invalidBodyShouldListFieldErrors() throws Exception {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new ProductDetailsDTO(), "productDetailsDTO");
        bindingResult.addError(new FieldError("productDetailsDTO", "price", "must not be null"));
        MethodParameter parameter = new MethodParameter(
                ProductController.class.getMethod("createProduct", ProductDetailsDTO.class), 0);

        ProblemDetail problem = handler.handleInvalidBody(new MethodArgumentNotValidException(parameter, bindingResult));

        assertEquals(HttpStatus.BAD_REQUEST.value(), problem.getStatus());
        assertEquals("Validation failed", problem.getTitle());
        assertEquals("Field 'price' must not be null", problem.getDetail());
    }

    @Test
    void productNotFoundShouldBe404WithMessageFromException() {
        ProblemDetail problem = handler.handleProductNotFound(new ProductNotFoundException(7L));

        assertEquals(404, problem.getStatus());
        assertEquals("Product with id 7 not found.", problem.getDetail());
        assertEquals("https://cosmo-cats.market/errors/product-not-found", problem.getType().toString());
    }

    @Test
    void categoryNotFoundShouldBe422() {
        ProblemDetail problem = handler.handleCategoryNotFound(new CategoryNotFoundException("Unknown"));

        assertEquals(422, problem.getStatus());
        assertEquals("Category 'Unknown' not found.", problem.getDetail());
    }

    @Test
    void duplicatesShouldBe409() {
        assertEquals(409, handler.handleProductAlreadyExists(new ProductAlreadyExistsException("Star Cat", "Food")).getStatus());
        assertEquals(409, handler.handleCategoryAlreadyExists(new CategoryAlreadyExistsException("Food")).getStatus());
    }

    @Test
    void deliveryInfoNotFoundShouldBe404() {
        ProblemDetail problem = handler.handleDeliveryInfoNotFound(new DeliveryInfoNotFoundException(5L));

        assertEquals(404, problem.getStatus());
        assertEquals("Delivery not found", problem.getTitle());
    }

    @Test
    void unexpectedErrorShouldHideInternalDetails() {
        ProblemDetail problem = handler.handleUnexpected(new IllegalStateException("db password leaked"));

        assertEquals(500, problem.getStatus());
        assertFalse(problem.getDetail().contains("password"));
    }

    @Test
    void exceptionsShouldExposeTheirContext() {
        assertEquals(7L, new ProductNotFoundException(7L).getProductId());
        assertEquals("Food", new CategoryNotFoundException("Food").getCategoryName());
        assertEquals("Food", new CategoryAlreadyExistsException("Food").getCategoryName());
        assertEquals(5L, new DeliveryInfoNotFoundException(5L).getOrderId());
        ProductAlreadyExistsException duplicate = new ProductAlreadyExistsException("Star Cat", "Food");
        assertEquals("Star Cat", duplicate.getProductName());
        assertEquals("Food", duplicate.getCategoryName());
    }
}
