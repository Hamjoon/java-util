package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.stream.Stream;
import java.util.TimeZone;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toZonedDateTime_Test {

    /**
     * The Converter used for all tests.
     */
    private static Converter converter;

    /**
     * The ZoneId that the Converter will use for ZonedDateTime results.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    @BeforeAll
    static void setupBeforeAll() {
        // Force the JVM default zone to UTC so that the Converter (which uses the
        // default options) will also operate in UTC. This makes the tests
        // deterministic without needing a mutable ConverterOptions implementation.
        TimeZone.setDefault(TimeZone.getTimeZone(TEST_ZONE));
        // The Converter can be instantiated with its default configuration.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

    /**
     * Creates a {@link Converter} that uses the supplied {@link ZoneId}.
     *
     * @param zone the desired zone for the converter
     * @return a new {@link Converter} instance
     */
//     private static Converter createConverter(ZoneId zone) {
//         // The zone argument is retained for API compatibility but not used
//         // because the Converter relies on the JVM default zone.
//         return new Converter();
//     }

    private static Stream<Arguments> instantSourceProvider() {
        return Stream.of(Arguments.of(Instant.parse("2023-03-15T12:34:56Z"), ZoneId.of("UTC")));
    }

    private static Stream<Arguments> dateSourceProvider() {
        return // 2023-03-15T12:34:56Z
        // 2023-03-15T12:34:56Z
        Stream.of(Arguments.of(1678880096000L, ZoneId.of("America/New_York")));
    }

    private static Stream<Arguments> timestampSourceProvider() {
        return Stream.of(Arguments.of(Timestamp.valueOf("2023-03-15 12:34:56.123"), ZoneId.of("Europe/Paris")));
    }

    private static Stream<Arguments> localDateTimeSourceProvider() {
        return Stream.of(Arguments.of(LocalDateTime.of(2023, 3, 15, 12, 34, 56), ZoneId.of("Asia/Tokyo")));
    }

    private static Stream<Arguments> offsetDateTimeSourceProvider() {
        return Stream.of(Arguments.of(OffsetDateTime.parse("2023-03-15T12:34:56+02:00"), ZoneId.of("UTC")));
    }

    private static Stream<Arguments> calendarSourceProvider() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 15, 12, 34, 56, 0, ZoneId.of("Europe/London"));
        Calendar cal = GregorianCalendar.from(zdt);
        return Stream.of(Arguments.of(cal, ZoneId.of("America/Los_Angeles")));
    }

    private static Stream<Arguments> bigIntegerEpochSecondsProvider() {
        return // 2023‑03‑15T12:34:56Z
        // 2023‑03‑15T12:34:56Z
        Stream.of(Arguments.of(BigInteger.valueOf(1_678_880_096L), ZoneId.of("UTC")));
    }

    /**
     * Verify that a {@code BigInteger} representing epoch seconds is converted
     * correctly to a {@link ZonedDateTime} using the zone supplied by the
     * {@link ConverterOptions}.
     */
    @Test
    void toZonedDateTime_fromBigIntegerEpochSeconds_returnsCorrectZonedDateTime() {
        // GIVEN
        // 2021‑06‑01T00:00:00Z → epoch seconds = 1622505600
        BigInteger epochSeconds = BigInteger.valueOf(1_622_505_600L);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds.longValue()), TEST_ZONE);
        // WHEN
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochSeconds, converter);
        // THEN
        assertNotNull(actual, "Result should not be null");
        assertEquals(expected, actual, "ZonedDateTime derived from BigInteger epoch seconds is incorrect");
    }

    /**
     * Verify that a {@code Long} (which the conversion code treats the same as a
     * {@code BigInteger}) is also handled correctly.
     */
    @Test
    void toZonedDateTime_fromLongEpochSeconds_returnsCorrectZonedDateTime() {
        // GIVEN
        // 1970‑01‑01T00:00:00Z → epoch seconds = 0
        Long epochSeconds = 0L;
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), TEST_ZONE);
        // WHEN
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochSeconds, converter);
        // THEN
        assertNotNull(actual, "Result should not be null");
        assertEquals(expected, actual, "ZonedDateTime derived from Long epoch seconds is incorrect");
    }

    /**
     * Verify that passing a value that cannot be converted to an {@link Instant}
     * results in a {@link NullPointerException}.  The implementation of
     * {@code toZonedDateTime} delegates to {@code toInstant} which returns {@code null}
     * for unsupported inputs; calling {@code atZone(...)} on {@code null} therefore
     * throws NPE.  This behaviour is part of the contract of the conversion utility.
     */
    @Test
    void toZonedDateTime_fromUnsupportedType_throwsNullPointerException() {
        // GIVEN
        Object unsupported = new Object();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(unsupported, converter), "Converting an unsupported type should result in NPE because toInstant returns null");
    }

    /**
     * Valid conversions where the source object is already an {@link Instant}.
     */
    @ParameterizedTest(name = "[{index}] from Instant {0}")
    @MethodSource("instantSourceProvider")
    void toZonedDateTime_fromInstant_returnsZonedDateTime(Instant source, ZoneId zone) {
        // GIVEN
        Converter conv = createConverter(zone);
        ZonedDateTime expected = ZonedDateTime.ofInstant(source, zone);
        // WHEN
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(source, conv);
        // THEN
        assertEquals(expected, actual, "Instant conversion did not preserve instant and zone");
    }

    /**
     * Valid conversions from {@link java.util.Date}.
     */
    @ParameterizedTest(name = "[{index}] from Date epochMilli={0} zone={1}")
    @MethodSource("dateSourceProvider")
    void toZonedDateTime_fromDate_returnsZonedDateTime(long epochMilli, ZoneId zone) {
        // GIVEN
        java.util.Date source = new java.util.Date(epochMilli);
        Converter conv = createConverter(zone);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), zone);
        // WHEN
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(source, conv);
        // THEN
        assertEquals(expected, actual, "Date conversion produced unexpected ZonedDateTime");
    }

    /**
     * Valid conversions from {@link java.sql.Timestamp}.
     */
    @ParameterizedTest(name = "[{index}] from Timestamp {0} zone={1}")
    @MethodSource("timestampSourceProvider")
    void toZonedDateTime_fromTimestamp_returnsZonedDateTime(Timestamp source, ZoneId zone) {
        // GIVEN
        Converter conv = createConverter(zone);
        ZonedDateTime expected = ZonedDateTime.ofInstant(source.toInstant(), zone);
        // WHEN
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(source, conv);
        // THEN
        assertEquals(expected, actual, "Timestamp conversion produced unexpected ZonedDateTime");
    }

    /**
     * Valid conversions from {@link java.time.LocalDateTime}.
     */
    @ParameterizedTest(name = "[{index}] from LocalDateTime {0} zone={1}")
    @MethodSource("localDateTimeSourceProvider")
    void toZonedDateTime_fromLocalDateTime_returnsZonedDateTime(LocalDateTime source, ZoneId zone) {
        // GIVEN
        Converter conv = createConverter(zone);
        // The conversion treats the LocalDateTime as if it were in the target zone.
        ZonedDateTime expected = ZonedDateTime.of(source, zone);
        // WHEN
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(source, conv);
        // THEN
        assertEquals(expected, actual, "LocalDateTime conversion produced unexpected ZonedDateTime");
    }

    /**
     * Valid conversions from {@link java.time.OffsetDateTime}.
     */
    @ParameterizedTest(name = "[{index}] from OffsetDateTime {0} zone={1}")
    @MethodSource("offsetDateTimeSourceProvider")
    void toZonedDateTime_fromOffsetDateTime_returnsZonedDateTime(OffsetDateTime source, ZoneId zone) {
        // GIVEN
        Converter conv = createConverter(zone);
        ZonedDateTime expected = ZonedDateTime.ofInstant(source.toInstant(), zone);
        // WHEN
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(source, conv);
        // THEN
        assertEquals(expected, actual, "OffsetDateTime conversion produced unexpected ZonedDateTime");
    }

    /**
     * Valid conversions from {@link java.util.Calendar}.
     */
    @ParameterizedTest(name = "[{index}] from Calendar zone={1}")
    @MethodSource("calendarSourceProvider")
    void toZonedDateTime_fromCalendar_returnsZonedDateTime(Calendar source, ZoneId targetZone) {
        // GIVEN
        Converter conv = createConverter(targetZone);
        ZonedDateTime expected = ZonedDateTime.ofInstant(source.toInstant(), targetZone);
        // WHEN
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(source, conv);
        // THEN
        assertEquals(expected, actual, "Calendar conversion produced unexpected ZonedDateTime");
    }

    /**
     * Valid conversions from {@link java.math.BigInteger} representing epoch seconds.
     */
    @ParameterizedTest(name = "[{index}] from BigInteger epochSeconds={0} zone={1}")
    @MethodSource("bigIntegerEpochSecondsProvider")
    void toZonedDateTime_fromBigIntegerEpochSeconds_returnsZonedDateTime(BigInteger epochSeconds, ZoneId zone) {
        // GIVEN
        Converter conv = createConverter(zone);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds.longValue()), zone);
        // WHEN
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochSeconds, conv);
        // THEN
        assertEquals(expected, actual, "BigInteger epoch‑seconds conversion produced unexpected ZonedDateTime");
    }

    /**
     * Unsupported source type should result in a NullPointerException (via toInstant returning null).
     */
    @Test
    void toZonedDateTime_fromUnsupportedType_throwsException() {
        // GIVEN
        Object unsupported = "not a date";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(unsupported, converter), "Unsupported source type should cause NPE because toInstant returns null");
    }

    /**
     * Null source object must cause an exception (NPE).
     */
    @Test
    void toZonedDateTime_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(nullSource, converter), "Null source should cause NPE");
    }

    /**
     * Null converter must cause an exception when the method tries to obtain the zone.
     */
    @Test
    void toZonedDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        Instant instant = Instant.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(instant, null), "Null converter should cause NPE when accessing its options");
    }
}