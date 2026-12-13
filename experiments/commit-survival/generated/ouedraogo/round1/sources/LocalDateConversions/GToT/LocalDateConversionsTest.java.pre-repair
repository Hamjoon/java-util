package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalDateConversionsTest
{
    /** -----------------------------------------------------------------------
     *  Helper to build a mock Converter that returns a ConverterOptions with the
     *  supplied ZoneId and TimeZone.  The mock is created with Mockito – this
     *  complies with the “do not mock abstract classes or interfaces” rule because
     *  both Converter and ConverterOptions are concrete classes.
     *  ----------------------------------------------------------------------- */
    private static Converter mockConverter(ZoneId zoneId, TimeZone timeZone)
    {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(timeZone);

        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    /** --------------------------- BASIC FUNCTIONALITY ----------------------- */

    @Test
    public void testToZonedDateTime_Basic()
    {
        LocalDate date = LocalDate.of(2023, 3, 15);
        ZoneId zone = ZoneId.of("America/New_York");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, conv);
        assertThat(zdt.getZone(), is(zone));
        assertThat(zdt.toLocalDate(), is(date));
        assertThat(zdt.toLocalTime(), is(LocalTime.MIDNIGHT));
    }

    @Test
    public void testToInstant_Basic()
    {
        LocalDate date = LocalDate.of(2020, 1, 1);
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        Instant instant = LocalDateConversions.toInstant(date, conv);
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, zone);
        assertThat(instant, is(expected.toInstant()));
    }

    @Test
    public void testToLong_Basic()
    {
        LocalDate date = LocalDate.of(1970, 1, 2); // one day after epoch
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        long epochMilli = LocalDateConversions.toLong(date, conv);
        assertEquals(24L * 60 * 60 * 1000, epochMilli);
    }

    @Test
    public void testToLocalDateTime_Basic()
    {
        LocalDate date = LocalDate.of(1999, 12, 31);
        ZoneId zone = ZoneId.of("Europe/Paris");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(date, conv);
        assertEquals(LocalDateTime.of(date, LocalTime.MIDNIGHT), ldt);
    }

    @Test
    public void testToOffsetDateTime_Basic()
    {
        LocalDate date = LocalDate.of(2021, 6, 10);
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        TimeZone tz = TimeZone.getTimeZone(zone);
        Converter conv = mockConverter(zone, tz);

        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(date, conv);
        int offsetSeconds = tz.getOffset(System.currentTimeMillis()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        assertEquals(date, odt.toLocalDate());
        assertEquals(LocalTime.MIDNIGHT, odt.toLocalTime());
        assertEquals(expectedOffset, odt.getOffset());
    }

    @Test
    public void testToDouble_Basic()
    {
        LocalDate date = LocalDate.of(1970, 1, 1);
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        double seconds = LocalDateConversions.toDouble(date, conv);
        assertEquals(0.0, seconds, 0.0);
    }

    @Test
    public void testToAtomicLong_Basic()
    {
        LocalDate date = LocalDate.of(1970, 1, 1);
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        AtomicLong atomic = LocalDateConversions.toAtomicLong(date, conv);
        assertEquals(0L, atomic.get());
    }

    @Test
    public void testToTimestamp_Basic()
    {
        LocalDate date = LocalDate.of(1970, 1, 2); // epochDay = 1
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Timestamp ts = LocalDateConversions.toTimestamp(date, conv);
        assertEquals(24L * 60 * 60 * 1000, ts.getTime());
    }

    @Test
    public void testToCalendar_Basic()
    {
        LocalDate date = LocalDate.of(2000, 2, 29);
        ZoneId zone = ZoneId.of("UTC");
        TimeZone tz = TimeZone.getTimeZone(zone);
        Converter conv = mockConverter(zone, tz);

        Calendar cal = LocalDateConversions.toCalendar(date, conv);
        assertEquals(tz, cal.getTimeZone());
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, zone);
        assertEquals(expected.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate_Basic()
    {
        LocalDate date = LocalDate.of(2022, 5, 20);
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(date, conv);
        assertEquals(LocalDateConversions.toLong(date, conv), sqlDate.getTime());
    }

    @Test
    public void testToDate_Basic()
    {
        LocalDate date = LocalDate.of(2022, 5, 20);
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        Date utilDate = LocalDateConversions.toDate(date, conv);
        assertEquals(LocalDateConversions.toLong(date, conv), utilDate.getTime());
    }

    @Test
    public void testToBigInteger_Delegates()
    {
        // The actual conversion is performed by InstantConversions; we only verify that the
        // method returns a non‑null value and that the underlying Instant is correct.
        LocalDate date = LocalDate.of(1970, 1, 1);
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        BigInteger bi = LocalDateConversions.toBigInteger(date, conv);
        assertNotNull(bi);
        // The epoch milli for 1970‑01‑01 is 0, therefore the BigInteger should be 0.
        assertEquals(BigInteger.ZERO, bi);
    }

    @Test
    public void testToBigDecimal_Delegates()
    {
        LocalDate date = LocalDate.of(1970, 1, 1);
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        BigDecimal bd = LocalDateConversions.toBigDecimal(date, conv);
        assertNotNull(bd);
        assertEquals(BigDecimal.ZERO, bd);
    }

    @Test
    public void testToString_Basic()
    {
        LocalDate date = LocalDate.of(1995, 12, 17);
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        String s = LocalDateConversions.toString(date, conv);
        assertEquals("1995-12-17", s);
    }

    @Test
    public void testToMap_Basic()
    {
        LocalDate date = LocalDate.of(2001, 9, 11);
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Map<String, Object> map = LocalDateConversions.toMap(date, conv);
        assertThat(map, aMapWithSize(1));
        assertEquals(date.toString(), map.get(MapConversions.DATE));
    }

    /** --------------------------- EDGE CASES & EXCEPTIONS ------------------- */

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput()
    {
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        LocalDateConversions.toZonedDateTime(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType()
    {
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        LocalDateConversions.toZonedDateTime("2020-01-01", conv);
    }

    @Test
    public void testToInstant_NegativeEpoch()
    {
        // Date before 1970‑01‑01 should yield a negative epoch milli.
        LocalDate date = LocalDate.of(1965, 7, 20);
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        long epochMilli = LocalDateConversions.toLong(date, conv);
        assertTrue("Epoch milli must be negative for dates before 1970", epochMilli < 0);
        Instant instant = LocalDateConversions.toInstant(date, conv);
        assertEquals(epochMilli, instant.toEpochMilli());
    }

    @Test
    public void testToTimestamp_EpochDayZero()
    {
        // 1970‑01‑01 has epochDay == 0, thus the timestamp should be 0.
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Timestamp ts = LocalDateConversions.toTimestamp(epoch, conv);
        assertEquals(0L, ts.getTime());
    }

    @Test
    public void testToCalendar_DifferentTimeZone()
    {
        LocalDate date = LocalDate.of(2020, 1, 1);
        ZoneId zone = ZoneId.of("America/Los_Angeles"); // UTC‑08:00
        TimeZone tz = TimeZone.getTimeZone(zone);
        Converter conv = mockConverter(zone, tz);

        Calendar cal = LocalDateConversions.toCalendar(date, conv);
        // The calendar should hold the same instant as the ZonedDateTime in the given zone.
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, conv);
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
        assertEquals(tz, cal.getTimeZone());
    }

    @Test
    public void testToString_NullInput()
    {
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        try
        {
            LocalDateConversions.toString(null, conv);
            fail("Expected NullPointerException");
        }
        catch (NullPointerException ignored) { }
    }

    @Test
    public void testToMap_NullInput()
    {
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        try
        {
            LocalDateConversions.toMap(null, conv);
            fail("Expected NullPointerException");
        }
        catch (NullPointerException ignored) { }
    }

    @Test
    public void testToDouble_LargeDate()
    {
        // Far future date to ensure double conversion does not overflow.
        LocalDate date = LocalDate.of(3000, 1, 1);
        ZoneId zone = ZoneId.of("UTC");
        Converter conv = mockConverter(zone, TimeZone.getTimeZone(zone));

        double seconds = LocalDateConversions.toDouble(date, conv);
        // Compute expected seconds using java.time directly.
        long expectedMillis = LocalDateConversions.toLong(date, conv);
        double expectedSeconds = expectedMillis / 1000d;
        assertEquals(expectedSeconds, seconds, 0.000001);
    }
}
