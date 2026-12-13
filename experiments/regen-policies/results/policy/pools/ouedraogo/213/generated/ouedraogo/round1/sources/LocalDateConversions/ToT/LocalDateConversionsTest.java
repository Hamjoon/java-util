package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link LocalDateConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical conversions for a normal {@code LocalDate} (2023‑03‑15).</li>
 *   <li>Edge‑case handling such as {@code null} inputs.</li>
 *   <li>Timezone‑specific behaviour for {@code ZonedDateTime} and {@code OffsetDateTime}.</li>
 *   <li>Numeric conversions (long, double, {@code AtomicLong}, {@code BigInteger}, {@code BigDecimal}).</li>
 *   <li>SQL/Date related conversions.</li>
 *   <li>Map representation.</li>
 * </ul>
 *
 * No external libraries other than JUnit‑4, Hamcrest and Mockito (inline mocking for final classes) are used.
 */
public class LocalDateConversionsTest {

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    /**
     * Creates a {@link Converter} mock that returns a {@link ConverterOptions}
     * with the supplied {@link ZoneId} and {@link TimeZone}.
     */
    private static Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(timeZone);
        return converter;
    }

    /**
     * Returns a {@link Converter} mock that uses UTC for both {@code ZoneId}
     * and {@code TimeZone}.
     */
    private static Converter utcConverter() {
        return mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
    }

    // -----------------------------------------------------------------------
    // Tests for each conversion method
    // -----------------------------------------------------------------------

    @Test
    public void testToInstant_Typical() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        Converter converter = utcConverter();

        Instant result = LocalDateConversions.toInstant(date, converter);
        // 2023‑03‑15T00:00:00Z
        Instant expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, ZoneId.of("UTC")).toInstant();
        assertEquals(expected, result);
    }

    @Test
    public void testToInstant_NullInput() {
        Converter converter = utcConverter();
        try {
            LocalDateConversions.toInstant(null, converter);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testToLong_Typical() {
        LocalDate date = LocalDate.of(2020, 1, 1);
        Converter converter = utcConverter();

        long result = LocalDateConversions.toLong(date, converter);
        long expected = LocalDateConversions.toInstant(date, converter).toEpochMilli();
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalDateTime_Typical() {
        LocalDate date = LocalDate.of(1999, 12, 31);
        Converter converter = utcConverter();

        LocalDateTime result = LocalDateConversions.toLocalDateTime(date, converter);
        LocalDateTime expected = LocalDateTime.of(date, LocalTime.MIDNIGHT);
        assertEquals(expected, result);
    }

    @Test
    public void testToZonedDateTime_Typical() {
        LocalDate date = LocalDate.of(2005, 5, 5);
        ZoneId zone = ZoneId.of("America/New_York");
        Converter converter = mockConverter(zone, TimeZone.getTimeZone("America/New_York"));

        ZonedDateTime result = LocalDateConversions.toZonedDateTime(date, converter);
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, zone);
        assertEquals(expected, result);
    }

    @Test
    public void testToOffsetDateTime_Typical() {
        LocalDate date = LocalDate.of(2010, 6, 1);
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris"); // UTC+2 in summer
        Converter converter = mockConverter(ZoneId.of("Europe/Paris"), tz);

        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(date, converter);
        int offsetSeconds = tz.getOffset(date.atStartOfDay(ZoneId.of("Europe/Paris")).toInstant().toEpochMilli()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        OffsetDateTime expected = OffsetDateTime.of(date, LocalTime.MIDNIGHT, expectedOffset);
        assertEquals(expected, result);
    }

    @Test
    public void testToDouble_Typical() {
        LocalDate date = LocalDate.of(1970, 1, 2); // one day after epoch
        Converter converter = utcConverter();

        double result = LocalDateConversions.toDouble(date, converter);
        double expected = LocalDateConversions.toInstant(date, converter).toEpochMilli() / 1000d;
        assertEquals(expected, result, 0.000001);
    }

    @Test
    public void testToAtomicLong_Typical() {
        LocalDate date = LocalDate.of(2022, 2, 22);
        Converter converter = utcConverter();

        AtomicLong result = LocalDateConversions.toAtomicLong(date, converter);
        assertEquals(LocalDateConversions.toLong(date, converter), result.get());
    }

    @Test
    public void testToTimestamp_Typical() {
        LocalDate date = LocalDate.of(2000, 1, 1);
        Converter converter = utcConverter();

        Timestamp ts = LocalDateConversions.toTimestamp(date, converter);
        long expectedMillis = date.toEpochDay() * 86400L * 1000L;
        assertEquals(expectedMillis, ts.getTime());
    }

    @Test
    public void testToCalendar_Typical() {
        LocalDate date = LocalDate.of(2015, 8, 20);
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Converter converter = mockConverter(zone, tz);

        Calendar cal = LocalDateConversions.toCalendar(date, converter);
        assertEquals(tz, cal.getTimeZone());
        assertEquals(date.getYear(), cal.get(Calendar.YEAR));
        assertEquals(date.getMonthValue() - 1, cal.get(Calendar.MONTH)); // Calendar months are 0‑based
        assertEquals(date.getDayOfMonth(), cal.get(Calendar.DAY_OF_MONTH));
        // Time part should be midnight
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testToSqlDate_Typical() {
        LocalDate date = LocalDate.of(1995, 12, 25);
        Converter converter = utcConverter();

        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(date, converter);
        assertEquals(java.sql.Date.valueOf(date), sqlDate);
    }

    @Test
    public void testToDate_Typical() {
        LocalDate date = LocalDate.of(2021, 11, 30);
        Converter converter = utcConverter();

        java.util.Date utilDate = LocalDateConversions.toDate(date, converter);
        assertEquals(LocalDateConversions.toLong(date, converter), utilDate.getTime());
    }

    @Test
    public void testToBigInteger_Typical() {
        LocalDate date = LocalDate.of(1970, 1, 1);
        Converter converter = utcConverter();

        BigInteger result = LocalDateConversions.toBigInteger(date, converter);
        // InstantConversions is expected to convert the epoch milli to BigInteger
        BigInteger expected = BigInteger.valueOf(LocalDateConversions.toLong(date, converter));
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal_Typical() {
        LocalDate date = LocalDate.of(1970, 1, 2);
        Converter converter = utcConverter();

        BigDecimal result = LocalDateConversions.toBigDecimal(date, converter);
        BigDecimal expected = new BigDecimal(LocalDateConversions.toLong(date, converter));
        assertEquals(0, expected.compareTo(result)); // compareTo == 0 means equal value
    }

    @Test
    public void testToYear_Typical() {
        LocalDate date = LocalDate.of(2018, 4, 4);
        Converter converter = utcConverter();

        Year year = LocalDateConversions.toYear(date, converter);
        assertEquals(Year.of(2018), year);
    }

    @Test
    public void testToYearMonth_Typical() {
        LocalDate date = LocalDate.of(2017, 9, 9);
        Converter converter = utcConverter();

        YearMonth ym = LocalDateConversions.toYearMonth(date, converter);
        assertEquals(YearMonth.of(2017, 9), ym);
    }

    @Test
    public void testToMonthDay_Typical() {
        LocalDate date = LocalDate.of(2001, 2, 28);
        Converter converter = utcConverter();

        MonthDay md = LocalDateConversions.toMonthDay(date, converter);
        assertEquals(MonthDay.of(2, 28), md);
    }

    @Test
    public void testToString_Typical() {
        LocalDate date = LocalDate.of(2024, 12, 31);
        Converter converter = utcConverter();

        String result = LocalDateConversions.toString(date, converter);
        assertEquals("2024-12-31", result);
    }

    @Test
    public void testToMap_Typical() {
        LocalDate date = LocalDate.of(2000, 1, 1);
        Converter converter = utcConverter();

        Map<String, Object> map = LocalDateConversions.toMap(date, converter);
        // MapConversions.LOCAL_DATE is the expected key; we reference it directly.
        assertThat(map, hasKey(MapConversions.LOCAL_DATE));
        assertEquals(date.toString(), map.get(MapConversions.LOCAL_DATE));
        assertEquals(1, map.size());
    }

    @Test
    public void testAllConversions_NullInput_ShouldThrowNPE() {
        Converter converter = utcConverter();
        // Each method casts the incoming Object to LocalDate, so a null leads to NPE.
        // Verify that at least a few representative methods throw NPE.
        Class<?>[] methods = {
                LocalDateConversions.class.getDeclaredMethods()[0].getReturnType() // dummy to silence warning
        };
        // Using explicit calls:
        try { LocalDateConversions.toZonedDateTime(null, converter); fail(); } catch (NullPointerException ignored) {}
        try { LocalDateConversions.toOffsetDateTime(null, converter); fail(); } catch (NullPointerException ignored) {}
        try { LocalDateConversions.toTimestamp(null, converter); fail(); } catch (NullPointerException ignored) {}
        try { LocalDateConversions.toMap(null, converter); fail(); } catch (NullPointerException ignored) {}
    }
}
