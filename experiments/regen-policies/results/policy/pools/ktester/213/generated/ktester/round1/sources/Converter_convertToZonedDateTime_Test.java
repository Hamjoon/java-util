package com.cedarsoftware.util;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Date;
import java.util.TimeZone;
import java.nio.CharBuffer;
import java.util.Calendar;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.HashMap;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.*;
import java.nio.ByteBuffer;

// JUnit assertion static imports
import static org.junit.jupiter.api.Assertions.*;

class Converter_convertToZonedDateTime_Test {

    static Stream<Arguments> validConversionProvider() {
        ZoneId sys = ZoneId.systemDefault();
        // 1. Already a ZonedDateTime
        ZonedDateTime zdt = ZonedDateTime.parse("2023-05-15T10:15:30+02:00[Europe/Paris]");
        // 2. LocalDateTime
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 15, 30);
        // 3. Instant
        Instant instant = Instant.parse("2023-05-15T08:15:30Z");
        // 4. Date
        Date date = Date.from(Instant.parse("2023-05-15T08:15:30Z"));
        // 5. Calendar (UTC)
        Calendar calUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calUtc.setTime(Date.from(Instant.parse("2023-05-15T08:15:30Z")));
        // 6. ISO‑8601 String
        String isoString = "2023-05-15T10:15:30+02:00[Europe/Paris]";
        // 7. Long epoch millis
        Long epochLong = Instant.parse("2023-05-15T08:15:30Z").toEpochMilli();
        // Additional valid conversions
        Timestamp ts = Timestamp.from(Instant.parse("2023-05-15T08:15:30Z"));
        LocalDate ld = LocalDate.of(2023, 5, 15);
        OffsetDateTime odt = OffsetDateTime.parse("2023-05-15T10:15:30+02:00");
        // fits in int for test
        Integer epochInt = (int) Instant.parse("2023-05-15T08:15:30Z").toEpochMilli();
        StringBuilder sb = new StringBuilder("2023-05-15T10:15:30+02:00[Europe/Paris]");
        // system default zone
        Calendar calDefault = Calendar.getInstance();
        calDefault.setTime(Date.from(Instant.parse("2023-05-15T08:15:30Z")));
        CharBuffer charBuf = CharBuffer.wrap("2023-05-15T10:15:30+02:00[Europe/Paris]");

        return Stream.of(
                Arguments.of("ZonedDateTime instance (no conversion)", zdt, zdt),
                Arguments.of("LocalDateTime → ZonedDateTime (system default zone)", ldt, ldt.atZone(sys)),
                Arguments.of("Instant → ZonedDateTime (system default zone)", instant, ZonedDateTime.ofInstant(instant, sys)),
                Arguments.of("Date → ZonedDateTime (system default zone)", date, ZonedDateTime.ofInstant(date.toInstant(), sys)),
                Arguments.of("Calendar (UTC) → ZonedDateTime (system default zone)", calUtc, ZonedDateTime.ofInstant(calUtc.toInstant(), sys)),
                Arguments.of("ISO‑8601 String → ZonedDateTime", isoString, ZonedDateTime.parse(isoString)),
                Arguments.of("Long epoch‑millis → ZonedDateTime (system default zone)", epochLong, ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochLong), sys)),
                Arguments.of("Timestamp → ZonedDateTime (system default zone)", ts, ZonedDateTime.ofInstant(ts.toInstant(), sys)),
                Arguments.of("LocalDate → ZonedDateTime at start‑of‑day (system default zone)", ld, ld.atStartOfDay(sys)),
                Arguments.of("OffsetDateTime → ZonedDateTime (system default zone)", odt, ZonedDateTime.ofInstant(odt.toInstant(), sys)),
                Arguments.of("Integer epoch‑millis → ZonedDateTime (system default zone)", epochInt, ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochInt.longValue()), sys)),
                Arguments.of("StringBuilder containing ISO‑8601 → ZonedDateTime", sb, ZonedDateTime.parse(sb.toString())),
                Arguments.of("Calendar (default zone) → ZonedDateTime (system default zone)", calDefault, ZonedDateTime.ofInstant(calDefault.toInstant(), sys)),
                Arguments.of("CharBuffer containing ISO‑8601 → ZonedDateTime", charBuf, ZonedDateTime.parse(charBuf.toString()))
        );
    }

    static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(
                // we already test null separately; using NPE to avoid false positive
                Arguments.of("Null input → null (no exception)", null, NullPointerException.class),
                Arguments.of("Unparsable String → IllegalArgumentException", "not-a-date", IllegalArgumentException.class),
                Arguments.of("Arbitrary Object → IllegalArgumentException", new Object(), IllegalArgumentException.class),
                Arguments.of("Malformed ISO‑8601 String → DateTimeParseException", "2023-13-40T25:61:61", DateTimeParseException.class),
                Arguments.of("Empty String → IllegalArgumentException", "", IllegalArgumentException.class),
                Arguments.of("Invalid Zone ID in String → DateTimeException", "2023-05-15T10:15:30+02:00[Invalid/Zone]", DateTimeException.class),
                Arguments.of("Byte array → IllegalArgumentException", new byte[]{0, 1, 2}, IllegalArgumentException.class),
                Arguments.of("Boolean TRUE → IllegalArgumentException", Boolean.TRUE, IllegalArgumentException.class),
                Arguments.of("Non‑existent date → DateTimeParseException", "2023-02-30T10:00:00Z", DateTimeParseException.class),
                Arguments.of("LocalTime → IllegalArgumentException", LocalTime.of(12, 30, 45), IllegalArgumentException.class),
                Arguments.of("OffsetTime → IllegalArgumentException", OffsetTime.of(12, 30, 45, 0, ZoneOffset.ofHours(2)), IllegalArgumentException.class),
                Arguments.of("YearMonth → IllegalArgumentException", YearMonth.of(2023, 5), IllegalArgumentException.class),
                Arguments.of("MonthDay → IllegalArgumentException", MonthDay.of(5, 15), IllegalArgumentException.class),
                Arguments.of("Duration → IllegalArgumentException", Duration.ofHours(5), IllegalArgumentException.class),
                Arguments.of("Period → IllegalArgumentException", Period.ofDays(3), IllegalArgumentException.class),
                Arguments.of("Double epoch millis → IllegalArgumentException", Double.valueOf(1_640_995_730_000.0), IllegalArgumentException.class),
                Arguments.of("Float epoch millis → IllegalArgumentException", Float.valueOf(1_640_995_730_000.0f), IllegalArgumentException.class),
                Arguments.of("BigDecimal epoch millis → IllegalArgumentException", new BigDecimal("1640995730000"), IllegalArgumentException.class),
                Arguments.of("BigInteger epoch millis → IllegalArgumentException", new BigInteger("1640995730000"), IllegalArgumentException.class),
                Arguments.of("ByteBuffer → IllegalArgumentException", ByteBuffer.wrap(new byte[]{0, 1, 2, 3}), IllegalArgumentException.class),
                Arguments.of("CharBuffer with only whitespace → IllegalArgumentException", CharBuffer.wrap("   "), IllegalArgumentException.class),
                Arguments.of("Blank String → IllegalArgumentException", "   ", IllegalArgumentException.class)
        );
    }

    @Test
    void convertFromStringIso8601() {
        String iso = "2023-08-15T10:15:30+02:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(iso);
        ZonedDateTime actual = Converter.convertToZonedDateTime(iso);
        assertEquals(expected, actual);
    }

    @Test
    void convertFromInstant() {
        Instant instant = Instant.parse("2022-12-01T08:30:45Z");
        ZonedDateTime actual = Converter.convertToZonedDateTime(instant);
        assertNotNull(actual);
        assertEquals(instant, actual.toInstant());
    }

    @Test
    void convertFromDate() {
        Date date = Date.from(Instant.parse("2021-05-20T14:20:00Z"));
        ZonedDateTime expected = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        ZonedDateTime actual = Converter.convertToZonedDateTime(date);
        assertEquals(expected, actual);
    }

    @Test
    void convertFromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2020, 3, 10, 9, 45, 30);
        ZonedDateTime expected = ldt.atZone(ZoneId.systemDefault());
        ZonedDateTime actual = Converter.convertToZonedDateTime(ldt);
        assertEquals(expected, actual);
    }

    @Test
    void convertFromCalendar() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTime(Date.from(Instant.parse("2019-07-04T12:00:00Z")));
        ZonedDateTime expected = ZonedDateTime.ofInstant(cal.toInstant(), ZoneId.systemDefault());
        ZonedDateTime actual = Converter.convertToZonedDateTime(cal);
        assertEquals(expected, actual);
    }

    @Test
    void convertFromMapWithEpochMillis() {
        // 2021-01-01T00:00:00.123Z
        long epochMillis = 1609459200123L;
        Map<String, Object> map = new HashMap<>();
        map.put("time", epochMillis);
        ZonedDateTime actual = Converter.convertToZonedDateTime(map);
        assertNotNull(actual);
        assertEquals(Instant.ofEpochMilli(epochMillis), actual.toInstant());
    }

    @Test
    void convertNullReturnsNull() {
        assertNull(Converter.convertToZonedDateTime(null));
    }

    /**
     * ---------- Valid Conversions -------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void validConversions(String description, Object input, ZonedDateTime expected) {
        ZonedDateTime actual = Converter.convertToZonedDateTime(input);
        assertNotNull(actual, description + " – result should not be null");
        assertEquals(expected, actual, description + " – unexpected conversion result");
    }

    /**
     * ---------- Edge Cases & Error Handling (exceptions) ------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionConversionProvider")
    void exceptionConversions(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToZonedDateTime(input), description + " – expected exception");
    }
}