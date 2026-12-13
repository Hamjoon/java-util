package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toDouble_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter can be instantiated with its default configuration.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> provideValidInstants() {
        return Stream.of(// Epoch instant – already covered by an explicit test, kept for completeness.
        arguments(Instant.EPOCH, 0.0, "Convert the epoch instant (1970‑01‑01T00:00:00Z) to double – should be exactly 0.0.", false), // Positive whole‑second instant.
        arguments(Instant.ofEpochSecond(12_345), 12_345.0, "Positive whole‑second instant; no nanoseconds – result is the same integer as double.", false), // Positive seconds with half‑second nanoseconds.
        arguments(Instant.ofEpochSecond(12_345, 500_000_000), 12_345.5, "Positive seconds with exactly half a second (500 000 000 ns) – fractional part .5.", false), // Negative whole‑second instant.
        arguments(Instant.ofEpochSecond(-12_345), -12_345.0, "Negative whole‑second instant; no nanoseconds – double should be the same negative integer.", false), // Negative seconds with a positive nanosecond adjustment.
        arguments(Instant.ofEpochSecond(-12_345, 250_000_000), -12_344.75, "Negative seconds with a positive nanosecond adjustment; -12345 s + 0.25 s = -12344.75.", false), // Zero seconds with the maximum nanosecond fraction.
        arguments(Instant.ofEpochSecond(0, 999_999_999), 0.999_999_999, "Zero seconds with the maximum nanosecond fraction – double reflects 0.999999999.", false), // Positive second with a negative nanosecond adjustment.
        arguments(Instant.ofEpochSecond(1, -1), 0.999_999_999, "Positive second with a negative nanosecond adjustment; results in 0 s + 999 999 999 ns.", false), // Instant.MAX – conversion loses some nanosecond precision.
        arguments(Instant.MAX, 3.15568898644032e+16, "Conversion of the maximum representable Instant; double loses some nanosecond precision but should equal the seconds part as a double.", false), // Valid conversion when the Converter argument is null.
        arguments(Instant.ofEpochSecond(42), 42.0, "Even when the Converter argument is null, the method should still correctly convert the Instant.", true));
    }

    private static Stream<Arguments> provideInvalidInputs() {
        return Stream.of(// Null source object – the cast to Instant triggers NPE.
        arguments(null, NullPointerException.class, "Passing a null source object should raise NPE because the method casts without a null‑check."), // Incompatible type – cast to Instant fails.
        arguments("not an instant", ClassCastException.class, "Providing an object of an incompatible type (String) must cause a ClassCastException on the cast to Instant."));
    }

    @Test
    void toDouble_EpochInstant_ReturnsZero() {
        // given
        Instant instant = Instant.EPOCH;
        // when
        double result = InstantConversions.toDouble(instant, converter);
        // then
        assertEquals(0.0, result, 0.0, "Epoch instant should convert to 0.0");
    }

    @Test
    void toDouble_WithNanoseconds_ReturnsCorrectFraction() {
        // given
        // 12 345.5 seconds
        Instant instant = Instant.ofEpochSecond(12_345L, 500_000_000L);
        // when
        double result = InstantConversions.toDouble(instant, converter);
        // then
        assertEquals(12_345.5, result, 1e-12, "Instant with nanos should produce correct fractional double");
    }

    @Test
    void toDouble_NegativeInstant_ReturnsNegativeFraction() {
        // given
        // Instant.ofEpochSecond(-1, 500_000_000) represents -0.5 seconds from the epoch
        Instant instant = Instant.ofEpochSecond(-1L, 500_000_000L);
        // when
        double result = InstantConversions.toDouble(instant, converter);
        // then
        assertEquals(-0.5, result, 1e-12, "Negative instant with nanos should produce negative fractional double");
    }

    @Test
    void toDouble_NonInstantInput_ThrowsClassCastException() {
        // given
        Object notAnInstant = "2020-01-01T00:00:00Z";
        // when / then
        assertThrows(ClassCastException.class, () -> InstantConversions.toDouble(notAnInstant, converter), "Passing a non‑Instant should result in ClassCastException");
    }

    /**
     * Valid Instant → double conversions.
     *
     * The fourth argument indicates whether the {@code Converter}
     * argument should be {@code null} (the method does not use it).
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideValidInstants")
    void testToDouble_ValidInstants(Instant instant, double expected, String description, boolean nullConverter) {
        Converter conv = nullConverter ? null : converter;
        double result = InstantConversions.toDouble(instant, conv);
        // Use a tolerance that is either absolute 1e‑12 or relative 1e‑12,
        // whichever is larger, to accommodate very large values (e.g. Instant.MAX).
        double delta = Math.max(1e-12, Math.abs(expected) * 1e-12);
        assertEquals(expected, result, delta, description);
    }

    /**
     * Invalid inputs that should trigger exceptions.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideInvalidInputs")
    void testToDouble_InvalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> InstantConversions.toDouble(from, converter), description);
    }
}