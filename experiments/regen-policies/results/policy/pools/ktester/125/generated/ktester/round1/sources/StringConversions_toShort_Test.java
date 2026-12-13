package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class StringConversions_toShort_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter is required as a parameter for the method under test.
        // It does not influence the logic of toShort, but a real instance is
        // safer than a null reference.
        // ConverterOptions is abstract, so we create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    /**
     * Provides a stream of arguments for {@link #toShort_VariousScenarios(Object, Short, Class, String)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the {@code from} value supplied to {@code toShort}</li>
     *   <li>the expected {@link Short} result (null when an exception is expected)</li>
     *   <li>the expected exception type (null when a value is expected)</li>
     *   <li>a short description used as the display name of the test case</li>
     * </ul>
     */
    private static Stream<Arguments> provideToShortCases() {
        return Stream.of(// Empty string → 0
        Arguments.of("", (short) 0, null, "Empty string should be treated as missing value and return short 0"), // Valid short literal
        Arguments.of("123", (short) 123, null, "A valid short literal within the range parses successfully via Short.valueOf"), // Value larger than Short.MAX_VALUE
        Arguments.of("40000", null, IllegalArgumentException.class, "Number exceeds Short.MAX_VALUE; conversion fails and IllegalArgumentException is thrown"), // Non‑numeric string
        Arguments.of("abc", null, IllegalArgumentException.class, "Non‑numeric string cannot be parsed as a short; IllegalArgumentException is thrown"), // Edge case: maximum short value
        Arguments.of("32767", Short.MAX_VALUE, null, "Maximum short value parses correctly via Short.valueOf"), // Edge case: minimum short value
        Arguments.of("-32768", Short.MIN_VALUE, null, "Minimum short value parses correctly via Short.valueOf"), // Non‑String input (Integer) → ClassCastException
        Arguments.of(123, null, ClassCastException.class, "Passing a non‑String object causes a ClassCastException"), // Whitespace‑only string – not considered empty by the implementation
        Arguments.of("   ", null, IllegalArgumentException.class, "String containing only whitespace triggers IllegalArgumentException"), // Decimal numeric string – not a valid short
        Arguments.of("12.34", null, IllegalArgumentException.class, "Decimal numeric strings cannot be parsed as a short; IllegalArgumentException is thrown"), // Negative number outside the short range
        Arguments.of("-40000", null, IllegalArgumentException.class, "Negative number outside Short.MIN_VALUE triggers IllegalArgumentException"));
    }

    @Test
    void toShort_EmptyString_ReturnsZero() {
        // GIVEN
        String source = "";
        // WHEN
        Short result = StringConversions.toShort(source, converter);
        // THEN
        assertEquals((short) 0, result);
    }

    @Test
    void toShort_ValidShortString_ReturnsParsedValue() {
        // GIVEN
        String source = "123";
        // WHEN
        Short result = StringConversions.toShort(source, converter);
        // THEN
        assertEquals((short) 123, result);
    }

    @Test
    void toShort_NumberOutsideShortRange_ThrowsIllegalArgumentException() {
        // GIVEN
        // greater than Short.MAX_VALUE (32767)
        String source = "40000";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toShort(source, converter));
        // Verify that the message mentions the short bounds
        assertTrue(ex.getMessage().contains("Short.MIN_VALUE"));
        assertTrue(ex.getMessage().contains("Short.MAX_VALUE"));
    }

    @Test
    void toShort_NonNumericString_ThrowsIllegalArgumentException() {
        // GIVEN
        String source = "not-a-number";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toShort(source, converter));
        // The cause should be the original parsing exception
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideToShortCases")
    void toShort_VariousScenarios(Object from, Short expectedValue, Class<? extends Throwable> expectedException, String description) {
        // The method does not use the Converter, so we pass null as per the original test data.
        if (expectedException != null) {
            // Verify that the expected exception (and, for IllegalArgumentException, the message) is thrown.
            Throwable thrown = assertThrows(expectedException, () -> StringConversions.toShort(from, null), description);
            if (expectedException == IllegalArgumentException.class) {
                // Ensure the message mentions the short bounds – this mirrors the original test.
                assertTrue(thrown.getMessage().contains("Short.MIN_VALUE"));
                assertTrue(thrown.getMessage().contains("Short.MAX_VALUE"));
            }
        } else {
            // Normal successful conversion – compare the returned Short with the expected value.
            Short result = StringConversions.toShort(from, null);
            assertEquals(expectedValue, result, () -> "Expected short value " + expectedValue + " but got " + result);
        }
    }
}
