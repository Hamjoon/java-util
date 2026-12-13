package com.cedarsoftware.util;

import java.sql.Timestamp;
import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Converter_convertToDate_Test {

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> isoStringProvider() {
        // interpreted as UTC
        return Stream.of(Arguments.of("2023-08-15T12:34:56.789Z", "2023-08-15T12:34:56.789Z"), Arguments.of("2023-08-15 12:34:56", "2023-08-15T12:34:56.000Z"));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> numberProvider() {
        // double representing epoch millis (rounded)
        // integer interpreted as seconds since epoch (converted to millis)
        return Stream.of(Arguments.of(1692102896789.0, "2023-08-15T12:34:56.789Z"), Arguments.of(1692102896L, "1970-01-20T07:48:22.896Z"));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<String> malformedStringProvider() {
        // invalid month/day/hour/minute/second or unsupported delimiter/order
        return Stream.of("2023-13-40T25:61:61Z", "15-08-2023T12:34:56");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertNullReturnsNull() {
        Date result = Converter.convertToDate(null);
        assertNull(result, "Converting null should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertDateReturnsSameInstance() {
        Date now = new Date();
        Date result = Converter.convertToDate(now);
        assertNotNull(result);
        assertEquals(now.getTime(), result.getTime(), "Converting a Date should preserve the instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertTimestamp() {
        Timestamp ts = Timestamp.valueOf("2023-08-15 12:34:56.789");
        Date expected = new Date(ts.getTime());
        Date result = Converter.convertToDate(ts);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Timestamp should be converted to Date with same epoch millis");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertLocalDate() {
        LocalDate localDate = LocalDate.of(2023, 8, 15);
        Date expected = Date.from(localDate.atStartOfDay(ZoneOffset.UTC).toInstant());
        Date result = Converter.convertToDate(localDate);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "LocalDate should be interpreted as midnight UTC");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        Date expected = Date.from(zdt.toInstant());
        Date result = Converter.convertToDate(ldt);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "LocalDateTime should be converted to Date preserving the instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 789_000_000, ZoneId.of("Europe/Paris"));
        Date expected = Date.from(zdt.toInstant());
        Date result = Converter.convertToDate(zdt);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "ZonedDateTime should be converted to the corresponding UTC instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/London"));
        cal.set(2023, Calendar.AUGUST, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        Date expected = cal.getTime();
        Date result = Converter.convertToDate(cal);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Calendar should be converted preserving the instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertLongEpochMillis() {
        // 2023‑08‑15T12:34:56.789Z
        long epochMillis = 1692102896789L;
        Date expected = new Date(epochMillis);
        Date result = Converter.convertToDate(epochMillis);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Long epoch millis should be converted to Date with same instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertIsoString() {
        String iso = "2023-03-15T10:30:45Z";
        Instant instant = Instant.parse(iso);
        Date expected = Date.from(instant);
        Date result = Converter.convertToDate(iso);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "ISO‑8601 string should be parsed into the correct Date");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertMapWithTimeKey() {
        long epochMillis = 1_680_000_000_000L;
        Map<String, Object> map = new HashMap<>();
        map.put("time", epochMillis);
        Date expected = new Date(epochMillis);
        Date result = Converter.convertToDate(map);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Map containing a 'time' key should be converted to Date using that value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertSqlDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf(LocalDate.of(2023, 8, 15));
        Date expected = Date.from(sqlDate.toInstant());
        Date result = Converter.convertToDate(sqlDate);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "java.sql.Date should be converted to a Date at midnight UTC");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertInstant() {
        Instant instant = Instant.parse("2023-08-15T12:34:56.789Z");
        Date expected = Date.from(instant);
        Date result = Converter.convertToDate(instant);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Instant should map directly to a Date with the same epoch millis");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertCustomFormatString() {
        String input = "15/08/2023 12:34:56";
        Instant expectedInstant = LocalDateTime.of(2023, 8, 15, 12, 34, 56).toInstant(ZoneOffset.UTC);
        Date expected = Date.from(expectedInstant);
        Date result = Converter.convertToDate(input);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Custom formatted string should be parsed as UTC");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] number={0}")
    @MethodSource("numberProvider")
    void convertNumber(Object numberInput, String expectedIso) {
        Instant expectedInstant = Instant.parse(expectedIso);
        Date expected = Date.from(expectedInstant);
        Date result = Converter.convertToDate(numberInput);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), () -> "Numeric input '" + numberInput + "' should be converted to the correct Date");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertUnsupportedObject() {
        Map<String, Object> unsupported = Map.of("some", "object");
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToDate(unsupported), "Unsupported source type should trigger IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] malformed=''{0}''")
    @MethodSource("malformedStringProvider")
    void convertMalformedString(String malformed) {
        assertThrows(DateTimeParseException.class, () -> Converter.convertToDate(malformed), "Malformed date string should cause DateTimeParseException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertEmptyString() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToDate(""), "Empty string should result in IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertNumericOverflow() {
        // Use a value that will overflow when interpreted as seconds → millis
        // seconds that overflow when *1000
        long overflow = Long.MAX_VALUE / 1_000 + 1;
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToDate(overflow), "Numeric overflow should trigger IllegalArgumentException");
    }

    @Test
    void convertNaNString() {
        assertThrows(NumberFormatException.class, () -> Converter.convertToDate("NaN"), "String \"NaN\" should cause NumberFormatException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertBooleanWrapper() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToDate(Boolean.TRUE), "Boolean values have no conversion to Date");
    }

    @Test
    void convertHugeDouble() {
        // far outside epoch‑millis range
        double huge = 1.0e+40;
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToDate(huge), "Out‑of‑range double should be rejected");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertCharBuffer() {
        CharBuffer cb = CharBuffer.wrap("2023-08-15T12:34:56Z");
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToDate(cb), "CharBuffer is not supported for Date conversion");
    }

    @Test
    void convertByteBuffer() {
        ByteBuffer bb = ByteBuffer.allocate(8);
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToDate(bb), "ByteBuffer is not supported for Date conversion");
    }
}
