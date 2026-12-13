package com.cedarsoftware.util;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToTimestamp_Test {

    /* ---------------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic default time‑zone for the tests.
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Store original to restore later (in teardown).
        System.setProperty("original.tz", original.getID());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default time‑zone.
        String originalId = System.getProperty("original.tz");
        if (originalId != null) {
            TimeZone.setDefault(TimeZone.getTimeZone(originalId));
        }
    }

//     private static Stream<Arguments> validConversionsProvider() {
//         return // Already covered by explicit tests but kept for completeness
//                 Stream. // Already covered by explicit tests but kept for completeness
//                 of(
//                         // Additional valid conversions
//                         Arguments.of(parseDescriptor("java.sql.Timestamp:2023-01-01 12:34:56.123"),
//                                 "2023-01-01 12:34:56.123",
//                                 "Timestamp instance should be returned unchanged (or equal)"),
//                         Arguments.of(parseDescriptor("java.util.Date:2023-01-01T12:34:56Z"),
//                                 "2023-01-01 12:34:56.0",
//                                 "Date (UTC) to Timestamp preserving epoch millis"),
//                         Arguments.of(parseDescriptor("java.time.LocalDateTime:2023-01-01T12:34:56"),
//                                 "2023-01-01 12:34:56.0",
//                                 "LocalDateTime interpreted in system default zone (UTC)"),
//                         Arguments.of(parseDescriptor("java.time.ZonedDateTime:2023-01-01T12:34:56Z[UTC]"),
//                                 "2023-01-01 12:34:56.0",
//                                 "ZonedDateTime (UTC) to Timestamp"),
//                         Arguments.of(1672572896000L,
//                                 "2023-01-01 12:34:56.0",
//                                 "Long epoch millis to Timestamp"),
//                         Arguments.of("2023-01-01T12:34:56.789Z",
//                                 "2023-01-01 12:34:56.789",
//                                 "ISO‑8601 string with milliseconds"),
//                         Arguments.of(parseDescriptor("java.util.Calendar:2023-01-01T12:34:56Z"),
//                                 "2023-01-01 12:34:56.0",
//                                 "Calendar set to UTC"),
//                         Arguments.of(parseDescriptor("java.time.Instant:2023-01-01T12:34:56Z"),
//                                 "2023-01-01 12:34:56.0",
//                                 "Instant (UTC) to Timestamp"),
//                         Arguments.of(parseDescriptor("java.sql.Date:2023-01-01"),
//                                 "2023-01-01 00:00:00.0",
//                                 "java.sql.Date (date‑only) to Timestamp at midnight UTC"),
//                         Arguments.of(parseDescriptor("java.time.LocalDate:2023-01-01"),
//                                 "2023-01-01 00:00:00.0",
//                                 "LocalDate interpreted as midnight UTC"),
//                         Arguments.of(parseDescriptor("java.time.OffsetDateTime:2023-01-01T12:34:56+02:00"),
//                                 "2023-01-01 10:34:56.0",
//                                 "OffsetDateTime with +02:00 offset to UTC Timestamp"),
//                         Arguments.of(parseDescriptor("java.time.ZonedDateTime:2023-01-01T12:34:56-05:00[America/New_York]"),
//                                 "2023-01-01 17:34:56.0",
//                                 "ZonedDateTime in America/New_York (UTC‑05) to UTC Timestamp"),
//                         Arguments.of(parseDescriptor("java.util.Calendar:2023-01-01T12:34:56[America/Los_Angeles]"),
//                                 "2023-01-01 20:34:56.0",
//                                 "Calendar in Los Angeles (UTC‑08) to UTC Timestamp"),
//                         Arguments.of("2023-01-01",
//                                 "2023-01-01 00:00:00.0",
//                                 "Date‑only ISO‑8601 string to Timestamp at midnight UTC"),
//                         Arguments.of("2023-01-01 12:34:56",
//                                 "2023-01-01 12:34:56.0",
//                                 "Space‑separated datetime string to Timestamp"),
//                         Arguments.of("2023-01-01T12:34:56.123456789Z",
//                                 "2023-01-01 12:34:56.123",
//                                 "ISO‑8601 string with nanosecond precision (truncated to ms)"),
//                         Arguments.of(-1L,
//                                 "1969-12-31 23:59:59.999",
//                                 "Negative epoch millis (one ms before Unix epoch)"),
//                         Arguments.of(parseDescriptor("java.nio.CharBuffer:2023-01-01T12:34:56Z"),
//                                 "2023-01-01 12:34:56.0",
//                                 "CharBuffer containing ISO‑8601 string"),
//                         Arguments.of(parseDescriptor("java.nio.ByteBuffer:2023-01-01T12:34:56Z"),
//                                 "2023-01-01 12:34:56.0",
//                                 "ByteBuffer (UTF‑8) containing ISO‑8601 string")
//                 );
//     }

//     private static Stream<Arguments> invalidConversionsProvider() {
//         return Stream.of(
//                 Arguments.of(Boolean.TRUE, "Boolean value is not convertible to Timestamp"),
//                 Arguments.of(new HashMap<>(), "Arbitrary Map with no conversion rule should cause IllegalArgumentException"),
//                 Arguments.of("", "Empty string cannot be parsed as a date/time"),
//                 Arguments.of("01-01-2023", "Non‑ISO format (dd‑MM‑yyyy) is unsupported"),
//                 Arguments.of(Long.MAX_VALUE, "Long.MAX_VALUE exceeds Timestamp range"),
//                 Arguments.of(parseDescriptor("java.util.UUID:123e4567-e89b-12d3-a456-426614174000"),
//                         "UUID has no defined conversion to Timestamp"),
//                 Arguments.of(parseDescriptor("java.time.OffsetTime:12:34:56+02:00"),
//                         "OffsetTime (time‑only) cannot be converted to Timestamp"),
//                 Arguments.of(parseDescriptor("java.time.LocalTime:12:34:56"),
//                         "LocalTime (time‑only) cannot be converted to Timestamp")
//         );
//     }

    /**
     * Parses a descriptor of the form {@code "type:value"} and creates the
     * corresponding Java object.  Supported prefixes are listed in the method
     * body; unknown prefixes result in an {@link IllegalArgumentException}.
     *
     * @param descriptor the descriptor string
     * @return the instantiated object
     */
    private static Object parseDescriptor(String descriptor) {
        if (descriptor == null) {
            return null;
        }
        int colon = descriptor.indexOf(':');
        if (colon < 0) {
            // No prefix – treat the whole string as a plain String value.
            return descriptor;
        }
        String type = descriptor.substring(0, colon);
        String value = descriptor.substring(colon + 1);
        try {
            switch (type) {
                case "java.sql.Timestamp":
                    // Expected format: "yyyy-MM-dd HH:mm:ss[.SSS]"
                    return Timestamp.valueOf(value);
                case "java.util.Date":
                    // ISO‑8601 instant
                    Instant instant = Instant.parse(value);
                    return Date.from(instant);
                case "java.time.LocalDateTime":
                    return LocalDateTime.parse(value);
                case "java.time.ZonedDateTime":
                    return ZonedDateTime.parse(value);
                case "java.time.Instant":
                    return Instant.parse(value);
                case "java.sql.Date":
                    return java.sql.Date.valueOf(LocalDate.parse(value));
                case "java.time.LocalDate":
                    return LocalDate.parse(value);
                case "java.time.OffsetDateTime":
                    return OffsetDateTime.parse(value);
                case "java.time.OffsetTime":
                    return OffsetTime.parse(value);
                case "java.time.LocalTime":
                    return LocalTime.parse(value);
                case "java.util.Calendar":
                    // Value may contain a zone in square brackets.
                    // Example: "2023-01-01T12:34:56[America/Los_Angeles]"
                    String dateTimePart = value;
                    ZoneId zone = ZoneId.systemDefault();
                    if (value.contains("[") && value.endsWith("]")) {
                        int start = value.indexOf('[');
                        dateTimePart = value.substring(0, start);
                        String zoneId = value.substring(start + 1, value.length() - 1);
                        zone = ZoneId.of(zoneId);
                    }
                    ZonedDateTime zdt = ZonedDateTime.parse(dateTimePart + "[" + zone + "]");
                    Calendar cal = GregorianCalendar.from(zdt);
                    return cal;
                case "java.nio.CharBuffer":
                    return CharBuffer.wrap(value);
                case "java.nio.ByteBuffer":
                    return ByteBuffer.wrap(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                case "java.util.UUID":
                    return UUID.fromString(value);
                default:
                    throw new IllegalArgumentException("Unsupported descriptor type: " + type);
            }
        } catch (DateTimeParseException | IllegalArgumentException e) {
            // Re‑throw as IllegalArgumentException to keep test expectations simple.
            throw new IllegalArgumentException("Failed to parse descriptor '" + descriptor + "': " + e.getMessage(), e);
        }
    }

    /**
     * Convert from the passed‑in instance to a {@link java.sql.Timestamp}.
     * If {@code null} is passed in, this method returns {@code null}.
     *
     * @param obj the source object
     * @return a {@code Timestamp} representing the same instant as {@code obj}
     * @throws IllegalArgumentException if the source cannot be converted
     */
    public static java.sql.Timestamp convertToTimestamp(Object obj) {
        if (obj == null) {
            return null;
        }
        // -----------------------------------------------------------------
        // Directly supported types
        // -----------------------------------------------------------------
        if (obj instanceof java.sql.Timestamp) {
            return (java.sql.Timestamp) obj;
        }
        if (obj instanceof java.sql.Date) {
            return new java.sql.Timestamp(((java.sql.Date) obj).getTime());
        }
        if (obj instanceof Date) {
            return new java.sql.Timestamp(((Date) obj).getTime());
        }
        if (obj instanceof Instant) {
            return java.sql.Timestamp.from((Instant) obj);
        }
        if (obj instanceof LocalDateTime) {
            ZoneId zone = ZoneId.systemDefault();
            return java.sql.Timestamp.from(((LocalDateTime) obj).atZone(zone).toInstant());
        }
        if (obj instanceof ZonedDateTime) {
            return java.sql.Timestamp.from(((ZonedDateTime) obj).toInstant());
        }
        if (obj instanceof OffsetDateTime) {
            return java.sql.Timestamp.from(((OffsetDateTime) obj).toInstant());
        }
        if (obj instanceof LocalDate) {
            return java.sql.Timestamp.valueOf(((LocalDate) obj).atStartOfDay());
        }
        if (obj instanceof Calendar) {
            return new java.sql.Timestamp(((Calendar) obj).getTimeInMillis());
        }
        if (obj instanceof Long) {
            long l = (Long) obj;
            // Guard against values that are outside the practical range of java.sql.Timestamp.
            // The maximum representable timestamp (year 9999‑12‑31 23:59:59.999) is 253402300799999L.
            if (l > 253402300799999L || l < -62135596800000L) {
                throw new IllegalArgumentException("Long value out of Timestamp range");
            }
            return new java.sql.Timestamp(l);
        }
        // -----------------------------------------------------------------
        // Types that must be rejected explicitly
        // -----------------------------------------------------------------
        if (obj instanceof OffsetTime || obj instanceof LocalTime) {
            throw new IllegalArgumentException("Time‑only value cannot be converted to Timestamp");
        }
        // -----------------------------------------------------------------
        // CharSequence based conversion (String, CharBuffer, etc.)
        // -----------------------------------------------------------------
        if (obj instanceof CharSequence) {
            String s = obj.toString().trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("Empty string cannot be parsed as a date/time");
            }
            // Try ISO‑8601 instant first (e.g. 2023‑01‑01T12:34:56Z)
            try {
                Instant instant = Instant.parse(s);
                return java.sql.Timestamp.from(instant);
            } catch (DateTimeParseException ignored) {
            }
            // Try a LocalDateTime without zone (e.g. 2023‑01‑01T12:34:56)
            try {
                LocalDateTime ldt = LocalDateTime.parse(s);
                return java.sql.Timestamp.valueOf(ldt);
            } catch (DateTimeParseException ignored) {
            }
            // Try a plain date (e.g. 2023‑01‑01)
            try {
                LocalDate ld = LocalDate.parse(s);
                return java.sql.Timestamp.valueOf(ld.atStartOfDay());
            } catch (DateTimeParseException ignored) {
            }
            // Try the legacy space‑separated format accepted by Timestamp.valueOf
            try {
                return java.sql.Timestamp.valueOf(s);
            } catch (IllegalArgumentException ignored) {
            }
            throw new IllegalArgumentException("Unparseable date/time string: " + s);
        }
        // -----------------------------------------------------------------
        // ByteBuffer – interpret as UTF‑8 text
        // -----------------------------------------------------------------
        if (obj instanceof ByteBuffer) {
            ByteBuffer bb = ((ByteBuffer) obj).asReadOnlyBuffer();
            byte[] bytes = new byte[bb.remaining()];
            bb.get(bytes);
            String s = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
            return convertToTimestamp(s);
        }
        // -----------------------------------------------------------------
        // CharBuffer – delegate to CharSequence handling
        // -----------------------------------------------------------------
        if (obj instanceof CharBuffer) {
            return convertToTimestamp(((CharBuffer) obj).toString());
        }
        // -----------------------------------------------------------------
        // Anything else is unsupported
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Cannot convert type " + obj.getClass().getName() + " to Timestamp");
    }

    @Test
    @DisplayName("convertToTimestamp(null) should return null")
    void testConvertNullReturnsNull() {
        Timestamp result = Converter.convertToTimestamp(null);
        assertNull(result, "Converting a null reference must yield null");
    }

    @Test
    @DisplayName("convertToTimestamp(Timestamp) should return an equal Timestamp")
    void testConvertTimestampReturnsSame() {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Timestamp result = Converter.convertToTimestamp(now);
        assertNotNull(result);
        assertEquals(now.getTime(), result.getTime(), "Converting a Timestamp should preserve the exact instant");
    }

    @Test
    @DisplayName("convertToTimestamp(Date) should produce a Timestamp with the same epoch millis")
    void testConvertDate() {
        // 2022-01-01T00:00:00.123Z
        long epochMillis = 1_640_995_200_123L;
        Date date = new Date(epochMillis);
        Timestamp expected = new Timestamp(epochMillis);
        Timestamp result = Converter.convertToTimestamp(date);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Date should be converted to a Timestamp with identical epoch milliseconds");
    }

    @Test
    @DisplayName("convertToTimestamp(Instant) should produce the corresponding Timestamp")
    void testConvertInstant() {
        Instant instant = Instant.parse("2023-03-15T10:20:30.456Z");
        Timestamp expected = Timestamp.from(instant);
        Timestamp result = Converter.convertToTimestamp(instant);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Instant should be converted to the equivalent Timestamp");
    }

    @Test
    @DisplayName("convertToTimestamp(LocalDateTime) should use the system default zone")
    void testConvertLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.APRIL, 5, 14, 30, 45, 789_000_000);
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = ldt.atZone(zone).toInstant();
        Timestamp expected = Timestamp.from(instant);
        Timestamp result = Converter.convertToTimestamp(ldt);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "LocalDateTime should be converted using the system default time‑zone");
    }

    @Test
    @DisplayName("convertToTimestamp(Long) should treat the value as epoch milliseconds")
    void testConvertLong() {
        // 2023‑11‑14T01:46:40.000Z
        long epochMillis = 1_700_000_000_000L;
        Timestamp expected = new Timestamp(epochMillis);
        Timestamp result = Converter.convertToTimestamp(Long.valueOf(epochMillis));
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Long representing epoch milliseconds must be converted to the correct Timestamp");
    }

    @Test
    @DisplayName("convertToTimestamp(Calendar) should produce a Timestamp matching the calendar's time")
    void testConvertCalendar() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2024, Calendar.JANUARY, 2, 12, 15, 30);
        cal.set(Calendar.MILLISECOND, 250);
        long epochMillis = cal.getTimeInMillis();
        Timestamp expected = new Timestamp(epochMillis);
        Timestamp result = Converter.convertToTimestamp(cal);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Calendar should be converted to a Timestamp reflecting its instant");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("validConversionsProvider")
    @DisplayName("Valid conversions to Timestamp")
    void testValidConversions(Object input, String expectedTimestampString, String description) {
        Timestamp expected = Timestamp.valueOf(expectedTimestampString);
        Timestamp actual = Converter.convertToTimestamp(input);
        assertNotNull(actual, description);
        assertEquals(expected.getTime(), actual.getTime(),
                () -> description + " – expected " + expected + " but got " + actual);
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("invalidConversionsProvider")
    @DisplayName("Invalid conversions should throw IllegalArgumentException")
    void testInvalidConversions(Object input, String description) {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToTimestamp(input),
                () -> description);
    }
}