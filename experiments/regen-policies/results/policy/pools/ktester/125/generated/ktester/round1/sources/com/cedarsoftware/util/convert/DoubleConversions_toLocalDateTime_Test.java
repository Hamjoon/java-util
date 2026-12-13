package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toLocalDateTime_Test {

    /**
     * The Converter instance used for all tests.
     */
    private Converter converter;

    /**
     * Simple concrete {@link Converter} that does not add any custom behaviour.
     * Used to illustrate that a plain Converter works for the tests.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * A {@link Converter} that always throws an {@link IllegalStateException}
     * when any of its methods are invoked.  Not used directly because the
     * Mockito mock in {@link #toLocalDateTime_converterThrowsException_propagates()}
     * provides the same behaviour, but the class is kept for completeness.
     */
    @SuppressWarnings("unused")
//     private static class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new IllegalStateException("Intentional failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor now requires a ConverterOptions instance.
        // We provide a mock ConverterOptions because the tests only need a functional
        // Converter for the DoubleConversions utility methods.
        converter = new Converter(mock(ConverterOptions.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    /**
     * Provides arguments for {@link #toLocalDateTime_validConversions(Object, LocalDateTime, String)}.
     */
    private static Stream<Arguments> validConversionProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        // ZonedDateTime – direct
        ZonedDateTime zdtUtc = ZonedDateTime.of(2023, 5, 17, 14, 30, 0, 0, ZoneId.of("UTC"));
        LocalDateTime ldtFromZdt = LocalDateTime.of(2023, 5, 17, 14, 30);
        // java.util.Date
        Date date = new Date(Instant.parse("2022-12-01T10:15:30Z").toEpochMilli());
        LocalDateTime ldtFromDate = LocalDateTime.ofInstant(date.toInstant(), systemZone);
        // java.sql.Timestamp
        Timestamp ts = Timestamp.valueOf("2021-07-20 08:45:00");
        LocalDateTime ldtFromTs = LocalDateTime.ofInstant(ts.toInstant(), systemZone);
        // java.time.Instant
        Instant instant = Instant.parse("2020-03-15T12:00:00Z");
        LocalDateTime ldtFromInstant = LocalDateTime.ofInstant(instant, systemZone);
        // java.time.LocalDateTime (already)
        LocalDateTime ldtDirect = LocalDateTime.of(2019, 11, 5, 23, 59, 59);
        // OffsetDateTime (negative offset)
        OffsetDateTime odtNeg = OffsetDateTime.of(2024, 1, 2, 9, 30, 0, 0, ZoneOffset.ofHours(-5));
        LocalDateTime ldtFromOdtNeg = LocalDateTime.of(2024, 1, 2, 14, 30);
        // java.util.Calendar (America/New_York)
        Calendar calNy = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        calNy.set(2023, Calendar.JUNE, 10, 16, 0, 0);
        calNy.set(Calendar.MILLISECOND, 0);
        LocalDateTime ldtFromCalNy = LocalDateTime.ofInstant(calNy.toInstant(), calNy.getTimeZone().toZoneId());
        // Epoch milliseconds (Long)
        Long epochMillis = Instant.parse("2022-01-01T00:00:00Z").toEpochMilli();
        LocalDateTime ldtFromLong = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), systemZone);
        // java.sql.Date
        java.sql.Date sqlDate = java.sql.Date.valueOf("2022-08-15");
        LocalDateTime ldtFromSqlDate = LocalDateTime.ofInstant(sqlDate.toInstant(), systemZone);
        // Negative epoch milliseconds
        Long epochNeg = Instant.parse("1965-07-20T15:30:00Z").toEpochMilli();
        LocalDateTime ldtFromLongNeg = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochNeg), systemZone);
        // ZonedDateTime non‑UTC zone
        ZonedDateTime zdtLos = ZonedDateTime.of(2023, 10, 5, 9, 15, 0, 0, ZoneId.of("America/Los_Angeles"));
        LocalDateTime ldtFromZdtLos = LocalDateTime.of(2023, 10, 5, 9, 15);
        // OffsetDateTime positive offset (+03:00)
        OffsetDateTime odtPos = OffsetDateTime.of(2024, 3, 1, 12, 0, 0, 0, ZoneOffset.ofHours(3));
        LocalDateTime ldtFromOdtPos = LocalDateTime.of(2024, 3, 1, 9, 0);
        // Calendar in UTC
        Calendar calUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calUtc.set(2023, Calendar.DECEMBER, 31, 23, 59, 59);
        calUtc.set(Calendar.MILLISECOND, 0);
        LocalDateTime ldtFromCalUtc = LocalDateTime.ofInstant(calUtc.toInstant(), calUtc.getTimeZone().toZoneId());
        // Leap year LocalDateTime with nanos (nanoseconds are truncated by the conversion)
        LocalDateTime leapLdt = LocalDateTime.of(2020, 2, 29, 12, 30, 45, 123_000_000);
        LocalDateTime expectedLeap = LocalDateTime.of(2020, 2, 29, 12, 30, 45);
        return Stream.of(Arguments.of(zdtUtc, ldtFromZdt, "Direct ZonedDateTime (UTC)"), Arguments.of(date, ldtFromDate, "java.util.Date conversion"), Arguments.of(ts, ldtFromTs, "java.sql.Timestamp conversion"), Arguments.of(instant, ldtFromInstant, "java.time.Instant conversion"), Arguments.of(ldtDirect, ldtDirect, "Already a LocalDateTime"), Arguments.of(odtNeg, ldtFromOdtNeg, "OffsetDateTime with negative offset"), Arguments.of(calNy, ldtFromCalNy, "Calendar in America/New_York"), Arguments.of(epochMillis, ldtFromLong, "Epoch milliseconds (Long)"), Arguments.of(sqlDate, ldtFromSqlDate, "java.sql.Date conversion"), Arguments.of(epochNeg, ldtFromLongNeg, "Negative epoch milliseconds (Long)"), Arguments.of(zdtLos, ldtFromZdtLos, "ZonedDateTime with non‑UTC zone"), Arguments.of(odtPos, ldtFromOdtPos, "OffsetDateTime with positive offset"), Arguments.of(calUtc, ldtFromCalUtc, "Calendar in UTC"), Arguments.of(leapLdt, expectedLeap, "Leap‑year LocalDateTime (nanos truncated)"));
    }

    /**
     * Verify that a {@link LocalDateTime} value is returned unchanged.
     */
    @Test
    void toLocalDateTime_fromLocalDateTime_returnsSameValue() {
        // given
        LocalDateTime now = LocalDateTime.now();
        // when
        LocalDateTime result = DoubleConversions.toLocalDateTime(now, converter);
        // then
        assertNotNull(result);
        assertEquals(now, result);
    }

    /**
     * Verify conversion from {@link java.util.Date} to {@link LocalDateTime}.
     */
    @Test
    void toLocalDateTime_fromDate_returnsEquivalentLocalDateTime() {
        // given
        Date date = new Date();
        Instant instant = date.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, zone);
        // when
        LocalDateTime result = DoubleConversions.toLocalDateTime(date, converter);
        // then
        assertNotNull(result);
        assertEquals(expected, result);
    }

    /**
     * Verify conversion from {@link java.sql.Timestamp} to {@link LocalDateTime},
     * preserving nanosecond precision.
     */
    @Test
    void toLocalDateTime_fromTimestamp_preservesNanos() {
        // given
        Timestamp ts = Timestamp.valueOf("2023-08-15 12:34:56.123456789");
        Instant instant = ts.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, zone);
        // when
        LocalDateTime result = DoubleConversions.toLocalDateTime(ts, converter);
        // then
        assertNotNull(result);
        assertEquals(expected, result);
        assertEquals(ts.getNanos(), result.getNano(), "Nanosecond part should be preserved during conversion");
    }

    /**
     * Verify conversion from {@link java.util.Calendar} to {@link LocalDateTime}.
     */
    @Test
    void toLocalDateTime_fromCalendar_returnsEquivalentLocalDateTime() {
        // given
        Calendar cal = Calendar.getInstance();
        Instant instant = cal.toInstant();
        ZoneId zone = cal.getTimeZone().toZoneId();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, zone);
        // when
        LocalDateTime result = DoubleConversions.toLocalDateTime(cal, converter);
        // then
        assertNotNull(result);
        assertEquals(expected, result);
    }

    /**
     * Verify conversion from {@link java.time.ZonedDateTime} – the zone should be ignored
     * after the conversion to {@link LocalDateTime}.
     */
    @Test
    void toLocalDateTime_fromZonedDateTime_ignoresZone() {
        // given
        ZonedDateTime zdt = ZonedDateTime.of(2022, 5, 10, 14, 30, 45, 987_654_321, ZoneId.of("America/New_York"));
        LocalDateTime expected = zdt.toLocalDateTime();
        // when
        LocalDateTime result = DoubleConversions.toLocalDateTime(zdt, converter);
        // then
        assertNotNull(result);
        assertEquals(expected, result);
    }

    /**
     * Verify that a {@code null} source yields {@code null} result.
     */
    @Test
    void toLocalDateTime_fromNull_returnsNull() {
        // given
        Object source = null;
        // when
        LocalDateTime result = DoubleConversions.toLocalDateTime(source, converter);
        // then
        assertNull(result);
    }

    /**
     * Parameterised test covering all *valid* conversion scenarios described in the
     * supplied JSON test matrix.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toLocalDateTime_validConversions(Object from, LocalDateTime expected, String description) {
        // when
        LocalDateTime result = DoubleConversions.toLocalDateTime(from, converter);
        // then
        assertNotNull(result, "Result should never be null for valid inputs");
        assertEquals(expected, result, description);
    }

    @Test
    void toLocalDateTime_nullSource_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DoubleConversions.toLocalDateTime(source, converter), "Null source should trigger NullPointerException");
    }

    @Test
    void toLocalDateTime_unsupportedString_throwsClassCastException() {
        // given
        String source = "not a date";
        // when / then
        assertThrows(ClassCastException.class, () -> DoubleConversions.toLocalDateTime(source, converter), "Unsupported type (String) should cause ClassCastException");
    }

    @Test
    void toLocalDateTime_unsupportedDouble_throwsClassCastException() {
        // given
        Double source = Double.valueOf(12345.67);
        // when / then
        assertThrows(ClassCastException.class, () -> DoubleConversions.toLocalDateTime(source, converter), "Unsupported numeric type (Double) should cause ClassCastException");
    }

    @Test
    void toLocalDateTime_unsupportedInteger_throwsClassCastException() {
        // given
        Integer source = Integer.valueOf(12345);
        // when / then
        assertThrows(ClassCastException.class, () -> DoubleConversions.toLocalDateTime(source, converter), "Unsupported numeric type (Integer) should cause ClassCastException");
    }

    @Test
    void toLocalDateTime_unsupportedBoolean_throwsClassCastException() {
        // given
        Boolean source = Boolean.TRUE;
        // when / then
        assertThrows(ClassCastException.class, () -> DoubleConversions.toLocalDateTime(source, converter), "Unsupported type (Boolean) should cause ClassCastException");
    }

    @Test
    void toLocalDateTime_localDate_throwsDateTimeException() {
        // given
        LocalDate source = LocalDate.of(2023, 4, 1);
        // when / then
        assertThrows(DateTimeException.class, () -> DoubleConversions.toLocalDateTime(source, converter), "LocalDate lacks time component – should throw DateTimeException");
    }

    @Test
    void toLocalDateTime_localTime_throwsDateTimeException() {
        // given
        LocalTime source = LocalTime.of(15, 30, 45);
        // when / then
        assertThrows(DateTimeException.class, () -> DoubleConversions.toLocalDateTime(source, converter), "LocalTime lacks date component – should throw DateTimeException");
    }

    @Test
    void toLocalDateTime_nullConverter_throwsNullPointerException() {
        // given
        Instant source = Instant.parse("2021-01-01T00:00:00Z");
        Converter nullConverter = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DoubleConversions.toLocalDateTime(source, nullConverter), "Null converter should trigger NullPointerException");
    }

    @Test
    void toLocalDateTime_converterThrowsException_propagates() {
        // given
        ZonedDateTime source = ZonedDateTime.now();
        // Create a mock Converter that throws IllegalStateException on any method call.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter failure");
        });
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DoubleConversions.toLocalDateTime(source, throwingConverter), "Exception from Converter should propagate unchanged");
        assertEquals("Converter failure", ex.getMessage());
    }
}