package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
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

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimestampConversionsTest {

    /** Helper that creates a mock Converter that always returns UTC options. */
    private static Converter mockUtcConverter() {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    @Test
    public void testToDouble_TypicalAndEdgeCases() {
        Converter converter = mockUtcConverter();

        // 1.5 seconds after epoch (1500 ms) + 250 000 000 ns (0.25 sec) => total 1.75 sec
        Timestamp ts = new Timestamp(1500L);
        ts.setNanos(250_000_000);                     // adds 0.25 sec

        double result = TimestampConversions.toDouble(ts, converter);
        assertEquals(1.75, result, 1e-12);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullFrom() {
        Converter converter = mockUtcConverter();
        TimestampConversions.toDouble(null, converter);
    }

    @Test
    public void testToBigDecimal_Typical() {
        Converter converter = mockUtcConverter();

        Timestamp ts = new Timestamp(1234L);
        ts.setNanos(567_890_123); // 0.567890123 sec

        // Expected value is the same as InstantConversions.toBigDecimal for the same instant.
        BigDecimal expected = InstantConversions.toBigDecimal(ts.toInstant(), converter);
        BigDecimal actual   = TimestampConversions.toBigDecimal(ts, converter);

        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullFrom() {
        Converter converter = mockUtcConverter();
        TimestampConversions.toBigDecimal(null, converter);
    }

    @Test
    public void testToBigInteger_Typical() {
        Converter converter = mockUtcConverter();

        Timestamp ts = new Timestamp(9876L);
        ts.setNanos(0);

        Duration duration = Duration.between(Instant.EPOCH, ts.toInstant());
        BigInteger expected = DurationConversions.toBigInteger(duration, converter);
        BigInteger actual   = TimestampConversions.toBigInteger(ts, converter);

        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullFrom() {
        Converter converter = mockUtcConverter();
        TimestampConversions.toBigInteger(null, converter);
    }

    @Test
    public void testToLocalDateTime_Typical() {
        Converter converter = mockUtcConverter();

        Timestamp ts = Timestamp.valueOf("2023-03-15 12:34:56.789");
        LocalDateTime expected = ts.toInstant().atZone(ZoneId.of("UTC")).toLocalDateTime();

        LocalDateTime actual = TimestampConversions.toLocalDateTime(ts, converter);
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullFrom() {
        Converter converter = mockUtcConverter();
        TimestampConversions.toLocalDateTime(null, converter);
    }

    @Test
    public void testToDuration_TypicalAndNegative() {
        Converter converter = mockUtcConverter();

        // Positive timestamp
        Timestamp pos = new Timestamp(10_000L); // 10 seconds
        Duration expectedPos = Duration.between(Instant.EPOCH, pos.toInstant());
        assertEquals(expectedPos, TimestampConversions.toDuration(pos, converter));

        // Negative timestamp (before epoch)
        Timestamp neg = new Timestamp(-5_000L); // -5 seconds
        Duration expectedNeg = Duration.between(Instant.EPOCH, neg.toInstant());
        assertEquals(expectedNeg, TimestampConversions.toDuration(neg, converter));
    }

    @Test(expected = NullPointerException.class)
    public void testToDuration_NullFrom() {
        Converter converter = mockUtcConverter();
        TimestampConversions.toDuration(null, converter);
    }

    @Test
    public void testToOffsetDateTime_Typical() {
        Converter converter = mockUtcConverter();

        Timestamp ts = Timestamp.valueOf("2022-12-31 23:59:59.999");
        OffsetDateTime expected = ZonedDateTime.ofInstant(ts.toInstant(), ZoneId.of("UTC")).toOffsetDateTime();

        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(ts, converter);
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullFrom() {
        Converter converter = mockUtcConverter();
        TimestampConversions.toOffsetDateTime(null, converter);
    }

    @Test
    public void testToCalendar_Typical() {
        Converter converter = mockUtcConverter();

        Timestamp ts = new Timestamp(1_234_567L);
        Calendar cal = TimestampConversions.toCalendar(ts, converter);

        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(ts.getTime(), cal.getTimeInMillis());
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullFrom() {
        Converter converter = mockUtcConverter();
        TimestampConversions.toCalendar(null, converter);
    }

    @Test
    public void testToMap_Typical() {
        Converter converter = mockUtcConverter();

        // Use a timestamp that also works as a Date
        Timestamp ts = Timestamp.valueOf("2021-07-20 15:45:30.123456789");
        Date date = ts; // upcast

        Map<String, Object> map = TimestampConversions.toMap(date, converter);

        // Build expected values
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, converter);
        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, odt.toLocalDate().toString()),
                hasEntry(MapConversions.TIME, odt.toLocalTime().toString()),
                hasEntry(MapConversions.ZONE, ZoneId.of("UTC").toString()),
                hasEntry(MapConversions.EPOCH_MILLIS, date.getTime()),
                hasEntry(MapConversions.NANOS, odt.getNano())
        ));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom() {
        Converter converter = mockUtcConverter();
        TimestampConversions.toMap(null, converter);
    }
}
