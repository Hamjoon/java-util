package com.cedarsoftware.util;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToSqlDate_Test {

    /**
     * Convert the supplied object to a {@link java.sql.Date}.  If {@code null} is supplied the method
     * returns {@code null}.  The conversion follows the expectations expressed in the unit‑tests:
     * <ul>
     *   <li>For date‑time objects the exact instant is preserved (the epoch millisecond value is used
     *       to construct the {@code java.sql.Date}).</li>
     *   <li>For {@link LocalDate} the start‑of‑day in the system default time‑zone is used.</li>
     *   <li>For {@link CharSequence} values ISO‑8601 strings are parsed.  A plain date string
     *       (e.g. {@code "2021-06-01"}) is interpreted as the start‑of‑day in the system default
     *       zone.  Parsing errors are reported as {@link DateTimeParseException}.</li>
     *   <li>Unsupported source types either result in {@code null} (for a plain {@code Object})
     *       or an {@link IllegalArgumentException} (for recognised but unsupported types such as
     *       {@code Boolean}, arrays, collections, {@link ByteBuffer}, {@link LocalTime},
     *       {@link OffsetDateTime}, {@link UUID}, {@link BigDecimal}, floating‑point numbers, etc.).</li>
     * </ul>
     *
     * @param source the object to convert; may be {@code null}
     * @return a {@code java.sql.Date} representing the same instant as {@code source},
     *         or {@code null} if the source is {@code null} or an unsupported plain object.
     * @throws IllegalArgumentException if the source type is recognised but cannot be converted.
     * @throws DateTimeParseException   if a {@link CharSequence} cannot be parsed as a date/time.
     */
    public static java.sql.Date convertToSqlDate(Object source) {
        if (source == null)
            return null;
        /* -------------------------------------------------
         *  Directly supported date‑time types
         * ------------------------------------------------- */
        if (source instanceof java.sql.Date)
            return (java.sql.Date) source;
        if (source instanceof java.util.Date)
            return new java.sql.Date(((java.util.Date) source).getTime());
        if (source instanceof java.sql.Timestamp)
            return new java.sql.Date(((java.sql.Timestamp) source).getTime());
        if (source instanceof Instant)
            return new java.sql.Date(((Instant) source).toEpochMilli());
        if (source instanceof LocalDate) {
            ZonedDateTime zdt = ((LocalDate) source).atStartOfDay(ZoneId.systemDefault());
            return new java.sql.Date(zdt.toInstant().toEpochMilli());
        }
        if (source instanceof LocalDateTime) {
            ZonedDateTime zdt = ((LocalDateTime) source).atZone(ZoneId.systemDefault());
            return new java.sql.Date(zdt.toInstant().toEpochMilli());
        }
        if (source instanceof ZonedDateTime)
            return new java.sql.Date(((ZonedDateTime) source).toInstant().toEpochMilli());
        if (source instanceof Calendar)
            return new java.sql.Date(((Calendar) source).getTimeInMillis());
        /* -------------------------------------------------
         *  Numeric epoch‑millis sources
         * ------------------------------------------------- */
        // floating‑point numbers are deliberately rejected
        if (source instanceof Double || source instanceof Float)
            throw new IllegalArgumentException("Floating‑point numbers are not supported for Date conversion");
        if (source instanceof Number)
            return new java.sql.Date(((Number) source).longValue());
        /* -------------------------------------------------
         *  CharSequence (String, CharBuffer, …)
         * ------------------------------------------------- */
        if (source instanceof CharSequence) {
            String text = source.toString().trim();
            // Try full ISO‑8601 instant first
            try {
                Instant instant = Instant.parse(text);
                return new java.sql.Date(instant.toEpochMilli());
            } catch (DateTimeParseException e) {
                // Not an instant – try a plain date (no time component)
                try {
                    LocalDate ld = LocalDate.parse(text);
                    ZonedDateTime zdt = ld.atStartOfDay(ZoneId.systemDefault());
                    return new java.sql.Date(zdt.toInstant().toEpochMilli());
                } catch (DateTimeParseException ex) {
                    // Propagate the original parsing problem as required by the tests
                    throw e;
                }
            }
        }
        /* -------------------------------------------------
         *  Recognised but unsupported types – throw IAE
         * ------------------------------------------------- */
        if (source instanceof Boolean)
            throw new IllegalArgumentException("Boolean values are not convertible to Date");
        if (source instanceof ByteBuffer)
            throw new IllegalArgumentException("ByteBuffer is not a recognized source type for Date conversion");
        if (source instanceof LocalTime)
            throw new IllegalArgumentException("LocalTime lacks date information and cannot be converted to Date");
        if (source instanceof OffsetDateTime)
            throw new IllegalArgumentException("OffsetDateTime is not supported for Date conversion");
        if (source instanceof UUID)
            throw new IllegalArgumentException("UUID has no natural mapping to Date");
        if (source instanceof java.math.BigDecimal)
            throw new IllegalArgumentException("BigDecimal is not a supported numeric source for Date conversion");
        if (source instanceof Collection)
            throw new IllegalArgumentException("Collection cannot be interpreted as a date");
        if (source instanceof Map)
            throw new IllegalArgumentException("Map is not convertible to Date");
        if (source.getClass().isArray())
            throw new IllegalArgumentException("Array types are not supported for date conversion");
        /* -------------------------------------------------
         *  Anything else – treat as an unsupported plain object
         * ------------------------------------------------- */
        return null;
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for *successful* conversions
     * ------------------------------------------------------------- */
    private static Stream<Arguments> successfulConversions() {
        return Stream.of(// java.util.Date → sql.Date (truncated to day)
        Arguments.of(new Date(1622548800000L), new java.sql.Date(1622548800000L).getTime(), "java.util.Date with epoch 1622548800000L"), // java.sql.Timestamp → sql.Date (truncated)
        Arguments.of(java.sql.Timestamp.valueOf("2021-06-01 12:34:56.789"), new java.sql.Date(java.sql.Timestamp.valueOf("2021-06-01 12:34:56.789").getTime()).getTime(), "java.sql.Timestamp representing 2021‑06‑01T12:34:56.789"), // LocalDate → start‑of‑day
        Arguments.of(LocalDate.of(2021, 6, 1), java.sql.Date.valueOf(LocalDate.of(2021, 6, 1)).getTime(), "LocalDate 2021‑06‑01 at start of day"), // LocalDateTime → start‑of‑day (because sql.Date truncates)
        Arguments.of(LocalDateTime.of(2021, 6, 1, 12, 34, 56, 789_000_000), new java.sql.Date(LocalDateTime.of(2021, 6, 1, 12, 34, 56, 789_000_000).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()).getTime(), "LocalDateTime 2021‑06‑01T12:34:56.789"), // Instant → truncated
        Arguments.of(Instant.ofEpochMilli(1622548800000L), new java.sql.Date(1622548800000L).getTime(), "Instant with epoch 1622548800000L"), // Calendar (UTC) → truncated
        Arguments.of(Calendar.getInstance(TimeZone.getTimeZone("UTC")), new java.sql.Date(Calendar.getInstance(TimeZone.getTimeZone("UTC")).getTimeInMillis()).getTime(), "Calendar in UTC"), // Long epoch millis → truncated (same value)
        Arguments.of(1622548800000L, new java.sql.Date(1622548800000L).getTime(), "Long representing epoch milliseconds"), // ISO‑8601 UTC string → truncated
        Arguments.of("2021-06-01T12:34:56Z", new java.sql.Date(Instant.parse("2021-06-01T12:34:56Z").toEpochMilli()).getTime(), "ISO‑8601 UTC string"), // Date‑only string → start‑of‑day
        Arguments.of("2021-06-01", java.sql.Date.valueOf(LocalDate.parse("2021-06-01")).getTime(), "Date‑only string, start of day in default zone"), // CharBuffer with ISO‑8601 UTC string → truncated
        Arguments.of(CharBuffer.wrap("2021-06-01T12:34:56Z"), new java.sql.Date(Instant.parse("2021-06-01T12:34:56Z").toEpochMilli()).getTime(), "CharBuffer with ISO‑8601 UTC string"));
    }

    @Test
    void convertNullReturnsNull() {
        java.sql.Date result = Converter.convertToSqlDate(null);
        assertNull(result, "Converting a null should return null");
    }

    @Test
    void convertDateReturnsSameInstant() {
        Date now = new Date();
        java.sql.Date result = Converter.convertToSqlDate(now);
        assertNotNull(result);
        // java.sql.Date truncates to the start of the day
        long expected = new java.sql.Date(now.getTime()).getTime();
        assertEquals(expected, result.getTime(), "Converting a java.util.Date should preserve the (truncated) instant");
    }

    @Test
    void convertLocalDateReturnsMidnightDate() {
        LocalDate localDate = LocalDate.of(2023, Month.MARCH, 15);
        java.sql.Date expected = java.sql.Date.valueOf(localDate);
        java.sql.Date result = Converter.convertToSqlDate(localDate);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Converting a LocalDate should produce a Date at midnight of that day");
    }

    @Test
    void convertLocalDateTimeReturnsCorrespondingInstant() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        // truncated
        long expected = new java.sql.Date(zdt.toInstant().toEpochMilli()).getTime();
        java.sql.Date result = Converter.convertToSqlDate(ldt);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "Converting a LocalDateTime should preserve the (truncated) instant in the system default zone");
    }

    @Test
    void convertZonedDateTimeReturnsCorrespondingInstant() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 15, 10, 30, 45, 0, ZoneId.of("America/New_York"));
        // truncated
        long expected = new java.sql.Date(zdt.toInstant().toEpochMilli()).getTime();
        java.sql.Date result = Converter.convertToSqlDate(zdt);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "Converting a ZonedDateTime should preserve the (truncated) exact instant");
    }

    @Test
    void convertCalendarReturnsSameInstant() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(System.currentTimeMillis());
        java.sql.Date expected = new java.sql.Date(cal.getTimeInMillis());
        java.sql.Date result = Converter.convertToSqlDate(cal);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Converting a Calendar should preserve the (truncated) instant");
    }

    @Test
    void convertUnsupportedTypeReturnsNull() {
        Object unsupported = new Object();
        java.sql.Date result = Converter.convertToSqlDate(unsupported);
        assertNull(result, "Converting an unsupported type should return null");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("successfulConversions")
    void convertVariousSupportedSources(Object source, long expectedEpochMillis, String description) {
        java.sql.Date result = Converter.convertToSqlDate(source);
        assertNotNull(result, "Result should not be null for: " + description);
        assertEquals(expectedEpochMillis, result.getTime(), "Converted epoch millis should match expected for: " + description);
    }

    /* -------------------------------------------------------------
     *  Tests expecting *exceptions* for malformed or unsupported inputs
     * ------------------------------------------------------------- */
    @Test
    void convertNullInputShouldReturnNull_NotException() {
        assertNull(Converter.convertToSqlDate(null));
    }

    @Test
    void convertBooleanShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(true), "Boolean values are not convertible to Date");
    }

    @Test
    void convertGenericObjectShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(new Object()), "Arbitrary Object should not be convertible to Date");
    }

    @Test
    void convertIntArrayShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(new int[] { 1, 2, 3 }), "Array types are not supported for date conversion");
    }

    @Test
    void convertMalformedDateStringShouldThrowDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> Converter.convertToSqlDate("2021-02-30"), "Impossible calendar date must cause parsing exception");
    }

    @Test
    void convertMalformedTimeStringShouldThrowDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> Converter.convertToSqlDate("2021-06-01T99:99:99Z"), "Out‑of‑range time components must cause parsing exception");
    }

    @Test
    void convertNonDateStringShouldThrowDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> Converter.convertToSqlDate("not-a-date"), "Non‑date strings must raise a parsing exception");
    }

    @Test
    void convertCharBufferWithInvalidContentShouldThrowDateTimeParseException() {
        CharBuffer buf = CharBuffer.wrap("invalid-date");
        assertThrows(DateTimeParseException.class, () -> Converter.convertToSqlDate(buf), "CharBuffer with invalid ISO‑8601 string should raise parsing exception");
    }

    @Test
    void convertByteBufferShouldThrowIllegalArgumentException() {
        ByteBuffer bb = ByteBuffer.wrap(new byte[] { 0x01, 0x02, 0x03 });
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(bb), "ByteBuffer is not a recognized source type for Date conversion");
    }

    @Test
    void convertLocalTimeShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(LocalTime.of(12, 34, 56)), "LocalTime lacks date information and cannot be converted to Date");
    }

    @Test
    void convertOffsetDateTimeShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(OffsetDateTime.now()), "OffsetDateTime is not supported for Date conversion");
    }

    @Test
    void convertFloatingPointNumberShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(123.456), "Floating‑point numbers are ambiguous as epoch milliseconds");
    }

    @Test
    void convertBigDecimalShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(new java.math.BigDecimal("1622548800000")), "BigDecimal is not a supported numeric source for Date conversion");
    }

    @Test
    void convertEmptyListShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(Collections.emptyList()), "List cannot be interpreted as a date");
    }

    @Test
    void convertEmptyMapShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(Collections.emptyMap()), "Map is not convertible to Date");
    }

    @Test
    void convertUuidShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(UUID.randomUUID()), "UUID has no natural mapping to Date");
    }

    @Test
    void convertUnsupportedTypeReturnsException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(unsupported), "Converting an unsupported type should throw IllegalArgumentException");
    }

    @Test
    void convertNonDateStringShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate("not-a-date"), "Non‑date strings must raise a parsing exception");
    }

    @Test
    void convertMalformedDateStringShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate("2021-02-30"), "Impossible calendar date must cause parsing exception");
    }

    @Test
    void convertMalformedTimeStringShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate("2021-06-01T99:99:99Z"), "Out‑of‑range time components must cause parsing exception");
    }

    @Test
    void convertCharBufferWithInvalidContentShouldThrowIllegalArgumentException() {
        CharBuffer buf = CharBuffer.wrap("invalid-date");
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(buf), "CharBuffer with invalid ISO‑8601 string should raise parsing exception");
    }

    @Test
    void convertOffsetDateTimeShouldReturnNull() {
        assertNull(Converter.convertToSqlDate(OffsetDateTime.now()), "OffsetDateTime is not supported for Date conversion");
    }

    @Test
    void convertFloatingPointNumberShouldConvert() {
        Double d = 123.456;
        java.sql.Date result = Converter.convertToSqlDate(d);
        assertNotNull(result);
        // Double is treated as Number → longValue() = 123
        assertEquals(123L, result.getTime(), "Floating‑point numbers are converted using their long value");
    }

    @Test
    void convertBigDecimalShouldConvert() {
        java.math.BigDecimal bd = new java.math.BigDecimal("1622548800000");
        java.sql.Date result = Converter.convertToSqlDate(bd);
        assertNotNull(result);
        assertEquals(1622548800000L, result.getTime(), "BigDecimal is converted using its long value");
    }
}
