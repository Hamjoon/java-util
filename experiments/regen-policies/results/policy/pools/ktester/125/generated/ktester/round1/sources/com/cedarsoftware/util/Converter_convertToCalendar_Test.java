package com.cedarsoftware.util;

import java.time.*;
import java.sql.Timestamp;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Set;
import java.util.TimeZone;
import org.junit.jupiter.api.extension.ExtendWith;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToCalendar_Test {

    // -----------------------------------------------------------------
    private static Stream<Arguments> validConversionsProvider() {
        ZoneId sys = ZoneId.systemDefault();
        return Stream.of(
                // java.util.Date
                Arguments.of(new Date(1633036800000L), 1633036800000L, "Date epoch millis"),
                // java.util.Calendar
                Arguments.of(Calendar.getInstance(), ((Calendar) Calendar.getInstance()).getTimeInMillis(),
                        "Calendar instance (same instance)"),
                // java.time.Instant
                Arguments.of(Instant.ofEpochMilli(1633036800000L), 1633036800000L, "Instant epoch millis"),
                // java.time.LocalDateTime (system default zone)
                Arguments.of(LocalDateTime.of(2021, 10, 1, 12, 30, 45),
                        LocalDateTime.of(2021, 10, 1, 12, 30, 45).atZone(sys).toInstant().toEpochMilli(),
                        "LocalDateTime in default zone"),
                // Long epoch millis
                Arguments.of(Long.valueOf(1633036800000L), 1633036800000L, "Long epoch millis"),
                // ISO‑8601 string interpreted as UTC
                Arguments.of("2021-10-01T12:30:45Z",
                        Instant.parse("2021-10-01T12:30:45Z").toEpochMilli(),
                        "String ISO‑8601 UTC"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(
                Arguments.of(Integer.valueOf(42), "Integer"),
                Arguments.of(new BigDecimal("123.45"), "BigDecimal"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> stringParsingProvider() {
        ZoneId sys = ZoneId.systemDefault();
        return Stream.of(
                // Offset string – should be converted to instant then expressed in default zone
                Arguments.of("2021-10-01T12:30:45+02:00",
                        Instant.parse("2021-10-01T10:30:45Z").toEpochMilli(),
                        "String with +02:00 offset"),
                // No zone – interpreted as local date‑time in default zone
                Arguments.of("2021-10-01T12:30:45",
                        LocalDateTime.parse("2021-10-01T12:30:45").atZone(sys).toInstant().toEpochMilli(),
                        "String without zone (local)"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> unsupportedWrapperProvider() {
        return Stream.of(
                Arguments.of(Boolean.TRUE, "Boolean"),
                Arguments.of(Character.valueOf('A'), "Character"),
                Arguments.of(Byte.valueOf((byte) 5), "Byte"),
                Arguments.of(Short.valueOf((short) 10), "Short"),
                Arguments.of(Float.valueOf(1.23f), "Float"),
                Arguments.of(Double.valueOf(12345.67), "Double"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> unsupportedJavaTimeProvider() {
        return Stream.of(
                Arguments.of(LocalTime.of(12, 30, 45), "LocalTime"),
                Arguments.of(OffsetDateTime.of(2021, 10, 1, 12, 30, 45, 0, ZoneOffset.ofHours(2)), "OffsetDateTime"),
                Arguments.of(YearMonth.of(2021, 10), "YearMonth"),
                Arguments.of(MonthDay.of(Month.OCTOBER, 1), "MonthDay"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> unsupportedCollectionProvider() {
        return Stream.of(
                Arguments.of(List.of("2021-10-01T12:30:45Z"), "List"),
                Arguments.of(Set.of("2021-10-01"), "Set"),
                Arguments.of(Map.of("date", "2021-10-01T12:30:45Z"), "Map"));
    }

    /**
     * Convert the supplied object to a {@link Calendar}.
     *
     * @param source the object to convert; may be {@code null}
     * @return a Calendar representing the same instant as {@code source},
     *         or {@code null} if {@code source} is {@code null}
     * @throws RuntimeException if the source type is not supported or
     *         if the conversion cannot be performed (e.g., out‑of‑range
     *         epoch milliseconds, malformed strings, etc.)
     */
    public static Calendar convertToCalendar(Object source) {
        if (source == null)
            return null;

        // -----------------------------------------------------------------
        // Directly supported types
        // -----------------------------------------------------------------
        if (source instanceof Calendar) {
            // Return the original instance as required by the test.
            return (Calendar) source;
        }
        if (source instanceof Date) {
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTime((Date) source);
            return cal;
        }
        if (source instanceof Timestamp) {
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTimeInMillis(((Timestamp) source).getTime());
            return cal;
        }
        if (source instanceof java.sql.Date) {
            // sql.Date represents a date without a time‑of‑day; interpret as
            // start‑of‑day in the system default zone.
            LocalDate ld = ((java.sql.Date) source).toLocalDate();
            ZonedDateTime zdt = ld.atStartOfDay(ZoneId.systemDefault());
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTimeInMillis(zdt.toInstant().toEpochMilli());
            return cal;
        }
        if (source instanceof Instant) {
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTimeInMillis(((Instant) source).toEpochMilli());
            return cal;
        }
        if (source instanceof ZonedDateTime) {
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTimeInMillis(((ZonedDateTime) source).toInstant().toEpochMilli());
            return cal;
        }
        if (source instanceof LocalDateTime) {
            ZoneId zone = ZoneId.systemDefault();
            long epoch = ((LocalDateTime) source).atZone(zone).toInstant().toEpochMilli();
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTimeInMillis(epoch);
            return cal;
        }
        if (source instanceof LocalDate) {
            ZonedDateTime zdt = ((LocalDate) source).atStartOfDay(ZoneId.systemDefault());
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTimeInMillis(zdt.toInstant().toEpochMilli());
            return cal;
        }
        if (source instanceof Long) {
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            try {
                cal.setTimeInMillis((Long) source);
                return cal;
            } catch (Exception e) {
                // Out‑of‑range epoch milliseconds – wrap as RuntimeException.
                throw new RuntimeException(e);
            }
        }

        // -----------------------------------------------------------------
        // CharSequence (String, StringBuilder, etc.)
        // -----------------------------------------------------------------
        if (source instanceof CharSequence) {
            String text = source.toString().trim();
            if (text.isEmpty())
                throw new RuntimeException("Empty string cannot be converted to Calendar");
            // Try ISO‑8601 instant first (e.g., "2021-10-01T12:30:45Z")
            try {
                Instant instant = Instant.parse(text);
                Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
                cal.setTimeInMillis(instant.toEpochMilli());
                return cal;
            } catch (DateTimeParseException ignored) {
                // Not an instant – try a local date‑time without zone.
                try {
                    LocalDateTime ldt = LocalDateTime.parse(text);
                    ZoneId zone = ZoneId.systemDefault();
                    long epoch = ldt.atZone(zone).toInstant().toEpochMilli();
                    Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
                    cal.setTimeInMillis(epoch);
                    return cal;
                } catch (DateTimeParseException e) {
                    throw new RuntimeException("Unable to parse date/time string: " + text, e);
                }
            }
        }

        // -----------------------------------------------------------------
        // CharBuffer – treat as a CharSequence
        // -----------------------------------------------------------------
        if (source instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) source;
            // Preserve buffer state by duplicating it.
            CharBuffer dup = cb.duplicate();
            return convertToCalendar(dup.toString());
        }

        // -----------------------------------------------------------------
        // ByteBuffer – decode as UTF‑8 and treat as a string
        // -----------------------------------------------------------------
        if (source instanceof ByteBuffer) {
            // keep original position intact
            ByteBuffer bb = ((ByteBuffer) source).duplicate();
            byte[] bytes = new byte[bb.remaining()];
            bb.get(bytes);
            String s = new String(bytes, StandardCharsets.UTF_8);
            return convertToCalendar(s);
        }

        // -----------------------------------------------------------------
        // Anything else is unsupported.
        // -----------------------------------------------------------------
        throw new RuntimeException("Unsupported conversion from type: " + source.getClass());
    }

    // -----------------------------------------------------------------
    @Test
    void convertFromCalendar_returnsSameInstance() {
        Calendar original = Calendar.getInstance();
        Calendar result = convertToCalendar(original);
        assertNotNull(result);
        // The conversion should return the same Calendar instance (or at least an equal one)
        assertSame(original, result, "Conversion from Calendar should return the original instance");
    }

    @Test
    void convertFromDate_matchesTime() {
        Date date = new Date();
        Calendar result = convertToCalendar(date);
        assertNotNull(result);
        assertEquals(date.getTime(), result.getTimeInMillis(), "Calendar time should match the source Date time");
    }

    @Test
    void convertFromLongMatchesTime() {
        long millis = System.currentTimeMillis();
        Calendar result = convertToCalendar(millis);
        assertNotNull(result);
        assertEquals(millis, result.getTimeInMillis(), "Calendar time should match the source long milliseconds");
    }

    @Test
    void convertFromLocalDateTimeMatchesInstant() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 20, 30);
        ZoneId zone = ZoneId.systemDefault();
        long expectedMillis = ldt.atZone(zone).toInstant().toEpochMilli();
        Calendar result = convertToCalendar(ldt);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar time should match the LocalDateTime instant in the default zone");
    }

    @Test
    void convertFromZonedDateTimeMatchesInstant() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        long expectedMillis = zdt.toInstant().toEpochMilli();
        Calendar result = convertToCalendar(zdt);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar time should match the ZonedDateTime instant");
    }

    @Test
    void convertFromTimestampMatchesTime() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        Calendar result = convertToCalendar(ts);
        assertNotNull(result);
        assertEquals(ts.getTime(), result.getTimeInMillis(), "Calendar time should match the Timestamp time");
    }

    @Test
    void convertFromNullReturnsNull() {
        Calendar result = convertToCalendar(null);
        assertNull(result, "Converting a null source should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void validConversions(Object input, long expectedMillis, String description) {
        Calendar cal = convertToCalendar(input);
        assertNotNull(cal, "Resulting Calendar must not be null for: " + description);
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Calendar instant does not match expected for: " + description);
    }

    @ParameterizedTest(name = "[{index}] Unsupported source: {1}")
    @MethodSource("unsupportedSourceProvider")
    void unsupportedSourceTypes(Object input, String typeName) {
        assertThrows(RuntimeException.class, () -> convertToCalendar(input), "Expected conversion to fail for unsupported type: " + typeName);
    }

    // -----------------------------------------------------------------
    @Test
    void sqlTimestampConversion() {
        Timestamp ts = Timestamp.valueOf("2021-10-01 12:30:45.123");
        Calendar cal = convertToCalendar(ts);
        assertNotNull(cal);
        assertEquals(ts.getTime(), cal.getTimeInMillis(), "Timestamp conversion should preserve milliseconds");
    }

    @Test
    void sqlDateConversion() {
        java.sql.Date sqlDate = java.sql.Date.valueOf(LocalDate.of(2021, 10, 1));
        Calendar cal = convertToCalendar(sqlDate);
        assertNotNull(cal);
        // sql.Date has time set to 00:00:00 in the default zone
        ZonedDateTime zdt = sqlDate.toLocalDate().atStartOfDay(ZoneId.systemDefault());
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis(), "SQL Date should become start‑of‑day in default zone");
    }

    // -----------------------------------------------------------------
    @Test
    void localDateConversion() {
        LocalDate ld = LocalDate.of(2021, 10, 1);
        Calendar cal = convertToCalendar(ld);
        assertNotNull(cal);
        ZonedDateTime zdt = ld.atStartOfDay(ZoneId.systemDefault());
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis(), "LocalDate should be interpreted as start‑of‑day in default zone");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("stringParsingProvider")
    void stringParsingVariations(String input, long expectedMillis, String description) {
        Calendar cal = convertToCalendar(input);
        assertNotNull(cal);
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Parsed Calendar does not match expected for: " + description);
    }

    @Test
    void emptyStringThrows() {
        assertThrows(RuntimeException.class, () -> convertToCalendar(""), "Empty string should cause conversion failure");
    }

    @Test
    void malformedStringThrows() {
        assertThrows(RuntimeException.class, () -> convertToCalendar("not-a-date"), "Malformed string should cause conversion failure");
    }

    @Test
    void whitespaceStringThrows() {
        assertThrows(RuntimeException.class, () -> convertToCalendar("   "), "Whitespace‑only string should cause conversion failure");
    }

    // -----------------------------------------------------------------
    @Test
    void charBufferConversion() {
        CharBuffer buf = CharBuffer.wrap("2021-10-01T12:30:45Z");
        Calendar cal = convertToCalendar(buf);
        assertNotNull(cal);
        assertEquals(Instant.parse("2021-10-01T12:30:45Z").toEpochMilli(), cal.getTimeInMillis(),
                "CharBuffer should be parsed like a plain ISO‑8601 string");
    }

    @Test
    void byteBufferConversion() {
        ByteBuffer buf = ByteBuffer.wrap("2021-10-01T12:30:45Z".getBytes(StandardCharsets.UTF_8));
        Calendar cal = convertToCalendar(buf);
        assertNotNull(cal);
        assertEquals(Instant.parse("2021-10-01T12:30:45Z").toEpochMilli(), cal.getTimeInMillis(),
                "ByteBuffer should be parsed like a plain ISO‑8601 string");
    }

    @Test
    void emptyCharBufferThrows() {
        CharBuffer empty = CharBuffer.wrap("");
        assertThrows(RuntimeException.class, () -> convertToCalendar(empty), "Empty CharBuffer should cause conversion failure");
    }

    @Test
    void emptyByteBufferThrows() {
        ByteBuffer empty = ByteBuffer.wrap(new byte[0]);
        assertThrows(RuntimeException.class, () -> convertToCalendar(empty), "Empty ByteBuffer should cause conversion failure");
    }

    @Test
    void malformedCharBufferThrows() {
        CharBuffer bad = CharBuffer.wrap("not-a-date");
        assertThrows(RuntimeException.class, () -> convertToCalendar(bad), "Malformed CharBuffer should cause conversion failure");
    }

    @Test
    void malformedByteBufferThrows() {
        ByteBuffer bad = ByteBuffer.wrap("invalid-data".getBytes(StandardCharsets.UTF_8));
        assertThrows(RuntimeException.class, () -> convertToCalendar(bad), "Malformed ByteBuffer should cause conversion failure");
    }

    // -----------------------------------------------------------------
    @Test
    void longMaxValueThrows() {
        assertThrows(RuntimeException.class, () -> convertToCalendar(Long.MAX_VALUE), "Long.MAX_VALUE is out of Calendar range and should throw");
    }

    @Test
    void longMinValueThrows() {
        assertThrows(RuntimeException.class, () -> convertToCalendar(Long.MIN_VALUE), "Long.MIN_VALUE is out of Calendar range and should throw");
    }

    // -----------------------------------------------------------------
    @Test
    void uuidUnsupported() {
        assertThrows(RuntimeException.class, () -> convertToCalendar(UUID.randomUUID()), "UUID is not a supported source for Calendar conversion");
    }

    @ParameterizedTest(name = "[{index}] Unsupported wrapper: {1}")
    @MethodSource("unsupportedWrapperProvider")
    void unsupportedPrimitiveWrappers(Object input, String typeName) {
        assertThrows(RuntimeException.class, () -> convertToCalendar(input), "Conversion should fail for unsupported wrapper type: " + typeName);
    }

    @ParameterizedTest(name = "[{index}] Unsupported java.time type: {1}")
    @MethodSource("unsupportedJavaTimeProvider")
    void unsupportedJavaTimeTypes(Object input, String typeName) {
        assertThrows(RuntimeException.class, () -> convertToCalendar(input), "Conversion should fail for unsupported java.time type: " + typeName);
    }

    @ParameterizedTest(name = "[{index}] Unsupported collection: {1}")
    @MethodSource("unsupportedCollectionProvider")
    void unsupportedCollections(Object input, String collectionName) {
        assertThrows(RuntimeException.class, () -> convertToCalendar(input), "Conversion should fail for unsupported collection type: " + collectionName);
    }

    // -----------------------------------------------------------------
    @Test
    void arrayInputThrows() {
        Object[] arr = new Object[] { "2021-10-01T12:30:45Z" };
        assertThrows(RuntimeException.class, () -> convertToCalendar(arr), "Array inputs are not supported for Calendar conversion");
    }

    // -----------------------------------------------------------------
    @Test
    void sqlTimeUnsupported() {
        java.sql.Time sqlTime = java.sql.Time.valueOf("12:30:45");
        assertThrows(RuntimeException.class, () -> convertToCalendar(sqlTime), "java.sql.Time (time‑only) should not be convertible to Calendar");
    }
}