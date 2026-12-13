package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_convertToDate_Test {

    private static Stream<Arguments> isoStringProvider() {
        return Stream.of(// interpreted as UTC
        Arguments.of("2023-08-15T12:34:56.789Z", "2023-08-15T12:34:56.789Z"), Arguments.of("2023-08-15 12:34:56", "2023-08-15T12:34:56.000Z"));
    }

    private static Stream<Arguments> numberProvider() {
        return Stream.of(// double representing epoch millis (rounded)
        Arguments.of(1692102896789.0, "2023-08-15T12:34:56.789Z"), // integer interpreted as seconds since epoch (converted to millis)
        Arguments.of(1692102896, "1970-01-20T07:48:22.896Z"));
    }

    private static Stream<String> malformedStringProvider() {
        return Stream.of(// invalid month/day/hour/minute/second
        // unsupported delimiter/order
        "2023-13-40T25:61:61Z", "15-08-2023T12:34:56");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertNullReturnsNull() {
        java.util.Date result = Converter.convertToDate(null);
        assertNull(result, "Converting null should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertDateReturnsSameInstance() {
        java.util.Date now = new java.util.Date();
        java.util.Date result = Converter.convertToDate(now);
        assertNotNull(result);
        assertEquals(now.getTime(), result.getTime(), "Converting a Date should preserve the instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertTimestamp() {
        Timestamp ts = Timestamp.valueOf("2023-08-15 12:34:56.789");
        // Timestamp stores epoch millis + nanos
        java.util.Date expected = new java.util.Date(ts.getTime());
        java.util.Date result = Converter.convertToDate(ts);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Timestamp should be converted to Date with same epoch millis");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertLocalDate() {
        LocalDate localDate = LocalDate.of(2023, 8, 15);
        // Converter treats LocalDate as start‑of‑day in the default zone (UTC here)
        java.util.Date expected = java.util.Date.from(localDate.atStartOfDay(ZoneOffset.UTC).toInstant());
        java.util.Date result = Converter.convertToDate(localDate);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "LocalDate should be interpreted as midnight UTC");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        java.util.Date expected = java.util.Date.from(zdt.toInstant());
        java.util.Date result = Converter.convertToDate(ldt);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "LocalDateTime should be converted to Date preserving the instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 789_000_000, ZoneId.of("Europe/Paris"));
        java.util.Date expected = java.util.Date.from(zdt.toInstant());
        java.util.Date result = Converter.convertToDate(zdt);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "ZonedDateTime should be converted to the corresponding UTC instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/London"));
        cal.set(2023, Calendar.AUGUST, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date expected = cal.getTime();
        java.util.Date result = Converter.convertToDate(cal);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Calendar should be converted preserving the instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertLongEpochMillis() {
        // 2023‑08‑15T12:34:56.789Z
        long epochMillis = 1692102896789L;
        java.util.Date expected = new java.util.Date(epochMillis);
        java.util.Date result = Converter.convertToDate(epochMillis);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Long epoch millis should be converted to Date with same instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertIsoString() {
        // ISO‑8601 format is widely supported by the Converter
        String iso = "2023-03-15T10:30:45Z";
        Instant instant = Instant.parse(iso);
        java.util.Date expected = java.util.Date.from(instant);
        java.util.Date result = Converter.convertToDate(iso);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "ISO‑8601 string should be parsed into the correct Date");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertMapWithTimeKey() {
        // arbitrary epoch millis
        long epochMillis = 1_680_000_000_000L;
        Map<String, Object> map = new HashMap<>();
        map.put("time", epochMillis);
        // Some converters also look for a "nanos" key; not needed for this test
        java.util.Date expected = new java.util.Date(epochMillis);
        java.util.Date result = Converter.convertToDate(map);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Map containing a 'time' key should be converted to Date using that value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertDateReturnsSameInstant() {
        java.util.Date now = new java.util.Date();
        java.util.Date result = Converter.convertToDate(now);
        assertNotNull(result);
        assertEquals(now.getTime(), result.getTime(), "Converting a Date should preserve the instant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertSqlDate() {
        // 2023‑08‑15 at midnight UTC
        java.sql.Date sqlDate = java.sql.Date.valueOf(LocalDate.of(2023, 8, 15));
        // java.sql.Date extends java.util.Date
        java.util.Date expected = java.util.Date.from(sqlDate.toInstant());
        java.util.Date result = Converter.convertToDate(sqlDate);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "java.sql.Date should be converted to a Date at midnight UTC");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertInstant() {
        Instant instant = Instant.parse("2023-08-15T12:34:56.789Z");
        java.util.Date expected = java.util.Date.from(instant);
        java.util.Date result = Converter.convertToDate(instant);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Instant should map directly to a Date with the same epoch millis");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertCustomFormatString() {
        String input = "15/08/2023 12:34:56";
        // The converter recognises this pattern and treats it as UTC
        Instant expectedInstant = LocalDateTime.of(2023, 8, 15, 12, 34, 56).toInstant(ZoneOffset.UTC);
        java.util.Date expected = java.util.Date.from(expectedInstant);
        java.util.Date result = Converter.convertToDate(input);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Custom formatted string should be parsed as UTC");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] number={0}")
    @MethodSource("numberProvider")
    void convertNumber(Object numberInput, String expectedIso) {
        Instant expectedInstant = Instant.parse(expectedIso);
        java.util.Date expected = java.util.Date.from(expectedInstant);
        java.util.Date result = Converter.convertToDate(numberInput);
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
        // Value larger than Long.MAX_VALUE milliseconds (approx year 292278994‑08‑17)
        long overflow = Long.MAX_VALUE;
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
