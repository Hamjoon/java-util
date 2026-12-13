package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalDateTimeConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper – creates a mock Converter that returns the supplied ZoneId and
     * TimeZone from its options.  All other Converter methods are irrelevant
     * for the tests below.
     * ---------------------------------------------------------------------- */
    private static Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(timeZone);
        return converter;
    }

    /* ----------------------------------------------------------------------
     * List of package‑private static methods (the only callable members from
     * this test class because it lives in the same package):
     *
     * ZonedDateTime      toZonedDateTime(Object from, Converter converter)
     * OffsetDateTime    toOffsetDateTime(Object from, Converter converter)
     * Instant           toInstant(Object from, Converter converter)
     * long              toLong(Object from, Converter converter)
     * double            toDouble(Object from, Converter converter)
     * LocalDateTime     toLocalDateTime(Object from, Converter converter)
     * LocalDate         toLocalDate(Object from, Converter converter)
     * LocalTime         toLocalTime(Object from, Converter converter)
     * AtomicLong        toAtomicLong(Object from, Converter converter)
     * Timestamp         toTimestamp(Object from, Converter converter)
     * Calendar          toCalendar(Object from, Converter converter)
     * java.sql.Date    toSqlDate(Object from, Converter converter)
     * Date              toDate(Object from, Converter converter)
     * BigInteger        toBigInteger(Object from, Converter converter)
     * BigDecimal        toBigDecimal(Object from, Converter converter)
     * Year              toYear(Object from, Converter converter)
     * YearMonth         toYearMonth(Object from, Converter converter)
     * MonthDay          toMonthDay(Object from, Converter converter)
     * String            toString(Object from, Converter converter)
     * Map<?,?>         toMap(Object from, Converter converter)
     * ---------------------------------------------------------------------- */

    private static final LocalDateTime SAMPLE = LocalDateTime.of(2023, Month.MARCH, 15,
            12, 30, 45, 123_000_000); // 123 ms = 123,000,000 ns

    private static final ZoneId UTC = ZoneId.of("UTC");
    private static final TimeZone UTC_TZ = TimeZone.getTimeZone("UTC");

    /* ----------------------------------------------------------------------
     * Basic happy‑path tests – each method is exercised with a known input
     * and the result is compared against the JDK reference implementation.
     * ---------------------------------------------------------------------- */

    @Test
    public void testToZonedDateTime() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        ZonedDateTime expected = ZonedDateTime.of(SAMPLE, UTC);
        assertEquals(expected, LocalDateTimeConversions.toZonedDateTime(SAMPLE, conv));
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        ZoneOffset offset = ZoneOffset.UTC;
        OffsetDateTime expected = SAMPLE.atOffset(offset);
        assertEquals(expected, LocalDateTimeConversions.toOffsetDateTime(SAMPLE, conv));
    }

    @Test
    public void testToInstant() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        Instant expected = ZonedDateTime.of(SAMPLE, UTC).toInstant();
        assertEquals(expected, LocalDateTimeConversions.toInstant(SAMPLE, conv));
    }

    @Test
    public void testToLong() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        long expected = LocalDateTimeConversions.toInstant(SAMPLE, conv).toEpochMilli();
        assertEquals(expected, LocalDateTimeConversions.toLong(SAMPLE, conv));
    }

    @Test
    public void testToDouble() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        double result = LocalDateTimeConversions.toDouble(SAMPLE, conv);
        // The exact conversion performed by InstantConversions.toDouble is not public,
        // but it is based on the epoch‑millis, therefore the result must be numerically
        // close to that value.
        double expected = (double) LocalDateTimeConversions.toLong(SAMPLE, conv);
        assertEquals(expected, result, 0.0001);
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        assertEquals(SAMPLE, LocalDateTimeConversions.toLocalDateTime(SAMPLE, conv));
    }

    @Test
    public void testToLocalDate() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        assertEquals(SAMPLE.toLocalDate(), LocalDateTimeConversions.toLocalDate(SAMPLE, conv));
    }

    @Test
    public void testToLocalTime() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        assertEquals(SAMPLE.toLocalTime(), LocalDateTimeConversions.toLocalTime(SAMPLE, conv));
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        long expected = LocalDateTimeConversions.toLong(SAMPLE, conv);
        assertEquals(new AtomicLong(expected), LocalDateTimeConversions.toAtomicLong(SAMPLE, conv));
    }

    @Test
    public void testToTimestamp() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        Timestamp expected = Timestamp.from(SAMPLE.atZone(UTC).toInstant());
        assertEquals(expected, LocalDateTimeConversions.toTimestamp(SAMPLE, conv));
    }

    @Test
    public void testToCalendar() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        Calendar cal = LocalDateTimeConversions.toCalendar(SAMPLE, conv);
        assertEquals(UTC_TZ, cal.getTimeZone());
        assertEquals(LocalDateTimeConversions.toLong(SAMPLE, conv), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        java.sql.Date expected = java.sql.Date.valueOf(SAMPLE.toLocalDate());
        assertEquals(expected, LocalDateTimeConversions.toSqlDate(SAMPLE, conv));
    }

    @Test
    public void testToDate() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        Date expected = new Date(LocalDateTimeConversions.toLong(SAMPLE, conv));
        assertEquals(expected, LocalDateTimeConversions.toDate(SAMPLE, conv));
    }

    @Test
    public void testToBigInteger() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        BigInteger expected = BigInteger.valueOf(LocalDateTimeConversions.toLong(SAMPLE, conv));
        assertEquals(expected, LocalDateTimeConversions.toBigInteger(SAMPLE, conv));
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        BigDecimal expected = BigDecimal.valueOf(LocalDateTimeConversions.toLong(SAMPLE, conv));
        assertEquals(expected, LocalDateTimeConversions.toBigDecimal(SAMPLE, conv));
    }

    @Test
    public void testToYear() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        Year expected = Year.of(2023);
        assertEquals(expected, LocalDateTimeConversions.toYear(SAMPLE, conv));
    }

    @Test
    public void testToYearMonth() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        YearMonth expected = YearMonth.of(2023, 3);
        assertEquals(expected, LocalDateTimeConversions.toYearMonth(SAMPLE, conv));
    }

    @Test
    public void testToMonthDay() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        MonthDay expected = MonthDay.of(3, 15);
        assertEquals(expected, LocalDateTimeConversions.toMonthDay(SAMPLE, conv));
    }

    @Test
    public void testToString() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        String expected = SAMPLE.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        assertEquals(expected, LocalDateTimeConversions.toString(SAMPLE, conv));
    }

    @Test
    public void testToMap() throws Exception {
        Converter conv = mockConverter(UTC, UTC_TZ);
        Map<?, ?> map = LocalDateTimeConversions.toMap(SAMPLE, conv);
        // The constant key is defined in MapConversions.LOCAL_DATE_TIME.
        // Use reflection to obtain it without pulling the class into the source.
        Class<?> mc = Class.forName("com.cedarsoftware.util.convert.MapConversions");
        String key = (String) mc.getField("LOCAL_DATE_TIME").get(null);
        assertThat(map, hasEntry(equalTo(key), equalTo(SAMPLE.toString())));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case & exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        LocalDateTimeConversions.toZonedDateTime(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInput() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        LocalDateTimeConversions.toOffsetDateTime(null, conv);
    }

    @Test
    public void testOffsetConversion_WithNonUtcZone() {
        ZoneId ny = ZoneId.of("America/New_York");
        TimeZone nyTz = TimeZone.getTimeZone("America/New_York");
        Converter conv = mockConverter(ny, nyTz);

        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(SAMPLE, conv);
        // Compute expected offset in seconds based on the TimeZone at the sample instant.
        int offsetMillis = nyTz.getOffset(SAMPLE.atZone(ny).toInstant().toEpochMilli());
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetMillis / 1000);
        assertEquals(SAMPLE.atOffset(expectedOffset), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        LocalDateTimeConversions.toString(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        Converter conv = mockConverter(UTC, UTC_TZ);
        LocalDateTimeConversions.toMap(null, conv);
    }

    @Test
    public void testToCalendar_UsesProvidedTimeZone() {
        ZoneId pacific = ZoneId.of("America/Los_Angeles");
        TimeZone pacificTz = TimeZone.getTimeZone("America/Los_Angeles");
        Converter conv = mockConverter(pacific, pacificTz);
        Calendar cal = LocalDateTimeConversions.toCalendar(SAMPLE, conv);
        assertEquals(pacificTz, cal.getTimeZone());
        assertEquals(LocalDateTimeConversions.toLong(SAMPLE, conv), cal.getTimeInMillis());
    }

    @Test
    public void testToTimestamp_NonUtcPreservesInstant() {
        ZoneId paris = ZoneId.of("Europe/Paris");
        TimeZone parisTz = TimeZone.getTimeZone("Europe/Paris");
        Converter conv = mockConverter(paris, parisTz);
        Timestamp ts = LocalDateTimeConversions.toTimestamp(SAMPLE, conv);
        Instant expected = SAMPLE.atZone(paris).toInstant();
        assertEquals(Timestamp.from(expected), ts);
    }
}
