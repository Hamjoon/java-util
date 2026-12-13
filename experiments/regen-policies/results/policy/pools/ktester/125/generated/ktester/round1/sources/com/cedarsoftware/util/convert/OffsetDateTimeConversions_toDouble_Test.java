package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toDouble_Test {

    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The method under test does not actually use the Converter instance,
        // but we provide a real one to respect the public API.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        sharedConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    /**
     * Supplies the valid test cases defined in the JSON description.
     */
    static Stream<Arguments> validOffsetDateTimeProvider() {
        // Helper to compute the expected double from an OffsetDateTime.
        java.util.function.Function<OffsetDateTime, Double> toDouble = odt -> odt.toInstant().getEpochSecond() + odt.toInstant().getNano() / 1_000_000_000d;
        return Stream.of(// Epoch instant with UTC offset – should convert to double 0.0
        Arguments.of("Epoch instant with UTC offset", OffsetDateTime.parse("1970-01-01T00:00:00Z"), null, toDouble.apply(OffsetDateTime.parse("1970-01-01T00:00:00Z"))), // Epoch instant with a +02:00 offset – offset is ignored after conversion to Instant
        Arguments.of("Epoch instant with +02:00 offset", OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.ofHours(2)), null, toDouble.apply(OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.ofHours(2)))), // Typical date‑time with nanoseconds
        Arguments.of("Typical datetime with nanos", OffsetDateTime.parse("2023-05-15T12:30:45.123456789Z"), null, toDouble.apply(OffsetDateTime.parse("2023-05-15T12:30:45.123456789Z"))), // Instant 1000.5 seconds after epoch with a negative offset
        Arguments.of("Instant 1000.5 seconds after epoch with -05:00 offset", OffsetDateTime.ofInstant(Instant.ofEpochSecond(1000, 500_000_000), ZoneOffset.ofHours(-5)), null, toDouble.apply(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1000, 500_000_000), ZoneOffset.ofHours(-5)))), // Future date far beyond current time (year 3000)
        Arguments.of("Future date year 3000 UTC", OffsetDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, toDouble.apply(OffsetDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC))), // Same as previous but with a non‑null Converter (should be ignored)
        Arguments.of("Future date year 3000 with non‑null Converter", OffsetDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), // anonymous concrete instance
        new Converter(new ConverterOptions() {
        }), toDouble.apply(OffsetDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC))));
    }

    /**
     * Supplies the invalid test cases defined in the JSON description.
     */
    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null source object
        Arguments.of("Null source object", null, null, NullPointerException.class), // Wrong type – plain String
        Arguments.of("String instead of OffsetDateTime", "2023-01-01", null, ClassCastException.class), // Wrong type – Instant
        Arguments.of("Instant instead of OffsetDateTime", Instant.now(), null, ClassCastException.class));
    }

    @Test
    void testToDouble_WithUtcOffset() {
        // 2023‑01‑02T03:04:05.123456789Z
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 2, 3, 4, 5, 123_456_789, ZoneOffset.UTC);
        // canonical instant
        Instant instant = odt.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        double actual = OffsetDateTimeConversions.toDouble(odt, sharedConverter);
        assertEquals(expected, actual, 1e-12, "Conversion to double should match the instant's epoch seconds with nanosecond fraction");
    }

    @Test
    void testToDouble_WithNegativeOffset() {
        // 2023‑01‑02T03:04:05.987654321-05:00
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 2, 3, 4, 5, 987_654_321, ZoneOffset.ofHours(-5));
        // instant is adjusted to UTC
        Instant instant = odt.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        double actual = OffsetDateTimeConversions.toDouble(odt, sharedConverter);
        assertEquals(expected, actual, 1e-12, "Conversion must correctly handle non‑UTC offsets");
    }

    @Test
    void testToDouble_NullInputThrowsNPE() {
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toDouble(null, sharedConverter), "Passing null should result in a NullPointerException");
    }

    /**
     * Parameterized test that checks a variety of valid {@code OffsetDateTime}
     * inputs.  The expected value is calculated from the {@link Instant}
     * representation of the supplied {@code OffsetDateTime} – exactly what the
     * production code does internally.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validOffsetDateTimeProvider")
    void testToDouble_ValidInputs(String description, OffsetDateTime from, Converter converter, double expected) {
        double actual = OffsetDateTimeConversions.toDouble(from, converter);
        assertEquals(expected, actual, 1e-12, () -> "Failed for case: " + description);
    }

    /**
     * Parameterized test for cases that must throw an exception.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputProvider")
    void testToDouble_InvalidInputs(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toDouble(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}
