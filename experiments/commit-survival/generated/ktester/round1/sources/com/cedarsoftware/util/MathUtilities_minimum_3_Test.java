package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class MathUtilities_minimum_3_Test {

    // -----------------------------------------------------------------------
    private static BigInteger NEGATIVE;

    private static BigInteger ZERO;

    private static BigInteger POSITIVE;

    private static BigInteger LARGE_POSITIVE;

    private static BigInteger LARGE_NEGATIVE;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise reusable constants once for the whole test suite
        NEGATIVE = new BigInteger("-12345678901234567890");
        ZERO = BigInteger.ZERO;
        POSITIVE = new BigInteger("12345678901234567890");
        LARGE_POSITIVE = new BigInteger("999999999999999999999999999999");
        LARGE_NEGATIVE = new BigInteger("-999999999999999999999999999999");
    }

    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(// non‑null value case
        Arguments.of("12345678901234567890", null, null), // null entry case – IllegalArgumentException
        Arguments.of(null, IllegalArgumentException.class, "Cannot passed null BigInteger entry to minimum()"));
    }

    @Test
    @DisplayName("minimum with a single non‑null value returns that value")
    void singleElementReturnsItself() {
        assertEquals(POSITIVE, MathUtilities.minimum(POSITIVE));
        assertEquals(NEGATIVE, MathUtilities.minimum(NEGATIVE));
        assertEquals(ZERO, MathUtilities.minimum(ZERO));
    }

    @Test
    @DisplayName("minimum with multiple values returns the smallest BigInteger")
    void multipleElementsFindsSmallest() {
        BigInteger result = MathUtilities.minimum(POSITIVE, NEGATIVE, ZERO);
        assertEquals(NEGATIVE, result, "Expected the most negative value to be returned");
        result = MathUtilities.minimum(LARGE_POSITIVE, POSITIVE, ZERO);
        assertEquals(ZERO, result, "Zero should be the minimum among positive numbers");
        result = MathUtilities.minimum(LARGE_NEGATIVE, NEGATIVE, ZERO);
        assertEquals(LARGE_NEGATIVE, result, "The most negative large number should be returned");
    }

    @Test
    @DisplayName("minimum throws IllegalArgumentException when a null entry is present")
    void throwsWhenNullEntryPresent() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(POSITIVE, null, NEGATIVE));
        assertTrue(ex.getMessage().contains("null BigInteger"), "Exception message should mention null entry");
    }

    @Test
    @DisplayName("minimum throws IllegalArgumentException when the sole argument is null")
    void throwsWhenOnlyArgumentIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum((BigInteger) null));
        assertTrue(ex.getMessage().contains("null BigInteger"), "Exception message should mention null entry");
    }

    @Test
    @DisplayName("minimum throws ArrayIndexOutOfBoundsException when called with no arguments")
    void throwsWhenNoArguments() {
        // The implementation accesses values[0] without checking length,
        // therefore an empty var‑args call results in an AIOOBE.
        // Explicitly pass an empty BigInteger array to avoid the overload ambiguity
        // with the BigDecimal version.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(new BigInteger[0]));
    }

    @ParameterizedTest(name = "{index}: single element ''{0}''")
    @MethodSource("singleElementProvider")
    @DisplayName("Single element scenarios (value or null) – expected outcomes")
    void singleElementScenarios(String input, Class<? extends Throwable> expectedException, String expectedMessage) {
        if (expectedException == null) {
            // non‑null value – method should return the same BigInteger
            BigInteger expected = new BigInteger(input);
            assertEquals(expected, MathUtilities.minimum(expected));
        } else {
            // expected an exception (null entry)
            Throwable ex = assertThrows(expectedException, () -> MathUtilities.minimum((BigInteger) null));
            assertTrue(ex.getMessage().contains(expectedMessage));
        }
    }

    @Test
    @DisplayName("minimum throws NullPointerException when the var‑args array reference itself is null")
    void throwsWhenArrayReferenceIsNull() {
        // Passing a null reference for the var‑args array triggers NPE at values.length
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum((BigInteger[]) null));
    }

    @Test
    @DisplayName("minimum throws NullPointerException when the first element is null")
    void throwsWhenFirstElementIsNull() {
        // First element null leads to NPE when the second element calls .min(null)
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum(null, new BigInteger("10")));
    }

    @Test
    @DisplayName("minimum throws IllegalArgumentException when a subsequent element is null")
    void throwsWhenSubsequentElementIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(new BigInteger("5"), null, new BigInteger("10")));
        assertTrue(ex.getMessage().contains("null BigInteger"), "Exception message should mention null entry");
    }
}
