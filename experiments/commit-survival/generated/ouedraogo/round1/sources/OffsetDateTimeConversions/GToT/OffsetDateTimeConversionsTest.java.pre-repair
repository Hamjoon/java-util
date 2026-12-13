package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OffsetDateTimeConversionsTest {

    /** Helper to create a Converter that always uses UTC. */
    private static Converter utcConverter() {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        return new Converter(options);
    }

    /** Helper to create a sample OffsetDateTime (2023‑03‑25T12:34:56.789+02:00). */
    private static OffsetDateTime sampleOffsetDateTime() {
        return OffsetDateTime.of(
                LocalDateTime.of(2023, 3, 25, 12, 34, 56, 789_000_000),
                ZoneOffset.ofHours(2));
    }

    /** Helper to create an OffsetDateTime at the extreme end of the epoch range. */
    private static OffsetDateTime extremeOffsetDateTime() {
        // Use the maximum instant that fits in a long‑millisecond value.
        Instant maxInstant = Instant.ofEpochMilli(Long.MAX_VALUE);
        return OffsetDateTime.ofInstant(maxInstant, ZoneOffset.UTC);
    }

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToInstant() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();
        Instant expected = odt.toInstant();

        Instant actual = OffsetDateTimeConversions.toInstant(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();
        long expected = odt.toInstant().toEpochMilli();

        long actual = OffsetDateTimeConversions.toLong(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        LocalDateTime expected = odt.toInstant().atZone(ZoneId.of("UTC")).toLocalDateTime();

        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        LocalDate expected = odt.toInstant().atZone(ZoneId.of("UTC")).toLocalDate();

        LocalDate actual = OffsetDateTimeConversions.toLocalDate(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        LocalTime expected = odt.toInstant().atZone(ZoneId.of("UTC")).toLocalTime();

        LocalTime actual = OffsetDateTimeConversions.toLocalTime(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        AtomicLong expected = new AtomicLong(odt.toInstant().toEpochMilli());

        AtomicLong actual = OffsetDateTimeConversions.toAtomicLong(odt, conv);
        assertEquals(expected.get(), actual.get());
    }

    @Test
    public void testToTimestamp() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        Timestamp expected = Timestamp.from(odt.toInstant());

        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(odt.toInstant().toEpochMilli());

        Calendar actual = OffsetDateTimeConversions.toCalendar(odt, conv);
        assertEquals(cal.getTimeInMillis(), actual.getTimeInMillis());
        assertEquals(cal.getTimeZone(), actual.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        java.sql.Date expected = new java.sql.Date(odt.toInstant().toEpochMilli());

        java.sql.Date actual = OffsetDateTimeConversions.toSqlDate(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        ZonedDateTime expected = odt.toInstant().atZone(ZoneId.of("UTC"));

        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        Date expected = new Date(odt.toInstant().toEpochMilli());

        Date actual = OffsetDateTimeConversions.toDate(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        // InstantConversions.toBigInteger simply returns the epoch milli as a BigInteger.
        BigInteger expected = BigInteger.valueOf(odt.toInstant().toEpochMilli());

        BigInteger actual = OffsetDateTimeConversions.toBigInteger(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        // InstantConversions.toBigDecimal returns seconds.nanos as a decimal.
        Instant instant = odt.toInstant();
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));

        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(odt, conv);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToOffsetTime() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        OffsetTime expected = odt.toOffsetTime();

        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        String actual = OffsetDateTimeConversions.toString(odt, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, conv);
        ZonedDateTime zdt = odt.toInstant().atZone(ZoneId.of("UTC"));

        assertThat(map, hasEntry(MapConversions.DATE, zdt.toLocalDate().toString()));
        assertThat(map, hasEntry(MapConversions.TIME, zdt.toLocalTime().toString()));
        assertThat(map, hasEntry(MapConversions.OFFSET, zdt.getOffset().toString()));
        assertEquals(3, map.size());
    }

    @Test
    public void testToDouble() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        Instant instant = odt.toInstant();
        double expected = BigDecimalConversions.secondsAndNanosToDouble(
                instant.getEpochSecond(), instant.getNano()).doubleValue();

        double actual = OffsetDateTimeConversions.toDouble(odt, conv);
        assertEquals(expected, actual, 0.0);
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case and exception tests                                         */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testNullInputThrows() {
        Converter conv = utcConverter();
        OffsetDateTimeConversions.toInstant(null, conv);
    }

    @Test
    public void testExtremeInstantConversion() {
        Converter conv = utcConverter();
        OffsetDateTime odt = extremeOffsetDateTime();

        // Verify that the most‑positive epoch milli is preserved through the conversion chain.
        long epochMilli = odt.toInstant().toEpochMilli();
        assertEquals(Long.MAX_VALUE, epochMilli);

        // toLong
        assertEquals(Long.MAX_VALUE, OffsetDateTimeConversions.toLong(odt, conv));

        // toDate
        Date date = OffsetDateTimeConversions.toDate(odt, conv);
        assertEquals(Long.MAX_VALUE, date.getTime());

        // toTimestamp
        Timestamp ts = OffsetDateTimeConversions.toTimestamp(odt, conv);
        assertEquals(Long.MAX_VALUE, ts.getTime());

        // toDouble – should be representable as a double (loss of precision is acceptable)
        double d = OffsetDateTimeConversions.toDouble(odt, conv);
        assertTrue(Double.isFinite(d));
    }

    @Test
    public void testNegativeOffsetConversion() {
        Converter conv = utcConverter();
        OffsetDateTime odt = OffsetDateTime.of(
                LocalDateTime.of(2021, 12, 31, 23, 0, 0),
                ZoneOffset.ofHours(-5)); // UTC‑05:00

        // toOffsetTime must keep the same offset
        OffsetTime ot = OffsetDateTimeConversions.toOffsetTime(odt, conv);
        assertEquals(ZoneOffset.ofHours(-5), ot.getOffset());

        // toString must contain the correct offset sign
        String str = OffsetDateTimeConversions.toString(odt, conv);
        assertTrue(str.endsWith("-05:00"));
    }

    @Test
    public void testMapContainsCorrectKeysAndTypes() {
        Converter conv = utcConverter();
        OffsetDateTime odt = sampleOffsetDateTime();

        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, conv);
        assertTrue(map.containsKey(MapConversions.DATE));
        assertTrue(map.containsKey(MapConversions.TIME));
        assertTrue(map.containsKey(MapConversions.OFFSET));

        assertThat(map.get(MapConversions.DATE), instanceOf(String.class));
        assertThat(map.get(MapConversions.TIME), instanceOf(String.class));
        assertThat(map.get(MapConversions.OFFSET), instanceOf(String.class));
    }

    @Test
    public void testAtomicLongBoundaryValues() {
        Converter conv = utcConverter();
        // Use epoch milli = 0 (the Unix epoch)
        OffsetDateTime epoch = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        AtomicLong al = OffsetDateTimeConversions.toAtomicLong(epoch, conv);
        assertEquals(0L, al.get());

        // Use epoch milli = Long.MIN_VALUE + 1 (Instant cannot represent Long.MIN_VALUE exactly)
        Instant minInstant = Instant.ofEpochMilli(Long.MIN_VALUE + 1);
        OffsetDateTime minOdt = OffsetDateTime.ofInstant(minInstant, ZoneOffset.UTC);
        AtomicLong alMin = OffsetDateTimeConversions.toAtomicLong(minOdt, conv);
        assertEquals(Long.MIN_VALUE + 1, alMin.get());
    }

    /* --------------------------------------------------------------------- */
    /*  Helper assertions (if any)                                            */
    /* --------------------------------------------------------------------- */
}
