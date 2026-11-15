package lab1.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CosmicWordValidatorTest {

    private final CosmicWordValidator validator = new CosmicWordValidator();

    @Test
    void shouldAcceptNamesWithCosmicWordInAnyCase() {
        assertTrue(validator.isValid("Star Tuna", null));
        assertTrue(validator.isValid("GALAXY milk", null));
        assertTrue(validator.isValid("comet ball", null));
    }

    @Test
    void shouldRejectNamesWithoutCosmicWord() {
        assertFalse(validator.isValid("Dog Food", null));
    }

    @Test
    void shouldRejectNullAndBlankWithoutRelyingOnOtherAnnotations() {
        assertFalse(validator.isValid(null, null));
        assertFalse(validator.isValid("   ", null));
    }
}
