package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MathUtilities_minimum_2_Test {

    /**
     * Converts an array of string literals (or null) to a BigDecimal array.
     */
    private static BigDecimal[] toBigDecimalArray(String[] strings) {
        if (strings == null) {
            // intentional null to test NPE on the array itself
            return null;
        }
        BigDecimal[] arr = new BigDecimal[strings.length];
        for (int i = 0; i < strings.length; i++) {
            arr[i] = strings[i] == null ? null : new BigDecimal(strings[i]);
        }
        return arr;
    }

    /**
     * Provides all valid (non‑exception) test cases.
     */
    private static Stream<Arguments> provideValidScenarios() {
        return Stream.of(// Single element - valid
        arguments("Single element - valid", new String[] { "123.456" }, "123.456"), // Multiple elements - first is minimum
        arguments("Multiple elements - no nulls, first is minimum", new String[] { "10.0", "20.5", "30.75" }, "10.0"), // Multiple elements - middle is minimum
        arguments("Multiple elements - no nulls, middle is minimum", new String[] { "100.0", "-5.5", "0.0", "50" }, "-5.5"), // Multiple elements - last is minimum
        arguments("Multiple elements - no nulls, last is minimum", new String[] { "9.99", "8.88", "7.77", "6.66" }, "6.66"), // Multiple elements - different scales
        arguments("Multiple elements - different scales", new String[] { "1.0", "1.00", "0.9999" }, "0.9999"), // Single element - negative zero
        arguments("Single element - negative zero", new String[] { "-0.0" }, "-0.0"), // Two elements - equal values different scales
        // Expected to return the last argument because BigDecimal.min returns 'this' when equal.
        arguments("Two elements - equal values different scales", new String[] { "2.0", "2.00", "2.000" }, "2.000"), // Two elements - both negative, second smaller
        arguments("Two elements - both negative, second smaller", new String[] { "-3.5", "-7.2" }, "-7.2"), // Two elements - zero and negative zero
        arguments("Two elements - zero and negative zero", new String[] { "0.0", "-0.0" }, "-0.0"), // Multiple elements - includes double extremes
        arguments("Multiple elements - includes double extremes", new String[] { "-1.7976931348623157E308", "1.7976931348623157E308", "0", "12345.6789" }, "-1.7976931348623157E308"), // Multiple elements - all equal values same scale
        arguments("Multiple elements - all equal values same scale", new String[] { "5.5", "5.5", "5.5" }, "5.5"), // Multiple elements - larger random set
        arguments("Multiple elements - larger random set", new String[] { "9", "3", "7", "1", "4", "6", "2", "8", "5", "0" }, "0"));
    }

    /**
     * Provides all scenarios that should result in an exception.
     */
    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(// Single element - null
        arguments("Single element - null", new String[] { null }, IllegalArgumentException.class, "Cannot passed null BigDecimal entry to minimum()"), // Multiple elements - contains null
        arguments("Multiple elements - contains null", new String[] { "5", null, "10" }, IllegalArgumentException.class, "Cannot passed null BigDecimal entry to minimum()"), // Empty array
        arguments("Empty array", new String[] {}, ArrayIndexOutOfBoundsException.class, null), // First element null - multi-element (causes NPE on .min)
        arguments("First element null - multi-element", new String[] { null, "1.23" }, NullPointerException.class, null), // Null array argument
        arguments("Null array argument", null, NullPointerException.class, null));
    }

    @Test
    void minimum_singleNonNull_returnsSameValue() {
        // given
        BigDecimal value = new BigDecimal("123.45");
        // when
        BigDecimal result = MathUtilities.minimum(value);
        // then
        assertEquals(value, result, "Minimum of a single non‑null value should be the value itself");
    }

    @Test
    void minimum_singleNull_throwsIllegalArgumentException() {
        // given
        BigDecimal nullValue = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(nullValue));
        assertEquals("Cannot passed null BigDecimal entry to minimum()", ex.getMessage());
    }

    @Test
    void minimum_multipleValues_returnsSmallest() {
        // given
        BigDecimal v1 = new BigDecimal("10.00");
        BigDecimal v2 = new BigDecimal("-5.5");
        BigDecimal v3 = new BigDecimal("3.14159");
        // duplicate to ensure equality handling
        BigDecimal v4 = new BigDecimal("-5.5");
        // when
        BigDecimal result = MathUtilities.minimum(v1, v2, v3, v4);
        // then
        assertEquals(v2, result, "Minimum should be the smallest value among the inputs");
    }

    @Test
    void minimum_containsNull_throwsIllegalArgumentException() {
        // given
        BigDecimal v1 = new BigDecimal("1");
        BigDecimal v2 = null;
        BigDecimal v3 = new BigDecimal("2");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(v1, v2, v3));
        assertEquals("Cannot passed null BigDecimal entry to minimum()", ex.getMessage());
    }

    /**
     * Valid (non‑exception) scenarios taken from the JSON test matrix.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideValidScenarios")
    void minimum_validScenarios(String description, String[] inputStrings, String expectedString) {
        // Convert the string representations (including possible nulls) to a BigDecimal[]
        BigDecimal[] values = toBigDecimalArray(inputStrings);
        // Execute the method under test
        BigDecimal result = MathUtilities.minimum(values);
        // Expected result as BigDecimal (preserves scale)
        BigDecimal expected = new BigDecimal(expectedString);
        assertEquals(expected, result, description);
    }

    /**
     * Scenarios that are expected to throw an exception.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideExceptionScenarios")
    void minimum_exceptionScenarios(String description, String[] inputStrings, Class<? extends Throwable> expectedException, String expectedMessage) {
        BigDecimal[] values = toBigDecimalArray(inputStrings);
        Throwable thrown = assertThrows(expectedException, () -> MathUtilities.minimum(values), description);
        // If a specific message is defined, verify it
        if (expectedMessage != null) {
            assertEquals(expectedMessage, thrown.getMessage(), description);
        }
    }
}
