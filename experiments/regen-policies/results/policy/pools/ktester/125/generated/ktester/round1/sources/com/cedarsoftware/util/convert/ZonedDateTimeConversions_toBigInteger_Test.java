package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toBigInteger_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSuccessfulConversions() {
        final BigInteger EPOCH_SECONDS = BigInteger.valueOf(1609459200L);
        return Stream.of(// Instant (seconds)
        org.junit.jupiter.params.provider.Arguments.of(Instant.ofEpochSecond(1609459200L), EPOCH_SECONDS), // java.util.Date (milliseconds)
        org.junit.jupiter.params.provider.Arguments.of(new Date(1609459200000L), EPOCH_SECONDS), // java.sql.Timestamp (treated like Date)
        org.junit.jupiter.params.provider.Arguments.of(Timestamp.valueOf("2021-01-01 00:00:00"), EPOCH_SECONDS), // Long representing epoch‑millis
        org.junit.jupiter.params.provider.Arguments.of(Long.valueOf(1609459200000L), EPOCH_SECONDS), // ISO‑8601 string
        org.junit.jupiter.params.provider.Arguments.of("2021-01-01T00:00:00Z", EPOCH_SECONDS), // ZonedDateTime (UTC)
        org.junit.jupiter.params.provider.Arguments.of(ZonedDateTime.parse("2021-01-01T00:00:00Z[UTC]"), EPOCH_SECONDS), // OffsetDateTime (UTC)
        org.junit.jupiter.params.provider.Arguments.of(OffsetDateTime.parse("2021-01-01T00:00:00Z"), EPOCH_SECONDS), // Map containing DATE + ZONE
        org.junit.jupiter.params.provider.Arguments.of(Map.of(MapConversions.DATE, new Date(1609459200000L), MapConversions.ZONE, ZoneId.of("UTC")), EPOCH_SECONDS), // GregorianCalendar (UTC)
        org.junit.jupiter.params.provider.Arguments.of(GregorianCalendar.from(ZonedDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneOffset.UTC)), EPOCH_SECONDS), // ZonedDateTime with non‑UTC zone but same instant
        org.junit.jupiter.params.provider.Arguments.of(ZonedDateTime.parse("2021-01-01T00:00:00-05:00[America/New_York]").withZoneSameInstant(ZoneOffset.UTC), EPOCH_SECONDS), // OffsetDateTime with +02:00 offset (same instant)
        org.junit.jupiter.params.provider.Arguments.of(OffsetDateTime.parse("2021-01-01T02:00:00+02:00"), EPOCH_SECONDS), // java.sql.Date (date‑only, interpreted as midnight UTC)
        org.junit.jupiter.params.provider.Arguments.of(Date.valueOf("2021-01-01"), EPOCH_SECONDS), // AtomicLong holding epoch‑millis
        org.junit.jupiter.params.provider.Arguments.of(new AtomicLong(1609459200000L), EPOCH_SECONDS), // Instant with nanoseconds (truncated to seconds)
        org.junit.jupiter.params.provider.Arguments.of(Instant.ofEpochSecond(1609459200L, 123_456_789L), EPOCH_SECONDS), // Negative epoch (one day before 1970‑01‑01)
        org.junit.jupiter.params.provider.Arguments.of(Instant.ofEpochSecond(-86_400L), BigInteger.valueOf(-86_400L)));
    }

    /**
     * -----------------------------------------------------------------------
     *  Exception conversion data – kept for completeness (currently not used)
     *  --------------------------------------------------------------------
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> provideExceptionConversions() {
//         return Stream.of(// Null input – library may throw NPE (the JSON expects it)
//         org.junit.jupiter.params.provider.Arguments.of(null, NullPointerException.class), // Unsupported type: Boolean
//         org.junit.jupiter.params.provider.Arguments.of(Boolean.TRUE, ConversionException.class), // Map with only DATE (no ZONE) – ambiguous
//         org.junit.jupiter.params.provider.Arguments.of(Map.of(MapConversions.DATE, new Date(1609459200000L)), ConversionException.class), // Map with only TIME + ZONE (no DATE) – cannot resolve instant
//         org.junit.jupiter.params.provider.Arguments.of(Map.of(MapConversions.TIME, LocalTime.NOON, MapConversions.ZONE, ZoneId.of("UTC")), ConversionException.class), // Floating‑point source (Double) – not supported
//         org.junit.jupiter.params.provider.Arguments.of(Double.valueOf(1609459200000.0), ConversionException.class), // Non‑ISO‑8601 string
//         org.junit.jupiter.params.provider.Arguments.of("2021/01/01", ConversionException.class));
//     }

    @Test
    void toBigInteger_givenZonedDateTime_returnsEquivalentBigInteger() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.now(ZoneOffset.UTC);
        Instant instant = zdt.toInstant();
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(zdt, converter);
        // THEN
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual, "Conversion from ZonedDateTime to BigInteger should match conversion from its Instant");
    }

    @Test
    void toBigInteger_givenInstant_returnsEquivalentBigInteger() {
        // GIVEN
        Instant instant = Instant.now();
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(instant, converter);
        // THEN
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual, "Conversion from Instant to BigInteger should be delegated correctly");
    }

    @Test
    void toBigInteger_givenNull_returnsNull() {
        // GIVEN
        Object nullInput = null;
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(nullInput, converter);
        // THEN
        assertNull(actual, "Conversion of null should result in null");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("provideSuccessfulConversions")
    void toBigInteger_successful(Object from, BigInteger expected) {
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(from, converter);
        // THEN
        assertEquals(expected, actual, () -> "Expected conversion of " + (from == null ? "null" : from.getClass().getSimpleName()) + " to produce " + expected);
    }

    @ParameterizedTest(name = "[{index}] from={0} expects {1}")
    @MethodSource("provideExceptionConversions")
    void toBigInteger_exceptions(Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toBigInteger(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}