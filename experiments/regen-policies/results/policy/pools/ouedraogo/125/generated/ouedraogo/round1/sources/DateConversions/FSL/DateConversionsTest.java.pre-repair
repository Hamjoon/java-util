package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateConversionsTest {

    // Helper to create a mock Converter that always returns the supplied ZoneId
    private static Converter mockConverter(ZoneId zoneId) {
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(zoneId);
        return mockConverter;
    }

    // A fixed instant used for all tests – 2021-10-01T12:34:56.789Z
    private static final Instant FIXED_INSTANT = Instant.ofEpochMilli(1633096496789L);
    private static final Date FIXED_DATE = Date.from(FIXED_INSTANT);
    private static final ZoneId UTC = ZoneId.of("UTC");
    private static final Converter UTC_CONVERTER = mockConverter(UTC);

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime zdt = DateConversions.toZonedDateTime(FIXED_DATE, UTC_CONVERTER);
        ZonedDateTime expected = FIXED_INSTANT.atZone(UTC);
        assertEquals(expected, zdt);
    }

    @Test
    public void testToLong() {
        long millis = DateConversions.toLong(FIXED_DATE, UTC_CONVERTER);
        assertEquals(FIXED_DATE.getTime(), millis);
    }

    @Test
    public void testToDouble() {
        double seconds = DateConversions.toDouble(FIXED_DATE, UTC_CONVERTER);
        assertEquals(FIXED_DATE.getTime() / 1000.0, seconds, 0.000000001);
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = DateConversions.toSqlDate(FIXED_DATE, UTC_CONVERTER);
        assertEquals(FIXED_DATE.getTime(), sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Date date = DateConversions.toDate(FIXED_DATE, UTC_CONVERTER);
        assertEquals(FIXED_DATE, date);
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = DateConversions.toTimestamp(FIXED_DATE, UTC_CONVERTER);
        assertEquals(FIXED_DATE.getTime(), ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Calendar cal = DateConversions.toCalendar(FIXED_DATE, UTC_CONVERTER);
        assertEquals(FIXED_DATE.getTime(), cal.getTimeInMillis());
        // Calendar should be in the same zone as the converter (UTC)
        assertEquals(TimeZone.getTimeZone(UTC), cal.getTimeZone());
    }

    @Test
    public void testToBigDecimal() throws Exception {
        // Obtain the divisor used inside the implementation via reflection
        Class<?> bigDecConvClass = Class.forName("com.cedarsoftware.util.convert.BigDecimalConversions");
        java.lang.reflect.Field grandField = bigDecConvClass.getDeclaredField("GRAND");
        grandField.setAccessible(true);
        BigDecimal GRAND = (BigDecimal) grandField.get(null);

        BigDecimal bd = DateConversions.toBigDecimal(FIXED_DATE, UTC_CONVERTER);
        // Expected value according to the implementation
        BigDecimal expected = new BigDecimal(FIXED_DATE.getTime())
                .divide(GRAND, 9, RoundingMode.DOWN);
        assertEquals(expected, bd);
        // Scale must be exactly 9 as defined in the formatter
        assertEquals(9, bd.scale());
    }

    @Test
    public void testToInstantFromUtilDate() {
        Instant instant = DateConversions.toInstant(FIXED_DATE, UTC_CONVERTER);
        assertEquals(FIXED_INSTANT, instant);
    }

    @Test
    public void testToInstantFromSqlDate() {
        java.sql.Date sqlDate = new java.sql.Date(FIXED_DATE.getTime());
        Instant instant = DateConversions.toInstant(sqlDate, UTC_CONVERTER);
        // sqlDate is a subclass of java.util.Date, but the method creates a new Date internally
        assertEquals(FIXED_INSTANT, instant);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = DateConversions.toOffsetDateTime(FIXED_DATE, UTC_CONVERTER);
        OffsetDateTime expected = FIXED_INSTANT.atZone(UTC).toOffsetDateTime();
        assertEquals(expected, odt);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = DateConversions.toLocalDateTime(FIXED_DATE, UTC_CONVERTER);
        LocalDateTime expected = FIXED_INSTANT.atZone(UTC).toLocalDateTime();
        assertEquals(expected, ldt);
    }

    @Test
    public void testToLocalDate() {
        LocalDate ld = DateConversions.toLocalDate(FIXED_DATE, UTC_CONVERTER);
        LocalDate expected = FIXED_INSTANT.atZone(UTC).toLocalDate();
        assertEquals(expected, ld);
    }

    @Test
    public void testToLocalTime() {
        LocalTime lt = DateConversions.toLocalTime(FIXED_DATE, UTC_CONVERTER);
        LocalTime expected = FIXED_INSTANT.atZone(UTC).toLocalTime();
        assertEquals(expected, lt);
    }

    @Test
    public void testToBigInteger() throws Exception {
        // Retrieve the InstantConversions class and its toBigInteger method via reflection
        Class<?> instantConvClass = Class.forName("com.cedarsoftware.util.convert.InstantConversions");
        java.lang.reflect.Method toBigIntMethod = instantConvClass.getMethod("toBigInteger", Instant.class, Converter.class);
        // Expected value using the same static method
        BigInteger expected = (BigInteger) toBigIntMethod.invoke(null, FIXED_INSTANT, UTC_CONVERTER);

        BigInteger result = DateConversions.toBigInteger(FIXED_DATE, UTC_CONVERTER);
        assertEquals(expected, result);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong atomic = DateConversions.toAtomicLong(FIXED_DATE, UTC_CONVERTER);
        assertEquals(FIXED_DATE.getTime(), atomic.get());
    }

    @Test
    public void testSqlDateToString() {
        java.sql.Date sqlDate = new java.sql.Date(FIXED_DATE.getTime());
        String result = DateConversions.sqlDateToString(sqlDate, UTC_CONVERTER);
        // Expected string format: yyyy-MM-dd'T'HH:mm:ss.SSS+00:00 (UTC)
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter()
                .withZone(UTC);
        String expected = formatter.format(FIXED_INSTANT);
        assertEquals(expected, result);
    }

    @Test
    public void testToString() {
        String result = DateConversions.toString(FIXED_DATE, UTC_CONVERTER);
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter()
                .withZone(UTC);
        String expected = formatter.format(FIXED_INSTANT);
        assertEquals(expected, result);
    }

    @Test
    public void testToMap() {
        Map<String, Object> map = DateConversions.toMap(FIXED_DATE, UTC_CONVERTER);
        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, FIXED_INSTANT.atZone(UTC).toLocalDate().toString()),
                hasEntry(MapConversions.TIME, FIXED_INSTANT.atZone(UTC).toLocalTime().toString()),
                hasEntry(MapConversions.ZONE, UTC.toString()),
                hasEntry(MapConversions.EPOCH_MILLIS, FIXED_DATE.getTime())
        ));
        // Verify map size
        assertEquals(4, map.size());
    }
}
