package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.junit.Before;
import java.time.*;
import java.util.*;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.sql.Date;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class LocalDateConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private final ZoneId utcZoneId = ZoneId.of("UTC");
    private final TimeZone utcTimeZone = TimeZone.getTimeZone("UTC");
    private final LocalDate sampleDate = LocalDate.of(2020, 5, 15);
    private final Instant expectedInstant = ZonedDateTime.of(sampleDate, LocalTime.MIDNIGHT, utcZoneId).toInstant();
    private final long expectedEpochMilli = expectedInstant.toEpochMilli();

    @Before
    public void setUp() {
        // Mock ConverterOptions to return UTC for both ZoneId and TimeZone
        mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(utcZoneId);
        when(mockOptions.getTimeZone()).thenReturn(utcTimeZone);

        // Mock Converter to return the mocked options
        mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @Test
    public void testToInstant() {
        Instant instant = LocalDateConversions.toInstant(sampleDate, mockConverter);
        assertEquals(expectedInstant, instant);
    }

    @Test
    public void testToLong() {
        long epochMilli = LocalDateConversions.toLong(sampleDate, mockConverter);
        assertEquals(expectedEpochMilli, epochMilli);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = LocalDateConversions.toLocalDateTime(sampleDate, mockConverter);
        assertEquals(LocalDateTime.of(sampleDate, LocalTime.MIDNIGHT), ldt);
    }

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(sampleDate, mockConverter);
        ZonedDateTime expected = ZonedDateTime.of(sampleDate, LocalTime.MIDNIGHT, utcZoneId);
        assertEquals(expected, zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(sampleDate, mockConverter);
        OffsetDateTime expected = OffsetDateTime.of(sampleDate, LocalTime.MIDNIGHT, ZoneOffset.UTC);
        assertEquals(expected, odt);
    }

    @Test
    public void testToDouble() {
        double seconds = LocalDateConversions.toDouble(sampleDate, mockConverter);
        assertEquals(expectedEpochMilli / 1000d, seconds, 0.000001);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong atomic = LocalDateConversions.toAtomicLong(sampleDate, mockConverter);
        assertEquals(expectedEpochMilli, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = LocalDateConversions.toTimestamp(sampleDate, mockConverter);
        long expected = sampleDate.toEpochDay() * 86400L * 1000L;
        assertEquals(expected, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Calendar cal = LocalDateConversions.toCalendar(sampleDate, mockConverter);
        assertEquals(expectedEpochMilli, cal.getTimeInMillis());
        assertEquals(utcTimeZone, cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = LocalDateConversions.toSqlDate(sampleDate, mockConverter);
        assertEquals(expectedEpochMilli, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Date date = LocalDateConversions.toDate(sampleDate, mockConverter);
        assertEquals(expectedEpochMilli, date.getTime());
    }

    @Test
    public void testToBigInteger() {
        BigInteger bi = LocalDateConversions.toBigInteger(sampleDate, mockConverter);
        BigInteger expected = InstantConversions.toBigInteger(expectedInstant, mockConverter);
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal bd = LocalDateConversions.toBigDecimal(sampleDate, mockConverter);
        BigDecimal expected = InstantConversions.toBigDecimal(expectedInstant, mockConverter);
        assertEquals(expected, bd);
    }

    @Test
    public void testToString() {
        String str = LocalDateConversions.toString(sampleDate, mockConverter);
        assertEquals("2020-05-15", str);
    }

    @Test
    public void testToMap() {
        Map<String, Object> map = LocalDateConversions.toMap(sampleDate, mockConverter);
        assertThat(map, aMapWithSize(1));
        assertTrue(map.containsKey(MapConversions.DATE));
        assertEquals(sampleDate.toString(), map.get(MapConversions.DATE));
    }
}
