package com.cedarsoftware.util.convert;

import java.time.Instant;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class InstantConversions_toDouble_Test {

    /**
     * Shared {@link Converter} instance – the conversion logic does not use it
     *  directly, but the method signature requires it.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter works fine for this test; no special options are required.
        // Use the constructor that accepts a {@link ConverterOptions} instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    /**
     * Supplies all valid conversion scenarios taken from the JSON test data.
     */
    static Stream<Arguments> validInstantProvider() {
        return Stream.of(// Unix epoch
        Arguments.of("Instant at the Unix epoch (0 s, 0 ns)", Instant.ofEpochSecond(0, 0), null, 0.0), // Simple positive fraction
        Arguments.of("Instant with 1 s and 500 000 000 ns (1.5 s)", Instant.ofEpochSecond(1, 500_000_000L), null, 1.5), // Negative epoch second with positive nanos → –0.5 s
        Arguments.of("Instant representing –0.5 seconds", Instant.ofEpochSecond(-1, 500_000_000L), null, -0.5), // Largest possible Instant (Long.MAX_VALUE seconds + 999 999 999 ns)
        Arguments.of("Instant.MAX (largest possible Instant)", Instant.ofEpochSecond(Long.MAX_VALUE, 999_999_999L), null, 9.223372036854776E18), // Smallest possible Instant (Long.MIN_VALUE seconds)
        Arguments.of("Instant.MIN (smallest possible Instant)", Instant.ofEpochSecond(Long.MIN_VALUE, 0), null, -9.223372036854776E18), // Zero epoch with maximum nanos (just under 1 s)
        Arguments.of("Zero epoch with maximum nanos", Instant.ofEpochSecond(0, 999_999_999L), null, 0.999999999), // Negative epoch –1 with max nanos → tiny negative fraction
        Arguments.of("Negative epoch –1 with max nanos", Instant.ofEpochSecond(-1, 999_999_999L), null, -1.0E-9), // Maximum long epoch without nanos
        Arguments.of("Maximum long epoch without nanos", Instant.ofEpochSecond(Long.MAX_VALUE, 0), null, 9.223372036854776E18), // Minimum long epoch with a single nanosecond (beyond double precision)
        Arguments.of("Minimum long epoch with a single nanosecond", Instant.ofEpochSecond(Long.MIN_VALUE, 1), null, -9.223372036854776E18), // One nanosecond after epoch (smallest positive fraction)
        Arguments.of("One nanosecond after epoch", Instant.ofEpochSecond(0, 1), null, 1.0E-9), // Converter argument is ignored – using a mocked instance
        Arguments.of("Converter argument is ignored (mocked converter)", Instant.ofEpochSecond(2, 0), mock(Converter.class), 2.0));
    }

    /**
     * Supplies all error‑handling scenarios taken from the JSON test data.
     */
    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("Null 'from' argument should cause NullPointerException", null, null, NullPointerException.class), Arguments.of("Non‑Instant source should cause ClassCastException", "2020-01-01T00:00:00Z", null, ClassCastException.class));
    }

    @Test
    void toDouble_withPositiveInstant_returnsCorrectDouble() {
        // Instant representing 1 second + 500,000,000 nanoseconds = 1.5 seconds
        Instant instant = Instant.ofEpochSecond(1, 500_000_000L);
        double result = InstantConversions.toDouble(instant, converter);
        assertEquals(1.5, result, 1e-12, "Conversion of 1.5‑second instant should be 1.5");
    }

    @Test
    void toDouble_withZeroInstant_returnsZero() {
        Instant instant = Instant.ofEpochSecond(0, 0);
        double result = InstantConversions.toDouble(instant, converter);
        assertEquals(0.0, result, 0.0, "Zero instant must convert to 0.0");
    }

    @Test
    void toDouble_withNegativeInstant_returnsNegativeDouble() {
        // Instant representing -2 seconds and -250,000,000 nanoseconds = -2.25 seconds
        // Note: Instant normalises the nanoseconds, so we create it via negative epoch seconds.
        // -3 + 0.75 = -2.25
        Instant instant = Instant.ofEpochSecond(-3, 750_000_000L);
        double result = InstantConversions.toDouble(instant, converter);
        assertEquals(-2.25, result, 1e-12, "Negative instant should convert to -2.25");
    }

    @Test
    void toDouble_withOnlyNanos_returnsFractionalSeconds() {
        // 0 seconds + 250,000,000 nanoseconds = 0.25 seconds
        Instant instant = Instant.ofEpochSecond(0, 250_000_000L);
        double result = InstantConversions.toDouble(instant, converter);
        assertEquals(0.25, result, 1e-12, "Instant with only nanos should convert to 0.25");
    }

    @Test
    void toDouble_withInvalidSource_throwsClassCastException() {
        Object notAnInstant = "2023-01-01T00:00:00Z";
        assertThrows(ClassCastException.class, () -> InstantConversions.toDouble(notAnInstant, converter), "Passing a non‑Instant should result in ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Valid Instant → double conversions (parameterised)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validInstantProvider")
    @DisplayName("Valid Instant conversions")
    void toDouble_validInstants(String description, Instant instant, Converter suppliedConverter, double expected) {
        // The method ignores the converter argument, but we still pass it
        // to verify that the behaviour is unchanged.
        double result = InstantConversions.toDouble(instant, suppliedConverter);
        assertEquals(expected, result, 1e-12, description);
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – expected exceptions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputProvider")
    @DisplayName("Invalid inputs and error handling")
    void toDouble_invalidInputs(String description, Object from, Converter suppliedConverter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> InstantConversions.toDouble(from, suppliedConverter), description);
    }

    /* --------------------------------------------------------------
     *  Additional explicit tests (non‑parameterised) for clarity
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Conversion of an instant with only nanos (0 s + 250 000 000 ns)")
    void toDouble_onlyNanos_returnsFractionalSeconds() {
        Instant instant = Instant.ofEpochSecond(0, 250_000_000L);
        double result = InstantConversions.toDouble(instant, converter);
        assertEquals(0.25, result, 1e-12, "Instant with only nanos should convert to 0.25");
    }

    @Test
    @DisplayName("Negative instant with mixed seconds/nanos")
    void toDouble_negativeInstantMixed_returnsNegativeDouble() {
        // -3 seconds + 750 000 000 ns = -2.25 s (Instant normalises the sign)
        Instant instant = Instant.ofEpochSecond(-3, 750_000_000L);
        double result = InstantConversions.toDouble(instant, converter);
        assertEquals(-2.25, result, 1e-12, "Negative instant should convert to -2.25");
    }
}