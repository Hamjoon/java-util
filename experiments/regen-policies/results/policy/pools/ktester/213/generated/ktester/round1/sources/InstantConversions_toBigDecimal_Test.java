package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toBigDecimal_Test {

    /**
     * Shared {@link Converter} instance – the method does not use it, but the signature requires it.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class does not have a concrete no‑arg options class we can instantiate.
        // The conversion method ignores the Converter argument, so a mock is sufficient.
        converter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    private static Stream<Arguments> validInstantProvider() {
        return Stream.of(// epoch zero
        Arguments.of(Instant.ofEpochSecond(0, 0), null, BigDecimal.valueOf(0), "Convert the epoch Instant (0 seconds, 0 nanos) to BigDecimal 0."), // 1.5 seconds
        Arguments.of(Instant.ofEpochSecond(1, 500_000_000), null, new BigDecimal("1.5"), "Instant with 1 second and 500,000,000 nanos should become BigDecimal 1.5."), // -0.75 seconds
        Arguments.of(Instant.ofEpochSecond(-1, 250_000_000), null, new BigDecimal("-0.75"), "Negative epoch second combined with positive nanos results in -0.75."), // large positive seconds
        Arguments.of(Instant.ofEpochSecond(1_600_000_000, 0), null, BigDecimal.valueOf(1_600_000_000L), "Large positive epoch second without nanos should be represented exactly."));
    }

    private static Stream<Arguments> edgeNanosProvider() {
        return Stream.of(Arguments.of(Instant.ofEpochSecond(2, 999_999_999), null, new BigDecimal("2.999999999"), "Maximum positive nanos (999,999,999) together with a positive second should yield 2.999999999."), Arguments.of(Instant.ofEpochSecond(-2, 999_999_999), null, new BigDecimal("-1.000000001"), "Negative epoch second with maximum positive nanos results in -1.000000001."));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of(Date.from(Instant.now()), "Passing a java.util.Date (which is not an Instant) should cause a ClassCastException."), Arguments.of(Long.valueOf(123456789L), "Passing a Long value instead of an Instant should cause a ClassCastException."), Arguments.of(Boolean.TRUE, "Passing a Boolean value should trigger a ClassCastException."));
    }

    /**
     * Verify that a normal {@link Instant} is converted to a {@link BigDecimal}
     * whose value equals {@code epochSecond + nanos/1_000_000_000}.
     */
    @Test
    void toBigDecimal_givenInstant_returnsCorrectBigDecimal() {
        // Arrange
        Instant instant = Instant.ofEpochSecond(1_617_283_945L, 123_456_789);
        // Act
        BigDecimal result = InstantConversions.toBigDecimal(instant, converter);
        // Assert
        double expectedDouble = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        BigDecimal expected = BigDecimal.valueOf(expectedDouble);
        assertEquals(0, expected.compareTo(result), () -> "BigDecimal conversion did not match expected value. Expected: " + expected + ", Actual: " + result);
    }

    /**
     * Verify that passing a {@code null} source throws a {@link NullPointerException}
     * (the method casts the argument to {@link Instant} without a null‑check).
     */
    @Test
    void toBigDecimal_givenNull_throwsNullPointerException() {
        // Arrange
        Object nullSource = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> InstantConversions.toBigDecimal(nullSource, converter), "Expected NullPointerException when source is null");
    }

    /**
     * Verify that passing an object that is not an {@link Instant} results in a {@link ClassCastException}.
     */
    @Test
    void toBigDecimal_givenNonInstant_throwsClassCastException() {
        // Arrange
        Object notAnInstant = "2021-01-01T00:00:00Z";
        // Act & Assert
        assertThrows(ClassCastException.class, () -> InstantConversions.toBigDecimal(notAnInstant, converter), "Expected ClassCastException when source is not an Instant");
    }

    /* --------------------------------------------------------------
     *  Valid Instant conversion group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validInstantProvider")
    void toBigDecimal_givenValidInstant_returnsExpectedBigDecimal(Instant from, Converter conv, BigDecimal expected, String description) {
        // Act
        BigDecimal result = InstantConversions.toBigDecimal(from, conv);
        // Assert – compare using compareTo to ignore scale differences
        assertEquals(0, expected.compareTo(result), () -> description + " – expected: " + expected + ", actual: " + result);
    }

    /* --------------------------------------------------------------
     *  Edge nanos conversion group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("edgeNanosProvider")
    void toBigDecimal_givenEdgeNanos_returnsExpectedBigDecimal(Instant from, Converter conv, BigDecimal expected, String description) {
        BigDecimal result = InstantConversions.toBigDecimal(from, conv);
        assertEquals(0, expected.compareTo(result), () -> description + " – expected: " + expected + ", actual: " + result);
    }

    /* --------------------------------------------------------------
     *  Zero seconds with nanos group
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_givenZeroSecondsWithNanos_returnsFractionalBigDecimal() {
        // Arrange
        Instant instant = Instant.ofEpochSecond(0, 123_456_789);
        BigDecimal expected = new BigDecimal("0.123456789");
        // Act
        BigDecimal result = InstantConversions.toBigDecimal(instant, null);
        // Assert
        assertEquals(0, expected.compareTo(result), () -> "Zero seconds with nanos should produce a fractional BigDecimal. Expected: " + expected + ", Actual: " + result);
    }

    /* --------------------------------------------------------------
     *  Negative seconds without nanos group
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_givenNegativeSecondsWithoutNanos_returnsNegativeIntegerBigDecimal() {
        // Arrange
        Instant instant = Instant.ofEpochSecond(-5, 0);
        BigDecimal expected = BigDecimal.valueOf(-5L);
        // Act
        BigDecimal result = InstantConversions.toBigDecimal(instant, null);
        // Assert
        assertEquals(0, expected.compareTo(result), () -> "Negative seconds without nanos should be represented exactly. Expected: " + expected + ", Actual: " + result);
    }

    /* --------------------------------------------------------------
     *  Non‑null converter argument group
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_givenNonNullConverter_ignoresConverterAndReturnsCorrectValue() {
        // Arrange
        Instant instant = Instant.ofEpochSecond(3, 250_000_000);
        // method does not use it
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal expected = new BigDecimal("3.25");
        // Act
        BigDecimal result = InstantConversions.toBigDecimal(instant, mockConverter);
        // Assert
        assertEquals(0, expected.compareTo(result), () -> "Method should ignore non‑null Converter and still return correct BigDecimal. Expected: " + expected + ", Actual: " + result);
    }

    /* --------------------------------------------------------------
     *  Invalid type conversion group (String)
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_givenString_throwsClassCastException() {
        // Arrange
        Object notAnInstant = "2021-01-01T00:00:00Z";
        // Act & Assert
        assertThrows(ClassCastException.class, () -> InstantConversions.toBigDecimal(notAnInstant, null), "Passing a String instead of an Instant should cause a ClassCastException.");
    }

    /* --------------------------------------------------------------
     *  Invalid type conversion - other types group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidTypeProvider")
    void toBigDecimal_givenInvalidType_throwsClassCastException(Object from, String description) {
        assertThrows(ClassCastException.class, () -> InstantConversions.toBigDecimal(from, null), description);
    }

    /* --------------------------------------------------------------
     *  Null input handling group
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_givenNullFrom_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> InstantConversions.toBigDecimal(null, null), "A null 'from' argument should lead to a NullPointerException.");
    }
}
