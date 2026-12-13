package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// No mocks are required for this class, but the annotation is kept
@ExtendWith(MockitoExtension.class)
class MathUtilities_maximum_2_Test {

    /**
     * Provides test data for {@link #testMaximumSingleElementScenarios(BigDecimal, Class)}.
     *
     * @return a stream of arguments: the input value (or {@code null}) and the expected exception type
     *         (or {@code null} when no exception is expected).
     */
    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(// Valid single value – should return the value unchanged.
        Arguments.of(new BigDecimal("5.0"), null), // Single null – should raise IllegalArgumentException.
        Arguments.of(null, IllegalArgumentException.class));
    }

    @Test
    @DisplayName("maximum(BigDecimal) returns the only element")
    void testMaximumSingleElement() {
        BigDecimal value = new BigDecimal("123.456");
        assertEquals(value, MathUtilities.maximum(value));
    }

    @Test
    @DisplayName("maximum(BigDecimal[]) returns the greatest value among many")
    void testMaximumMultipleElements() {
        BigDecimal a = new BigDecimal("-10.5");
        BigDecimal b = new BigDecimal("0");
        BigDecimal c = new BigDecimal("42.42");
        BigDecimal d = new BigDecimal("3.14159");
        assertEquals(c, MathUtilities.maximum(a, b, c, d));
    }

    @Test
    @DisplayName("maximum works with positive, negative and zero values")
    void testMaximumMixedSignValues() {
        BigDecimal max = MathUtilities.maximum(new BigDecimal("-9999999999999999999999999999"), BigDecimal.ZERO, new BigDecimal("1"), new BigDecimal("0.000000001"));
        assertEquals(BigDecimal.ONE, max);
    }

    @Test
    @DisplayName("maximum returns the value when all arguments are equal")
    void testMaximumAllEqual() {
        BigDecimal value = new BigDecimal("7.777");
        assertEquals(value, MathUtilities.maximum(value, value, value));
    }

    @Test
    @DisplayName("maximum throws IllegalArgumentException when a null element is supplied")
    void testMaximumNullElementThrows() {
        BigDecimal notNull = new BigDecimal("5");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum(notNull, null, new BigDecimal("10")));
        assertTrue(ex.getMessage().contains("Cannot pass null BigDecimal entry"));
    }

    @Test
    @DisplayName("maximum throws IllegalArgumentException when the sole argument is null")
    void testMaximumSingleNullThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum((BigDecimal) null));
        assertTrue(ex.getMessage().contains("Cannot pass null BigDecimal entry"));
    }

    @Test
    @DisplayName("maximum throws ArrayIndexOutOfBoundsException for an empty var‑args array")
    void testMaximumEmptyArrayThrows() {
        // The method does not guard against an empty array; accessing values[0] will throw.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(new BigDecimal[] {}));
    }

    @Test
    @DisplayName("maximum correctly handles very large and very small BigDecimal values")
    void testMaximumExtremeValues() {
        // far beyond Double range
        BigDecimal veryLarge = new BigDecimal("1e1000");
        BigDecimal verySmall = new BigDecimal("-1e1000");
        BigDecimal normal = new BigDecimal("12345.6789");
        assertEquals(veryLarge, MathUtilities.maximum(verySmall, normal, veryLarge));
    }

    @ParameterizedTest(name = "{index}: single element ''{0}'' expects {1}")
    @MethodSource("singleElementProvider")
    @DisplayName("single‑element scenarios (valid and null)")
    void testMaximumSingleElementScenarios(BigDecimal input, Class<? extends Throwable> expectedException) {
        if (expectedException == null) {
            // No exception expected – the method should simply return the supplied value.
            assertEquals(input, MathUtilities.maximum(input));
        } else {
            // Exception expected – verify type and message (if applicable).
            Throwable thrown = assertThrows(expectedException, () -> MathUtilities.maximum(input));
            if (thrown instanceof IllegalArgumentException) {
                assertTrue(thrown.getMessage().contains("Cannot pass null BigDecimal entry"));
            }
        }
    }

    @Test
    @DisplayName("maximum throws NullPointerException when the var‑args array itself is null")
    void testMaximumNullArrayArgumentThrows() {
        // Passing a null reference for the var‑args parameter triggers a NPE
        // when the method attempts to read values.length.
        assertThrows(NullPointerException.class, () -> MathUtilities.maximum((BigDecimal[]) null));
    }

    @Test
    @DisplayName("maximum throws NullPointerException when the first element is null")
    void testMaximumFirstElementNullThrowsNPE() {
        // The first element is assigned to 'current' (null). The next iteration
        // calls values[1].max(current) which results in a NPE from BigDecimal.max().
        assertThrows(NullPointerException.class, () -> MathUtilities.maximum(null, new BigDecimal("2.5")));
    }

    @Test
    @DisplayName("maximum throws IllegalArgumentException when a later element is null")
    void testMaximumLaterElementNullThrowsIAE() {
        // The method detects a null entry during the loop and throws IAE with
        // the documented message.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum(new BigDecimal("1.0"), null, new BigDecimal("3.0")));
        assertTrue(ex.getMessage().contains("Cannot pass null BigDecimal entry"));
    }
}