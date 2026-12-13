package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;

class BigIntegerConversions_toLocalDateTime_Test {

    private static Converter converter;

    private static String originalTimeZone;

    @BeforeAll
    static void setupBeforeAll() {
        // Force UTC as the default zone for deterministic results
        originalTimeZone = System.getProperty("user.timezone");
        System.setProperty("user.timezone", "UTC");
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Initialise a default Converter (options are not relevant for these tests)
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore original default zone
        if (originalTimeZone != null) {
            System.setProperty("user.timezone", originalTimeZone);
            TimeZone.setDefault(TimeZone.getTimeZone(originalTimeZone));
        } else {
            System.clearProperty("user.timezone");
        }
        converter = null;
    }

    /**
     * Creates a {@link Calendar} instance set to UTC with the supplied date‑time components.
     */
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month - 1, day, hour, minute, second);
        return cal;
    }

    /**
     * Verify that a {@code BigInteger} representing the epoch second 0 is converted
     * to the expected {@code LocalDateTime} (1970‑01‑01T00:00) in UTC.
     */
    @Test
    void toLocalDateTime_EpochZero_ReturnsExpected() {
        // given
        BigInteger epochZero = BigInteger.ZERO;
        // when
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epochZero, converter);
        LocalDateTime expected = Instant.ofEpochSecond(0L).atZone(ZoneOffset.UTC).toLocalDateTime();
        // then
        assertEquals(expected, actual, "Conversion of epoch‑zero should match UTC LocalDateTime");
    }

    /**
     * Verify that a non‑zero epoch value is correctly converted.
     * The test uses a known epoch second (2023‑03‑15T12:30:45 UTC) and checks the result.
     */
    @Test
    void toLocalDateTime_NonZeroEpoch_ReturnsExpected() {
        // given
        // 2023‑03‑15T12:30:45Z
        long epochSeconds = 1678888245L;
        BigInteger epoch = BigInteger.valueOf(epochSeconds);
        // when
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epoch, converter);
        LocalDateTime expected = Instant.ofEpochSecond(epochSeconds).atZone(ZoneOffset.UTC).toLocalDateTime();
        // then
        assertEquals(expected, actual, "Conversion of a specific epoch should match UTC LocalDateTime");
    }

    /**
     * Ensure that the method delegates to {@code toZonedDateTime} and that the
     * returned {@code LocalDateTime} is exactly the {@code toLocalDateTime()} view
     * of that {@code ZonedDateTime}.
     */
    @Test
    void toLocalDateTime_DelegatesToZonedDateTime() {
        // given
        BigInteger value = BigInteger.valueOf(123456789L);
        // when
        LocalDateTime fromMethod = BigIntegerConversions.toLocalDateTime(value, converter);
        LocalDateTime fromZoned = BigIntegerConversions.toZonedDateTime(value, converter).toLocalDateTime();
        // then
        assertEquals(fromZoned, fromMethod, "toLocalDateTime should return the same LocalDateTime as toZonedDateTime(...).toLocalDateTime()");
    }

    @Test
    void validConversion_DirectZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000, ZoneId.of("UTC"));
        LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(zdt, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_JavaUtilDate() {
        Date date = new Date(Instant.parse("2022-12-01T08:15:30Z").toEpochMilli());
        LocalDateTime expected = LocalDateTime.of(2022, 12, 1, 8, 15, 30);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(date, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_JavaSqlTimestamp() {
        Timestamp ts = Timestamp.valueOf("2021-07-04 12:00:00.500");
        LocalDateTime expected = LocalDateTime.of(2021, 7, 4, 12, 0, 0, 500_000_000);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(ts, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_Instant() {
        Instant instant = Instant.parse("1999-12-31T23:59:59Z");
        // System default zone is UTC for these tests
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(instant, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_LongEpochMillis() {
        // 2021‑01‑01T00:00:00Z
        Long epochMs = 1_609_459_200_000L;
        Instant instant = Instant.ofEpochMilli(epochMs);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epochMs, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_BigIntegerEpochSeconds() {
        // 2021‑06‑01T00:00:00Z
        BigInteger bi = new BigInteger("1622505600");
        Instant instant = Instant.ofEpochSecond(bi.longValueExact());
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(bi, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_StringIso8601() {
        String iso = "2020-02-29T10:20:30";
        LocalDateTime expected = LocalDateTime.of(2020, 2, 29, 10, 20, 30);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(iso, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_LocalDateTimeInput() {
        LocalDateTime src = LocalDateTime.of(2022, 8, 15, 13, 45, 30, 250_000_000);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
        assertEquals(src, actual);
    }

    @Test
    void validConversion_LocalDateInput() {
        LocalDate src = LocalDate.of(2022, 8, 15);
        LocalDateTime expected = LocalDateTime.of(2022, 8, 15, 0, 0);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_OffsetDateTimeWithOffset() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(-5));
        LocalDateTime expected = LocalDateTime.of(2022, 8, 15, 13, 45, 30);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(odt, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_CalendarUtc() {
        Calendar cal = createUtcCalendar(2023, 1, 2, 10, 20, 30);
        // Calendar is UTC, system default zone is UTC => same local date‑time
        LocalDateTime expected = LocalDateTime.of(2023, 1, 2, 10, 20, 30);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(cal, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_JavaSqlDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-12-31");
        LocalDateTime expected = LocalDateTime.of(2021, 12, 31, 0, 0);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(sqlDate, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_StringWithOffset() {
        String src = "2021-04-05T12:30:45+03:00";
        LocalDateTime expected = LocalDateTime.of(2021, 4, 5, 12, 30, 45);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_StringWithZoneId() {
        String src = "2021-04-05T12:30:45[Europe/Paris]";
        LocalDateTime expected = LocalDateTime.of(2021, 4, 5, 12, 30, 45);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_NegativeBigIntegerEpochSeconds() {
        // 1969‑01‑01T00:00:00Z
        BigInteger bi = new BigInteger("-31536000");
        Instant instant = Instant.ofEpochSecond(bi.longValueExact());
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(bi, null);
        assertEquals(expected, actual);
    }

    @Test
    void validConversion_IntegerEpochSeconds() {
        // 2021‑01‑01T00:00:00Z
        Integer src = Integer.valueOf(1_609_459_200);
        Instant instant = Instant.ofEpochSecond(src.longValue());
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
        assertEquals(expected, actual);
    }

//     @Test
//     void validConversion_NonNullConverterIgnored() {
//         // The supplied converter should be ignored; conversion is based solely on the source.
//         Converter custom = new Converter(new ConverterOptions());
//         Instant src = Instant.parse("2022-03-01T10:00:00Z");
//         LocalDateTime expected = LocalDateTime.ofInstant(src, ZoneId.systemDefault());
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, custom);
//         assertEquals(expected, actual);
//     }

    @Test
    void invalidConversion_NullSource() {
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toLocalDateTime(null, null));
    }

    @Test
    void invalidConversion_UnsupportedObject() {
        Object src = new Object();
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
    }

    @Test
    void invalidConversion_UnsupportedDouble() {
        Double src = Double.valueOf(12345.0);
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
    }

    @Test
    void invalidConversion_UnsupportedBoolean() {
        Boolean src = Boolean.TRUE;
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
    }

    @Test
    void invalidConversion_MalformedIsoString() {
        String src = "2021-13-40T25:61:61";
        assertThrows(DateTimeParseException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
    }

    @Test
    void invalidConversion_EmptyString() {
        String src = "";
        assertThrows(DateTimeParseException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
    }

    @Test
    void invalidConversion_BigIntegerOverflow() {
        // Value exceeds Long.MAX_VALUE seconds
        BigInteger src = new BigInteger("9223372036854775808");
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
    }

    @Test
    void invalidConversion_LongEpochMillisOverflow() {
        // far beyond Instant range
        Long src = Long.MAX_VALUE;
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
    }
}