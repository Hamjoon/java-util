package com.cedarsoftware.util;

import java.math.BigInteger;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MathUtilities_maximum_3_Test {

    /**
     * Successful scenarios – each entry provides input strings, expected
     *  result and a readable description.
     */
    private static Stream<Arguments> provideMaximumSuccessCases() {
        return // Single element – valid
        Stream.// Single element – valid
        of(// Multiple elements – all positive
        Arguments.of(new String[] { "5" }, "5", "Single element - valid"), // Multiple elements – mix positive and negative
        Arguments.of(new String[] { "1", "2", "3", "10", "5" }, "10", "Multiple elements - all positive"), // Multiple elements – all negative
        Arguments.of(new String[] { "-10", "5", "-3", "2" }, "5", "Multiple elements - mix positive and negative"), // Include Long.MAX_VALUE
        Arguments.of(new String[] { "-20", "-5", "-15" }, "-5", "Multiple elements - all negative"), // Include Long.MIN_VALUE (but a larger negative exists)
        Arguments.of(new String[] { "9223372036854775807", "100" }, "9223372036854775807", "Multiple elements - include Long.MAX_VALUE"), // Duplicate max values
        Arguments.of(new String[] { "-9223372036854775808", "-100" }, "-100", "Multiple elements - include Long.MIN_VALUE"), Arguments.of(new String[] { "7", "7", "3" }, "7", "Multiple elements - duplicate max values"));
    }

    /**
     * Exception scenarios – each entry provides input strings (or null for the
     *  whole array), the expected exception class and a description.
     */
    private static Stream<Arguments> provideMaximumExceptionCases() {
        return // Single element – null
        Stream.// Single element – null
        of(// Null element at index >0
        Arguments.of(new String[] { null }, IllegalArgumentException.class, "Single element - null"), // Null as first element with multiple length
        Arguments.of(new String[] { "5", null, "10" }, IllegalArgumentException.class, "Null element at index >0"), // Empty array
        Arguments.of(new String[] { null, "5" }, NullPointerException.class, "Null as first element with multiple length"), // Null array argument (the var‑args reference itself is null)
        Arguments.of(new String[] {}, ArrayIndexOutOfBoundsException.class, "Empty array"), Arguments.of(null, NullPointerException.class, "Null array argument"));
    }

    @Test
    void maximum_singleElement_returnsThatElement() {
        BigInteger value = new BigInteger("12345678901234567890");
        assertEquals(value, MathUtilities.maximum(value));
    }

    @Test
    void maximum_multipleElements_returnsGreatest() {
        BigInteger a = new BigInteger("-99999999999999999999");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("99999999999999999999");
        assertEquals(c, MathUtilities.maximum(a, b, c));
    }

    @Test
    void maximum_mixedSignElements_returnsGreatestPositive() {
        BigInteger max = new BigInteger("42");
        BigInteger min = new BigInteger("-42");
        BigInteger zero = BigInteger.ZERO;
        assertEquals(max, MathUtilities.maximum(min, zero, max));
    }

    @Test
    void maximum_allEqualElements_returnsThatValue() {
        BigInteger repeated = new BigInteger("77777777777777777777");
        assertEquals(repeated, MathUtilities.maximum(repeated, repeated, repeated));
    }

    @Test
    void maximum_nullSingleElement_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum((BigInteger) null));
        assertTrue(ex.getMessage().contains("null BigInteger"));
    }

    @Test
    void maximum_nullInArray_throwsIllegalArgumentException() {
        BigInteger good = new BigInteger("1");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum(good, null, good));
        assertTrue(ex.getMessage().contains("null BigInteger"));
    }

    @Test
    void maximum_emptyArray_throwsArrayIndexOutOfBoundsException() {
        // The implementation accesses values[0] without a guard, so an empty var‑args call
        // results in an ArrayIndexOutOfBoundsException.
        // Explicitly pass an empty BigInteger array to avoid ambiguous overload resolution.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(new BigInteger[0]));
    }

    /**
     * Successful maximum calculations – the method should return the
     * greatest BigInteger from the supplied array.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideMaximumSuccessCases")
    void maximum_successful(String[] inputStrings, String expectedString, String description) {
        // Convert the array of decimal strings to BigInteger[]
        BigInteger[] values = Arrays.stream(inputStrings).map(BigInteger::new).toArray(BigInteger[]::new);
        BigInteger expected = new BigInteger(expectedString);
        assertEquals(expected, MathUtilities.maximum(values), description);
    }

    /**
     * Cases that are expected to throw an exception (including the type of
     * exception).  The test verifies both the exception class and that the
     * method does not return a value.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideMaximumExceptionCases")
    void maximum_exceptions(String[] inputStrings, Class<? extends Throwable> expectedException, String description) {
        // When the whole var‑args array itself is null we must call the method
        // with an explicit cast to avoid compilation ambiguity.
        if (inputStrings == null) {
            assertThrows(expectedException, () -> MathUtilities.maximum((BigInteger[]) null), description);
            return;
        }
        // Normal conversion of non‑null string elements (null entries stay null)
        BigInteger[] values = new BigInteger[inputStrings.length];
        for (int i = 0; i < inputStrings.length; i++) {
            values[i] = inputStrings[i] == null ? null : new BigInteger(inputStrings[i]);
        }
        assertThrows(expectedException, () -> MathUtilities.maximum(values), description);
    }
}
