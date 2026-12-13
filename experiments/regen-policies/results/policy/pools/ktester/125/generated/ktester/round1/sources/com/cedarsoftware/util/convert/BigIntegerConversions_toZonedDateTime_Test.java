package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toZonedDateTime_Test {

    /**
     * Shared objects for the whole test suite.
     */
    private static ConverterOptions options;

    private static Converter converter;

    private static ZoneId testZone;

    @BeforeAll
    static void setupBeforeAll() {
        // Choose a zone that is easy to reason about.
        testZone = ZoneId.of("America/New_York");
        // Use a mock Converter that returns the test zone.
        converter = createConverter(testZone);
    }

    /**
     * Helper to create a mock {@link Converter} that returns the supplied {@link ZoneId}.
     */
//     private static Converter createConverter(ZoneId zoneId) {
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         // If zoneId is null we mimic the real ConverterOptions behaviour – returning the system default.
//         when(options.getZoneId()).thenReturn(zoneId != null ? zoneId : ZoneId.systemDefault());
//         return converter;
//     }

    /**
     * Helper to create a mock {@link Converter} that returns {@code null} options.
     */
//     private static Converter createConverterWithNullOptions() {
//         Converter converter = mock(Converter.class);
//         when(converter.getOptions()).thenReturn(null);
//         return converter;
//     }

    private static Stream<Arguments> validDateProvider() {
        return Stream.of(Arguments.of("Convert a java.util.Date representing 2021-10-01T00:00:00Z to ZonedDateTime using UTC zone.", new Date(1633036800000L), ZoneId.of("UTC"), ZonedDateTime.ofInstant(Instant.ofEpochMilli(1633036800000L), ZoneId.of("UTC"))), Arguments.of("Convert epoch start Date to ZonedDateTime in New York time zone (UTC‑05:00).", new Date(0L), ZoneId.of("America/New_York"), ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.of("America/New_York"))));
    }

    @Test
    @DisplayName("Convert an Instant to ZonedDateTime")
    void testToZonedDateTimeFromInstant() {
        Instant instant = Instant.parse("2023-03-15T12:30:45Z");
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(instant, converter);
        ZonedDateTime expected = instant.atZone(testZone);
        assertEquals(expected, actual, "The ZonedDateTime should match the Instant at the configured zone");
    }

    @Test
    @DisplayName("Convert a java.util.Date to ZonedDateTime")
    void testToZonedDateTimeFromDate() {
        Instant instant = Instant.parse("2021-07-04T08:15:00Z");
        Date date = Date.from(instant);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(date, converter);
        ZonedDateTime expected = instant.atZone(testZone);
        assertEquals(expected, actual, "Date should be converted via its underlying Instant");
    }

    @Test
    @DisplayName("Convert a Long (epoch‑millis) to ZonedDateTime")
    void testToZonedDateTimeFromLong() {
        Instant instant = Instant.parse("1999-12-31T23:59:59Z");
        Long epochMillis = instant.toEpochMilli();
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochMillis, converter);
        ZonedDateTime expected = instant.atZone(testZone);
        assertEquals(expected, actual, "Long epoch‑millis should be converted to the correct ZonedDateTime");
    }

    @Test
    @DisplayName("Convert a java.time.LocalDateTime (treated as a moment in the configured zone)")
    void testToZonedDateTimeFromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 10, 14, 20, 30);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(ldt, converter);
        ZonedDateTime expected = ldt.atZone(testZone);
        assertEquals(expected, actual, "LocalDateTime should be interpreted in the converter's zone");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validDateProvider")
    @DisplayName("Valid conversions – java.util.Date")
    void testValidDateConversions(String description, Date from, ZoneId zone, ZonedDateTime expected) {
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(from, converter);
        assertEquals(expected, actual, description);
    }

    @Test
    @DisplayName("Valid conversion – Instant")
    void testValidInstantConversion() {
        Instant instant = Instant.parse("2022-03-15T12:30:45Z");
        ZoneId zone = ZoneId.of("Europe/Paris");
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(instant, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, zone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – java.sql.Timestamp")
    void testValidTimestampConversion() {
        Timestamp ts = Timestamp.valueOf("2023-01-01 08:15:00");
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(ts, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(ts.toInstant(), zone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – LocalDateTime")
    void testValidLocalDateTimeConversion() {
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(ldt, converter);
        ZonedDateTime expected = ZonedDateTime.of(ldt, zone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – LocalDate")
    void testValidLocalDateConversion() {
        LocalDate ld = LocalDate.of(2021, 5, 20);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(ld, converter);
        ZonedDateTime expected = ZonedDateTime.of(ld.atStartOfDay(), zone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – LocalTime")
    void testValidLocalTimeConversion() {
        LocalTime lt = LocalTime.of(14, 30, 0);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        LocalDate today = LocalDate.now(zone);
        ZonedDateTime expected = ZonedDateTime.of(today.atTime(lt), zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(lt, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – BigInteger (seconds since epoch)")
    void testValidBigIntegerSecondsConversion() {
        BigInteger bi = BigInteger.valueOf(1_640_995_200L);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(bi, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(1_640_995_200L), zone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – Calendar")
    void testValidCalendarConversion() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/London"));
        cal.setTimeInMillis(Instant.parse("2022-08-15T12:00:00Z").toEpochMilli());
        ZoneId targetZone = ZoneId.of("Asia/Kolkata");
        Converter converter = createConverter(targetZone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(cal, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(cal.toInstant(), targetZone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – java.sql.Date")
    void testValidSqlDateConversion() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2020-02-29");
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(sqlDate, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(sqlDate.toInstant(), zone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – OffsetDateTime")
    void testValidOffsetDateTimeConversion() {
        OffsetDateTime odt = OffsetDateTime.parse("2021-12-31T23:00:00-05:00");
        ZoneId targetZone = ZoneId.of("Europe/Berlin");
        Converter converter = createConverter(targetZone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(odt, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(odt.toInstant(), targetZone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – ZonedDateTime input")
    void testValidZonedDateTimeInputConversion() {
        ZonedDateTime source = ZonedDateTime.of(2022, 5, 15, 12, 30, 0, 0, ZoneId.of("America/Los_Angeles"));
        ZoneId targetZone = ZoneId.of("America/New_York");
        Converter converter = createConverter(targetZone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(source, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(source.toInstant(), targetZone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – BigDecimal fractional seconds")
    void testValidBigDecimalFractionalSeconds() {
        BigDecimal bd = new BigDecimal("1640995200.123456789");
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(bd, converter);
        Instant instant = Instant.ofEpochSecond(1640995200L, 123456789L);
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, zone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – Long epoch‑millis")
    void testValidLongEpochMillisConversion() {
        Instant instant = Instant.parse("1999-12-31T23:59:59Z");
        Long epochMillis = instant.toEpochMilli();
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochMillis, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), zone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – default zone fallback")
    void testDefaultZoneFallback() {
        Instant instant = Instant.parse("2022-06-01T10:00:00Z");
        Converter converter = createConverter(null);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(instant, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Valid conversion – LocalTime with default zone fallback")
    void testLocalTimeDefaultZoneFallback() {
        LocalTime lt = LocalTime.of(9, 15, 30);
        Converter converter = createConverter(null);
        ZoneId sys = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(sys);
        ZonedDateTime expected = ZonedDateTime.of(today.atTime(lt), sys);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(lt, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Boundary – negative epoch seconds (BigInteger)")
    void testNegativeEpochBigInteger() {
        BigInteger bi = BigInteger.valueOf(-31_536_000L);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createConverter(zone);
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(bi, converter);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(-31_536_000L), zone);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Error handling – null input")
    void testNullInput() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(null, converter), "Passing null as the source object should result in NullPointerException");
    }

    @Test
    @DisplayName("Error handling – unsupported type (Object)")
    void testUnsupportedObject() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toZonedDateTime(new Object(), converter), "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    @DisplayName("Error handling – unsupported numeric type (Long)")
    void testUnsupportedLong() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Long value = Long.valueOf(1_622_505_600_000L);
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toZonedDateTime(value, converter), "Long is not a supported source type for toZonedDateTime");
    }

    @Test
    @DisplayName("Error handling – null converter")
    void testNullConverter() {
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(instant, null), "Passing a null Converter should cause NullPointerException");
    }

    @Test
    @DisplayName("Error handling – converter with null options")
    void testConverterWithNullOptions() {
        Converter converter = createConverterWithNullOptions();
        Date date = new Date();
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(date, converter), "Null options should cause NullPointerException when accessing getZoneId()");
    }

//     @Test
//     @DisplayName("Error handling – converter with null zoneId")
//     void testConverterWithNullZoneId() {
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         when(options.getZoneId()).thenReturn(null);
//         Instant instant = Instant.parse("2022-03-15T12:30:45Z");
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(instant, converter), "Null zoneId should trigger NullPointerException in atZone(null)");
//     }

    @Test
    @DisplayName("Error handling – BigInteger out of Instant range")
    void testBigIntegerOutOfRange() {
        BigInteger tooBig = new BigInteger("9223372036854775808");
        Converter converter = createConverter(ZoneId.of("UTC"));
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toZonedDateTime(tooBig, converter), "Out‑of‑range BigInteger should cause DateTimeException");
    }

    @Test
    @DisplayName("Error handling – BigDecimal out of Instant range")
    void testBigDecimalOutOfRange() {
        BigDecimal tooBig = new BigDecimal("9223372036854775808");
        Converter converter = createConverter(ZoneId.of("UTC"));
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toZonedDateTime(tooBig, converter), "Out‑of‑range BigDecimal should cause DateTimeException");
    }

    @Test
    @DisplayName("Error handling – unsupported type String")
    void testUnsupportedString() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toZonedDateTime("2022-01-01T00:00:00Z", converter), "String type is not supported and should cause IllegalArgumentException");
    }
}