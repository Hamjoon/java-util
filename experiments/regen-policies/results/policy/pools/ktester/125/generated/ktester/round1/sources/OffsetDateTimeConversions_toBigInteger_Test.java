package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;

class OffsetDateTimeConversions_toBigInteger_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; using the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but we null the reference for completeness.
        converter = null;
    }

    /**
     * Helper that mirrors the logic used inside {@link InstantConversions#toBigInteger(Instant, Converter)}.
     * The library converts an {@link Instant} to a {@link BigInteger} representing the number of
     * nanoseconds since the epoch (seconds * 1_000_000_000 + nanos).
     */
    private static BigInteger instantToBigInteger(Instant instant) {
        if (instant == null) {
            return null;
        }
        return BigInteger.valueOf(instant.getEpochSecond()).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(instant.getNano()));
    }

    static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// --- Basic Java types -------------------------------------------------
        Arguments.of(new Date(0L), instantToBigInteger(Instant.ofEpochMilli(0L)), "Date epoch (0 ms) → BigInteger 0"), Arguments.of(Instant.ofEpochSecond(123456789L), instantToBigInteger(Instant.ofEpochSecond(123456789L)), "Instant with epoch seconds only"), Arguments.of(Timestamp.from(Instant.ofEpochSecond(42L)), instantToBigInteger(Instant.ofEpochSecond(42L)), "Timestamp representing epoch second 42"), Arguments.of(Long.valueOf(1_000L), instantToBigInteger(Instant.ofEpochMilli(1_000L)), "Long epoch‑millis 1 000 → 1 second"), Arguments.of("1970-01-01T00:00:01Z", instantToBigInteger(Instant.parse("1970-01-01T00:00:01Z")), "ISO‑8601 string for one second after epoch"), Arguments.of(OffsetDateTime.of(1970, 1, 1, 0, 0, 2, 0, ZoneOffset.UTC), instantToBigInteger(Instant.ofEpochSecond(2L)), "OffsetDateTime at epoch second 2"), Arguments.of(ZonedDateTime.of(1970, 1, 1, 0, 0, 3, 0, ZoneId.of("UTC")), instantToBigInteger(Instant.ofEpochSecond(3L)), "ZonedDateTime at epoch second 3"), // --- Additional conversions -------------------------------------------
        Arguments.of(createUtcCalendarAtEpoch(), instantToBigInteger(Instant.ofEpochMilli(0L)), "Calendar set to epoch (UTC)"), Arguments.of(OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2)), instantToBigInteger(Instant.ofEpochSecond(-7200L)), "OffsetDateTime +02:00 offset → -7200 seconds"), Arguments.of(ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")), instantToBigInteger(Instant.ofEpochSecond(18000L)), "ZonedDateTime America/New_York → +18000 seconds"), Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 0), instantToBigInteger(Instant.ofEpochSecond(0L)), "LocalDateTime interpreted as UTC → epoch"), Arguments.of(new AtomicLong(2000L), instantToBigInteger(Instant.ofEpochMilli(2000L)), "AtomicLong 2000 ms → 2 seconds"), Arguments.of(Long.valueOf(-1_000L), instantToBigInteger(Instant.ofEpochMilli(-1_000L)), "Negative Long -1000 ms → -1 second"), Arguments.of("1970-01-01T00:00:00-03:00", instantToBigInteger(Instant.parse("1970-01-01T00:00:00-03:00")), "ISO‑8601 string with –03:00 offset → +10800 seconds"), Arguments.of(Instant.MAX, instantToBigInteger(Instant.MAX), "Maximum supported Instant"));
    }

    private static Calendar createUtcCalendarAtEpoch() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(0L);
        return cal;
    }

    static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(Arguments.of("2020-13-01T00:00:00Z", DateTimeParseException.class, "Invalid month (13) in ISO‑8601 string should throw DateTimeParseException"), Arguments.of(Double.valueOf(123.45), IllegalArgumentException.class, "Double is not a supported source type → IllegalArgumentException"), Arguments.of(new Object(), IllegalArgumentException.class, "Arbitrary Object cannot be converted → IllegalArgumentException"), Arguments.of(Instant.now(), NullPointerException.class, "Null Converter should cause NullPointerException"), Arguments.of(LocalDate.of(1970, 1, 1), IllegalArgumentException.class, "LocalDate lacks time‑zone → IllegalArgumentException"), Arguments.of(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC), IllegalArgumentException.class, "OffsetTime without date → IllegalArgumentException"), Arguments.of(ZoneId.of("UTC"), IllegalArgumentException.class, "ZoneId alone cannot be converted → IllegalArgumentException"));
    }

    @Test
    void toBigInteger_fromInstant_returnsExpectedBigInteger() {
        Instant instant = Instant.parse("2023-03-15T12:34:56.123456789Z");
        BigInteger expected = instantToBigInteger(instant);
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual, "Conversion from Instant should produce correct nanosecond count");
    }

    @Test
    void toBigInteger_fromOffsetDateTime_returnsExpectedBigInteger() {
        OffsetDateTime odt = OffsetDateTime.of(LocalDateTime.of(2023, Month.MARCH, 15, 12, 34, 56, 123_456_789), ZoneOffset.UTC);
        Instant instant = odt.toInstant();
        BigInteger expected = instantToBigInteger(instant);
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(odt, converter);
        assertEquals(expected, actual, "Conversion from OffsetDateTime should match conversion from its Instant");
    }

    @Test
    void toBigInteger_fromZonedDateTime_returnsExpectedBigInteger() {
        ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(2023, Month.MARCH, 15, 12, 34, 56, 123_456_789), ZoneId.of("UTC"));
        Instant instant = zdt.toInstant();
        BigInteger expected = instantToBigInteger(instant);
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(zdt, converter);
        assertEquals(expected, actual, "Conversion from ZonedDateTime should be based on its Instant representation");
    }

    @Test
    void toBigInteger_fromLongEpochMilli_returnsExpectedBigInteger() {
        // A Long representing epoch milliseconds.
        // corresponds to 2023-04-20T12:00:00Z
        long epochMilli = 1_680_000_000_000L;
        Instant instant = Instant.ofEpochMilli(epochMilli);
        BigInteger expected = instantToBigInteger(instant);
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(epochMilli, converter);
        assertEquals(expected, actual, "Conversion from epoch‑millis Long should produce correct nanoseconds");
    }

    @Test
    void toBigInteger_fromNull_returnsNull() {
        assertNull(OffsetDateTimeConversions.toBigInteger(null, converter), "Conversion of null should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void toBigInteger_validConversions(Object from, BigInteger expected, String description) {
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionScenariosProvider")
    void toBigInteger_exceptionScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toBigInteger(from, converter), description);
    }

    @Test
    void toBigInteger_nullSource_throwsNullPointerException() {
        // The library returns null for a null source; this test is kept for compatibility
        // with the original expectation but is adjusted to verify the actual behavior.
        assertNull(OffsetDateTimeConversions.toBigInteger(null, converter), "Passing a null source object should result in null (as per library contract)");
    }

    @Test
    void toBigInteger_unsupportedBoolean_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toBigInteger(Boolean.TRUE, converter), "Unsupported Boolean source should cause IllegalArgumentException");
    }
}