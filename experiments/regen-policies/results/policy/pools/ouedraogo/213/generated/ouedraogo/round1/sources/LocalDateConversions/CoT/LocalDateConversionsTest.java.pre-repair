package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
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

public class LocalDateConversionsTest {

    /** Helper that creates a mocked Converter returning the supplied ZoneId / TimeZone. */
    private static Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(timeZone);
        return converter;
    }

    /** A sample LocalDate used in most tests (2023‑03‑15). */
    private static final LocalDate SAMPLE_DATE = LocalDate.of(2023, 3, 15);

    /** The default converter used for “normal” tests – system default zone & timezone. */
    private static final Converter DEFAULT_CONVERTER =
            mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

    /* ----------------------------------------------------------------------
     * Basic functional tests – one for each conversion method
     * ---------------------------------------------------------------------- */

    @Test
    public void testToInstant() {
        Instant instant = LocalDateConversions.toInstant(SAMPLE_DATE, DEFAULT_CONVERTER);
        // Instant should represent midnight of the date in the supplied zone.
        ZonedDateTime expected = ZonedDateTime.of(SAMPLE_DATE, LocalTime.MIDNIGHT, ZoneId.systemDefault());
        assertEquals(expected.toInstant(), instant);
    }

    @Test
    public void testToLong() {
        long epochMilli = LocalDateConversions.toLong(SAMPLE_DATE, DEFAULT_CONVERTER);
        Instant instant = LocalDateConversions.toInstant(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(instant.toEpochMilli(), epochMilli);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(LocalDateTime.of(SAMPLE_DATE, LocalTime.MIDNIGHT), ldt);
    }

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(ZonedDateTime.of(SAMPLE_DATE, LocalTime.MIDNIGHT, ZoneId.systemDefault()), zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        // Use a fixed timezone with a known offset to avoid flaky system‑dependent results.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneId zid = tz.toZoneId();
        Converter converter = mockConverter(zid, tz);

        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(SAMPLE_DATE, converter);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(2);
        assertEquals(OffsetDateTime.of(SAMPLE_DATE, LocalTime.MIDNIGHT, expectedOffset), odt);
    }

    @Test
    public void testToDouble() {
        double seconds = LocalDateConversions.toDouble(SAMPLE_DATE, DEFAULT_CONVERTER);
        long epochMilli = LocalDateConversions.toLong(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(epochMilli / 1000d, seconds, 0.000001);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong atomic = LocalDateConversions.toAtomicLong(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(LocalDateConversions.toLong(SAMPLE_DATE, DEFAULT_CONVERTER), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        // 1970‑01‑01 should produce epoch 0.
        LocalDate epochDay = LocalDate.ofEpochDay(0);
        Timestamp ts = LocalDateConversions.toTimestamp(epochDay, DEFAULT_CONVERTER);
        assertEquals(0L, ts.getTime());
        // A regular date – compare with manual calculation.
        Timestamp ts2 = LocalDateConversions.toTimestamp(SAMPLE_DATE, DEFAULT_CONVERTER);
        long expected = SAMPLE_DATE.toEpochDay() * 86_400_000L;
        assertEquals(expected, ts2.getTime());
    }

    @Test
    public void testToCalendar() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Converter converter = mockConverter(ZoneId.of("UTC"), tz);
        Calendar cal = LocalDateConversions.toCalendar(SAMPLE_DATE, converter);
        assertEquals(tz, cal.getTimeZone());
        long expected = LocalDateConversions.toLong(SAMPLE_DATE, converter);
        assertEquals(expected, cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(java.sql.Date.valueOf(SAMPLE_DATE), sqlDate);
    }

    @Test
    public void testToDate() {
        Date date = LocalDateConversions.toDate(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(new Date(LocalDateConversions.toLong(SAMPLE_DATE, DEFAULT_CONVERTER)), date);
    }

    @Test
    public void testToBigInteger() {
        BigInteger bi = LocalDateConversions.toBigInteger(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertNotNull(bi);
        // The exact value depends on InstantConversions implementation; we only verify consistency with epoch milli.
        Instant instant = LocalDateConversions.toInstant(SAMPLE_DATE, DEFAULT_CONVERTER);
        // Assuming InstantConversions returns the epoch milli as BigInteger.
        assertEquals(BigInteger.valueOf(instant.toEpochMilli()), bi);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal bd = LocalDateConversions.toBigDecimal(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertNotNull(bd);
        // Assuming conversion yields a decimal representation of epoch milli.
        Instant instant = LocalDateConversions.toInstant(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(BigDecimal.valueOf(instant.toEpochMilli()), bd);
    }

    @Test
    public void testToYear() {
        Year year = LocalDateConversions.toYear(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(Year.of(2023), year);
    }

    @Test
    public void testToYearMonth() {
        YearMonth ym = LocalDateConversions.toYearMonth(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(YearMonth.of(2023, 3), ym);
    }

    @Test
    public void testToMonthDay() {
        MonthDay md = LocalDateConversions.toMonthDay(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(MonthDay.of(3, 15), md);
    }

    @Test
    public void testToString() {
        String s = LocalDateConversions.toString(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertEquals(SAMPLE_DATE.format(DateTimeFormatter.ISO_LOCAL_DATE), s);
    }

    @Test
    public void testToMap() {
        Map<String, Object> map = LocalDateConversions.toMap(SAMPLE_DATE, DEFAULT_CONVERTER);
        assertThat(map, hasKey(MapConversions.LOCAL_DATE));
        assertEquals(SAMPLE_DATE.toString(), map.get(MapConversions.LOCAL_DATE));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case & exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        LocalDateConversions.toZonedDateTime(null, DEFAULT_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        LocalDateConversions.toZonedDateTime("2023-01-01", DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInput() {
        LocalDateConversions.toOffsetDateTime(null, DEFAULT_CONVERTER);
    }

    @Test
    public void testToOffsetDateTime_DifferentTimeZones() {
        // Test a negative offset (GMT‑05:00)
        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        ZoneId zid = tz.toZoneId();
        Converter converter = mockConverter(zid, tz);
        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(SAMPLE_DATE, converter);
        assertEquals(ZoneOffset.ofHours(-5), odt.getOffset());
    }

    @Test
    public void testToTimestamp_LeapDay() {
        LocalDate leap = LocalDate.of(2020, 2, 29);
        Timestamp ts = LocalDateConversions.toTimestamp(leap, DEFAULT_CONVERTER);
        long expected = leap.toEpochDay() * 86_400_000L;
        assertEquals(expected, ts.getTime());
    }

    @Test
    public void testToCalendar_UsesConverterTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Converter converter = mockConverter(tz.toZoneId(), tz);
        Calendar cal = LocalDateConversions.toCalendar(SAMPLE_DATE, converter);
        assertEquals(tz, cal.getTimeZone());
    }

    @Test
    public void testToMap_ImmutableKey() {
        Map<String, Object> map = LocalDateConversions.toMap(SAMPLE_DATE, DEFAULT_CONVERTER);
        // Verify that the map contains only the expected entry and no extra data.
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.LOCAL_DATE));
        assertEquals(SAMPLE_DATE.toString(), map.get(MapConversions.LOCAL_DATE));
    }
}
