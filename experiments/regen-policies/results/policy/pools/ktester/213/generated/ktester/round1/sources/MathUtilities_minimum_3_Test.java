package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Array;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MathUtilities_minimum_3_Test {

    /**
     * Helper that converts an array of decimal strings to a {@code BigInteger[]}
     */
    private static BigInteger[] toBigIntegerArray(String[] strings) {
        if (strings == null) {
            return null;
        }
        BigInteger[] result = new BigInteger[strings.length];
        for (int i = 0; i < strings.length; i++) {
            result[i] = strings[i] == null ? null : new BigInteger(strings[i]);
        }
        return result;
    }

    static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of("When a single non‑null BigInteger is supplied, the method should return that value unchanged.", new String[] { "12345678901234567890" }, "12345678901234567890"), Arguments.of("Single element equal to BIG_INT_LONG_MAX should be returned unchanged.", new String[] { "9223372036854775807" }, "9223372036854775807"), Arguments.of("Single element equal to BIG_INT_LONG_MIN should be returned unchanged.", new String[] { "-9223372036854775808" }, "-9223372036854775808"));
    }

    static Stream<Arguments> multipleNormalProvider() {
        return Stream.of(Arguments.of("Standard case with several positive numbers – the smallest (5) should be returned.", new String[] { "10", "5", "20" }, "5"), Arguments.of("Mixed negative and zero values – the method should correctly identify -10 as the minimum.", new String[] { "-5", "-10", "0" }, "-10"), Arguments.of("Edge values using the class constants BIG_INT_LONG_MAX and BIG_INT_LONG_MIN – the minimum should be BIG_INT_LONG_MIN.", new String[] { "9223372036854775807", "-9223372036854775808" }, "-9223372036854775808"), Arguments.of("Array contains duplicate minimum values; method should return the minimum (5) regardless of duplicates.", new String[] { "5", "5", "10" }, "5"), Arguments.of("All elements are equal; the returned value must be that common element.", new String[] { "7", "7", "7" }, "7"), Arguments.of("Numbers far beyond the range of long; method must correctly compare arbitrary‑size BigIntegers.", new String[] { "123456789012345678901234567890", "-123456789012345678901234567890" }, "-123456789012345678901234567890"), Arguments.of("Mix of a very large positive, a negative, and zero – the smallest (-1) should be returned.", new String[] { "99999999999999999999999999999999999999", "-1", "0" }, "-1"), Arguments.of("Minimum value appears at the last position; loop must still find it.", new String[] { "20", "30", "5" }, "5"), Arguments.of("Array sorted in descending order; the algorithm should return the last element as the minimum.", new String[] { "9", "8", "7", "6" }, "6"), Arguments.of("Minimum is the first element; ensures that the initial value is correctly retained when it is already the smallest.", new String[] { "-3", "-2", "-1" }, "-3"));
    }

    static Stream<Arguments> multipleExceptionProvider() {
        return Stream.of(Arguments.of("A null entry in the middle of the array must trigger IllegalArgumentException during iteration.", new String[] { "10", null, "5" }, IllegalArgumentException.class), Arguments.of("A null entry at the end of the array must also trigger IllegalArgumentException.", new String[] { "10", "5", null }, IllegalArgumentException.class), Arguments.of("Calling minimum() with an empty var‑args array leads to an out‑of‑bounds access (values[0]); the test verifies this exceptional behaviour.", new String[] {}, ArrayIndexOutOfBoundsException.class), Arguments.of("Null as the first element should cause IllegalArgumentException before any comparison is performed.", new String[] { null, "10", "20" }, IllegalArgumentException.class), Arguments.of("All entries null – the method must fail on the first null encountered.", new String[] { null, null }, IllegalArgumentException.class), Arguments.of("When the var‑args array itself is null, the method attempts to read values.length and throws NullPointerException.", null, NullPointerException.class), Arguments.of("With more than one element, a null at index 0 is not checked before the loop; the subsequent call to values[1].min(current) where current is null triggers NullPointerException.", new String[] { null, "5", "10" }, NullPointerException.class));
    }

    @Test
    void minimum_returnsSingleElementWhenOnlyOneProvided() {
        BigInteger only = new BigInteger("12345678901234567890");
        assertEquals(only, MathUtilities.minimum(only));
    }

    @Test
    void minimum_findsSmallestAmongPositiveValues() {
        BigInteger a = new BigInteger("100");
        BigInteger b = new BigInteger("200");
        BigInteger c = new BigInteger("300");
        assertEquals(a, MathUtilities.minimum(a, b, c));
    }

    @Test
    void minimum_findsSmallestAmongNegativeValues() {
        BigInteger a = new BigInteger("-10");
        BigInteger b = new BigInteger("-20");
        BigInteger c = new BigInteger("-5");
        assertEquals(b, MathUtilities.minimum(a, b, c));
    }

    @Test
    void minimum_findsSmallestWhenValuesAreMixed() {
        BigInteger a = new BigInteger("-1000");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("500");
        BigInteger d = new BigInteger("-999");
        assertEquals(a, MathUtilities.minimum(a, b, c, d));
    }

    @Test
    void minimum_handlesArrayContainingLongMinAndMax() {
        // Use the constants defined in MathUtilities to ensure edge handling.
        BigInteger min = MathUtilities.BIG_INT_LONG_MIN;
        BigInteger max = MathUtilities.BIG_INT_LONG_MAX;
        assertEquals(min, MathUtilities.minimum(min, max));
    }

    @Test
    void minimum_throwsIllegalArgumentExceptionWhenAnyElementIsNull() {
        BigInteger a = new BigInteger("10");
        BigInteger b = null;
        BigInteger c = new BigInteger("20");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(a, b, c));
        assertTrue(ex.getMessage().contains("null BigInteger"));
    }

    @Test
    void minimum_throwsIllegalArgumentExceptionWhenSingleArgumentIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum((BigInteger) null));
        assertTrue(ex.getMessage().contains("null BigInteger"));
    }

    @Test
    void minimum_correctlyProcessesLargeNumberOfElements() {
        // Build an array with 100 elements where the minimum is at the end.
        BigInteger[] values = new BigInteger[100];
        for (int i = 0; i < 99; i++) {
            // 1 .. 99
            values[i] = BigInteger.valueOf(i + 1);
        }
        // the true minimum
        values[99] = BigInteger.valueOf(-1);
        assertEquals(BigInteger.valueOf(-1), MathUtilities.minimum(values));
    }

    /* ---------- Single element cases ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("singleElementProvider")
    void minimum_singleElementCases(String description, String[] input, String expected) {
        BigInteger[] values = toBigIntegerArray(input);
        BigInteger expectedResult = new BigInteger(expected);
        assertEquals(expectedResult, MathUtilities.minimum(values), description);
    }

    /* ---------- Single element null (IllegalArgumentException) ---------- */
    @Test
    void minimum_singleElementNull_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum((BigInteger) null));
        assertTrue(ex.getMessage().contains("null BigInteger"));
    }

    /* ---------- Multiple element normal cases ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("multipleNormalProvider")
    void minimum_multipleNormalCases(String description, String[] input, String expected) {
        BigInteger[] values = toBigIntegerArray(input);
        BigInteger expectedResult = new BigInteger(expected);
        assertEquals(expectedResult, MathUtilities.minimum(values), description);
    }

    /* ---------- Multiple element exception cases ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("multipleExceptionProvider")
    void minimum_multipleExceptionCases(String description, String[] input, Class<? extends Throwable> expectedException) {
        if (input == null) {
            // The var‑args array itself is null.
            assertThrows(expectedException, () -> MathUtilities.minimum((BigInteger[]) null), description);
        } else {
            BigInteger[] values = toBigIntegerArray(input);
            assertThrows(expectedException, () -> MathUtilities.minimum(values), description);
        }
    }

    /* ---------- Input immutability ---------- */
    @Test
    void minimum_inputArrayIsNotModified() {
        // Arrange – a mutable array that we will inspect after the call.
        String[] raw = { "10", "5", "20" };
        BigInteger[] values = toBigIntegerArray(raw);
        // keep a copy for later comparison
        BigInteger[] cloneBefore = values.clone();
        // Act
        BigInteger result = MathUtilities.minimum(values);
        // Assert – result is correct and the original array has not been altered.
        assertEquals(new BigInteger("5"), result, "Returned minimum should be 5");
        assertArrayEquals(cloneBefore, values, "Original array must remain unchanged after the call");
    }
}