package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toBigInteger_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * One‑billion as a {@link BigInteger} – the same factor used in the implementation.
     */
    private static final BigInteger ONE_BILLION = BigInteger.valueOf(1_000_000_000L);

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance. Use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but tidy.
        converter = null;
    }

    /**
     * Provides a stream of normal test cases extracted from the JSON spec.
     * Each argument consists of:
     *   1. The {@link Instant} to convert.
     *   2. The expected {@link BigInteger} result.
     *   3. A short description used for the display name.
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Epoch instant – should yield zero.
        Arguments.of(Instant.parse("1970-01-01T00:00:00Z"), BigInteger.ZERO, "Epoch instant (0 seconds, 0 nanoseconds) → 0"), // Exactly one second after epoch.
        Arguments.of(Instant.parse("1970-01-01T00:00:01Z"), BigInteger.valueOf(1L).multiply(ONE_BILLION), "One‑second instant → 1 000 000 000"), // Zero seconds, 123 456 789 nanoseconds.
        Arguments.of(Instant.parse("1970-01-01T00:00:00.123456789Z"), BigInteger.valueOf(123_456_789L), "123 456 789 ns instant → 123 456 789"), // Mixed seconds (123 456 789) and nanoseconds (987 654 321).
        Arguments.of(Instant.parse("1973-11-29T21:33:09.987654321Z"), BigInteger.valueOf(123_456_789L).multiply(ONE_BILLION).add(BigInteger.valueOf(987_654_321L)), "Mixed seconds/nanos → 123 456 789 987 654 321"), // One second before the epoch (negative seconds, zero nanos).
        Arguments.of(Instant.parse("1969-12-31T23:59:59Z"), BigInteger.valueOf(-1L).multiply(ONE_BILLION), "Negative‑second instant → -1 000 000 000"), // Negative seconds with positive nanosecond adjustment.
        Arguments.of(Instant.parse("1969-12-31T23:59:59.500000000Z"), BigInteger.valueOf(-1L).multiply(ONE_BILLION).add(BigInteger.valueOf(500_000_000L)), "Negative seconds + 500 000 000 ns → -500 000 000"), // Maximum representable Instant.
        Arguments.of(Instant.parse("2262-04-11T23:47:16.854775807Z"), BigInteger.valueOf(Instant.parse("2262-04-11T23:47:16.854775807Z").getEpochSecond()).multiply(ONE_BILLION).add(BigInteger.valueOf(Instant.parse("2262-04-11T23:47:16.854775807Z").getNano())), "Maximum representable Instant"));
    }

    @Test
    void toBigInteger_positiveInstant_correctResult() {
        // GIVEN
        // 10 seconds + 123,456,789 ns
        Instant instant = Instant.ofEpochSecond(10L, 123_456_789L);
        // Expected value = seconds * 1_000_000_000 + nanos
        BigInteger expected = BigInteger.valueOf(10L).multiply(ONE_BILLION).add(BigInteger.valueOf(123_456_789L));
        // WHEN
        BigInteger actual = InstantConversions.toBigInteger(instant, converter);
        // THEN
        assertEquals(expected, actual, "BigInteger conversion for a positive instant is incorrect");
    }

    @Test
    void toBigInteger_negativeInstant_correctResult() {
        // GIVEN
        // Instant representing -5 seconds and 250,000,000 nanoseconds (i.e. -4.75 seconds)
        Instant instant = Instant.ofEpochSecond(-5L, 250_000_000L);
        // Expected value = seconds * 1_000_000_000 + nanos
        BigInteger expected = BigInteger.valueOf(-5L).multiply(ONE_BILLION).add(BigInteger.valueOf(250_000_000L));
        // WHEN
        BigInteger actual = InstantConversions.toBigInteger(instant, converter);
        // THEN
        assertEquals(expected, actual, "BigInteger conversion for a negative instant is incorrect");
    }

    @Test
    void toBigInteger_epochZero_returnsZero() {
        // GIVEN
        // 1970‑01‑01T00:00:00Z
        Instant instant = Instant.EPOCH;
        // Expected: 0 seconds * 1_000_000_000 + 0 nanos = 0
        BigInteger expected = BigInteger.ZERO;
        // WHEN
        BigInteger actual = InstantConversions.toBigInteger(instant, converter);
        // THEN
        assertEquals(expected, actual, "BigInteger conversion for Instant.EPOCH should be zero");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCasesProvider")
    void toBigInteger_normalCases_correctResult(Instant instant, BigInteger expected, String _description) {
        // WHEN
        BigInteger actual = InstantConversions.toBigInteger(instant, converter);
        // THEN
        assertEquals(expected, actual, () -> "Conversion of Instant " + instant + " did not produce the expected BigInteger");
    }

    @Test
    void toBigInteger_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toBigInteger(from, converter), "Passing a null `from` argument should throw NullPointerException");
    }

    @Test
    void toBigInteger_incompatibleType_throwsClassCastException() {
        // GIVEN
        // String, not an Instant
        Object from = "2023-01-01T00:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> InstantConversions.toBigInteger(from, converter), "Providing a non‑Instant value should trigger ClassCastException");
    }
}