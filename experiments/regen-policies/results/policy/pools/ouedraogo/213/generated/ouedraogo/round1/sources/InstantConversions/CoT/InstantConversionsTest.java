package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Before;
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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link InstantConversions}.
 *
 * The tests are written in the same package as the class under test, therefore they can
 * access the package‑private static conversion methods directly.
 *
 * The {@link Converter} instance required by the conversion methods is mocked with
 * Mockito – only the {@code getOptions()} method is needed, and the returned
 * {@link ConverterOptions} mock supplies the {@code ZoneId} and {@code TimeZone}
 * required by the conversion logic.
 */
public class InstantConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;

    /** Default zone used for most tests – UTC. */
    private static final ZoneId DEFAULT_ZONE_ID = ZoneId.of("UTC");
    private static final TimeZone DEFAULT_TIME_ZONE = TimeZone.getTimeZone("UTC");

    @Before
    public void setUp() {
        mockConverter = mock(Converter.class);
        mockOptions   = mock(ConverterOptions.class);

        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(DEFAULT_ZONE_ID);
        when(mockOptions.getTimeZone()).thenReturn(DEFAULT_TIME_ZONE);
    }

    /* -------------------------------------------------
     *  List of package‑private static methods (public for testing)
     * -------------------------------------------------
     * static Map toMap(Object from, Converter converter)
     * static ZonedDateTime toZonedDateTime(Object from, Converter converter)
     * static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
     * static long toLong(Object from, Converter converter)
     * static double toDouble(Object from, Converter converter)
     * static AtomicLong toAtomicLong(Object from, Converter converter)
     * static Timestamp toTimestamp(Object from, Converter converter)
     * static java.sql.Date toSqlDate(Object from, Converter converter)
     * static Date toDate(Object from, Converter converter)
     * static Calendar toCalendar(Object from, Converter converter)
     * static BigInteger toBigInteger(Object from, Converter converter)
     * static BigDecimal toBigDecimal(Object from, Converter converter)
     * static LocalDateTime toLocalDateTime(Object from, Converter converter)
     * static LocalDate toLocalDate(Object from, Converter converter)
     * static LocalTime toLocalTime(Object from, Converter converter)
     */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testToMap() {
        Instant now = Instant.now();
        Map<String, Object> map = InstantConversions.toMap(now, mockConverter);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals(now.toString(), map.get(MapConversions.INSTANT));
    }

    @Test
    public void testToZonedDateTime() {
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, mockConverter);
        assertEquals(instant.atZone(DEFAULT_ZONE_ID), zdt);
    }

    @Test
    public void testToOffsetDateTime_Utc() {
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, mockConverter);
        // UTC offset is zero
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(instant, odt.toInstant());
    }

    @Test
    public void testToOffsetDateTime_WithDifferentTimeZone() {
        // Change the mocked time‑zone to America/New_York (UTC‑5 or UTC‑4 depending on DST)
        TimeZone nyZone = TimeZone.getTimeZone("America/New_York");
        when(mockOptions.getTimeZone()).thenReturn(nyZone);

        Instant instant = Instant.parse("2023-01-15T12:00:00Z"); // winter → UTC‑5
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, mockConverter);

        int expectedOffsetSeconds = nyZone.getOffset(instant.toEpochMilli()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(expectedOffsetSeconds);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(instant, odt.toInstant());
    }

    @Test
    public void testToLong() {
        Instant instant = Instant.now();
        long epochMilli = InstantConversions.toLong(instant, mockConverter);
        assertEquals(instant.toEpochMilli(), epochMilli);
    }

    @Test
    public void testToDouble() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789);
        double actual = InstantConversions.toDouble(instant, mockConverter);
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.now();
        AtomicLong al = InstantConversions.toAtomicLong(instant, mockConverter);
        assertEquals(instant.toEpochMilli(), al.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.now();
        Timestamp ts = InstantConversions.toTimestamp(instant, mockConverter);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToSqlDate() {
        Instant instant = Instant.parse("2022-12-31T23:59:59Z");
        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, mockConverter);
        assertEquals(LocalDate.of(2022, 12, 31), sqlDate.toLocalDate());
    }

    @Test
    public void testToDate() {
        Instant instant = Instant.now();
        Date date = InstantConversions.toDate(instant, mockConverter);
        assertEquals(instant.toEpochMilli(), date.getTime());
    }

    @Test
    public void testToCalendar() {
        Instant instant = Instant.now();
        Calendar cal = InstantConversions.toCalendar(instant, mockConverter);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
        // Calendar should reflect the same zone as the mock options
        assertEquals(DEFAULT_TIME_ZONE, cal.getTimeZone());
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.ofEpochSecond(1_234_567L, 890_123_456);
        BigInteger bi = InstantConversions.toBigInteger(instant, mockConverter);
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 500_000_000);
        BigDecimal bd = InstantConversions.toBigDecimal(instant, mockConverter);
        // Expected value = seconds + nanos/1_000_000_000
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("2021-07-01T15:30:45.123456789Z");
        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, mockConverter);
        assertEquals(instant.atZone(DEFAULT_ZONE_ID).toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        Instant instant = Instant.parse("2021-07-01T15:30:45Z");
        LocalDate ld = InstantConversions.toLocalDate(instant, mockConverter);
        assertEquals(LocalDate.of(2021, 7, 1), ld);
    }

    @Test
    public void testToLocalTime() {
        Instant instant = Instant.parse("2021-07-01T15:30:45.987654321Z");
        LocalTime lt = InstantConversions.toLocalTime(instant, mockConverter);
        assertEquals(LocalTime.of(15, 30, 45, 987_654_321), lt);
    }

    /* -------------------------------------------------
     *  Edge‑case / exception tests
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInstant() {
        InstantConversions.toMap(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInstant() {
        InstantConversions.toZonedDateTime(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInstant() {
        InstantConversions.toOffsetDateTime(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInstant() {
        InstantConversions.toLong(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInstant() {
        InstantConversions.toDouble(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInstant() {
        InstantConversions.toAtomicLong(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInstant() {
        InstantConversions.toTimestamp(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInstant() {
        InstantConversions.toSqlDate(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInstant() {
        InstantConversions.toDate(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInstant() {
        InstantConversions.toCalendar(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInstant() {
        InstantConversions.toBigInteger(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInstant() {
        InstantConversions.toBigDecimal(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInstant() {
        InstantConversions.toLocalDateTime(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInstant() {
        InstantConversions.toLocalDate(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInstant() {
        InstantConversions.toLocalTime(null, mockConverter);
    }

    @Test
    public void testToZonedDateTime_WithNonUtcZone() {
        // Use a non‑UTC zone to verify conversion respects the supplied ZoneId
        ZoneId paris = ZoneId.of("Europe/Paris");
        when(mockOptions.getZoneId()).thenReturn(paris);

        Instant instant = Instant.parse("2022-06-01T12:00:00Z"); // Summer time → UTC+2
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, mockConverter);
        assertEquals(paris, zdt.getZone());
        assertEquals(instant.atZone(paris), zdt);
    }

    @Test
    public void testToSqlDate_EpochEdge() {
        // 1970‑01‑01 (epoch) – should map to the same date regardless of zone
        Instant epoch = Instant.EPOCH;
        java.sql.Date sqlDate = InstantConversions.toSqlDate(epoch, mockConverter);
        assertEquals(LocalDate.of(1970, 1, 1), sqlDate.toLocalDate());
    }

    @Test
    public void testToBigDecimal_LargeInstant() {
        // An instant far in the future to ensure no overflow in the decimal conversion
        Instant farFuture = Instant.ofEpochSecond(Long.MAX_VALUE / 1_000_000_000L, 0);
        BigDecimal bd = InstantConversions.toBigDecimal(farFuture, mockConverter);
        BigDecimal expected = BigDecimal.valueOf(farFuture.getEpochSecond())
                .add(BigDecimal.valueOf(farFuture.getNano(), 9));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToDouble_Precision() {
        // Instant with maximum nanosecond precision
        Instant instant = Instant.ofEpochSecond(0, 999_999_999);
        double d = InstantConversions.toDouble(instant, mockConverter);
        double expected = 0.999_999_999d;
        assertEquals(expected, d, 1e-12);
    }
}
