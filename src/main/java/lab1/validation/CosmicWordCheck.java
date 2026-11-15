package lab1.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The value must contain at least one cosmic word: "star", "galaxy" or "comet" (case-insensitive).
 * {@code null} and blank values are invalid, so the constraint does not depend on other annotations.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CosmicWordValidator.class)
public @interface CosmicWordCheck {

    String message() default "must contain a cosmic word (star, galaxy or comet)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
