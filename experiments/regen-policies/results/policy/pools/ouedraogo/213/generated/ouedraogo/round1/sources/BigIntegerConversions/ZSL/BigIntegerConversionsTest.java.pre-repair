package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.math.BigInteger;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.sql.Timestamp;
import java.sql.Date as SqlDate;
import java.util.UUID;

import static org.mockito.Mockito.*;

public class BigIntegerConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private static final ZoneId UTC_ZONE = ZoneId.of("UTC");
    private static final TimeZone UTC_TZ = TimeZone.getTimeZone("UTC");

    @Before
    public void setUp() {
        mockConverter = mock(Converter.class);
        mockOptions   = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(UTC_ZONE);
        when(mockOptions.getTimeZone()).thenReturn(UTC_TZ);
    }

    @Test
    public void testToBigDecimal() {
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal result = BigIntegerConversions.toBigDecimal(bi, mockConverter);
        assertEquals(new BigDecimal(bi), result);
    }

    @Test
    public void testToUUID_PositiveNumber() {
        // Use a known UUID and convert its most/least sig bits back to a BigInteger
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Build the 128‑bit number as hex string without dashes
        String hex = uuid.toString().replace("-", "");
        BigInteger bi = new BigInteger(hex, 16);
        UUID result = BigIntegerConversions.toUUID(bi, mockConverter);
        assertEquals(uuid, result);
    }

    @Test
    public void testToUUID_NegativeNumberThrows() {
        BigInteger negative = BigInteger.valueOf(-1);
        try {
            BigIntegerConversions.toUUID(negative, mockConverter);
            fail("Expected IllegalArgumentException for negative BigInteger");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert a negative number"));
        }
    }

    @Test
    public void testToInstantAndDate() {
        // 2021‑03‑14T15:09:26.123456789Z
        Instant instant = Instant.parse("2021-03-14T15:09:26.123456789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        Instant resultInstant = BigIntegerConversions.toInstant(nanos, mockConverter);
        assertEquals(instant, resultInstant);

        Date resultDate = BigIntegerConversions.toDate(nanos, mockConverter);
        assertEquals(Date.from(instant), resultDate);
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2020-12-31T23:59:59.999999999Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        Timestamp ts = BigIntegerConversions.toTimestamp(nanos, mockConverter);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToSqlDate() {
        // 2022‑01‑15 (UTC)
        LocalDate localDate = LocalDate.of(2022, 1, 15);
        ZonedDateTime zdt = localDate.atStartOfDay(UTC_ZONE);
        long epochMilli = zdt.toInstant().toEpochMilli();
        BigInteger nanos = BigInteger.valueOf(epochMilli).multiply(BigIntegerConversions.MILLION);
        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, mockConverter);
        assertEquals(java.sql.Date.valueOf(localDate), sqlDate);
    }

    @Test
    public void testToCalendar() {
        Instant instant = Instant.parse("1970-01-01T00:01:40.000000000Z"); // 100 seconds
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION);
        Calendar cal = BigIntegerConversions.toCalendar(nanos, mockConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(100_000L, cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTime() {
        Instant instant = Instant.parse("2000-02-29T12:34:56.789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, mockConverter);
        assertEquals(instant.atZone(UTC_ZONE), zdt);
    }

    @Test
    public void testToLocalTime_Valid() {
        // 13:45:30.123456789
        LocalTime lt = LocalTime.of(13, 45, 30, 123_456_789);
        BigInteger nanos = BigInteger.valueOf(lt.toNanoOfDay());
        LocalTime result = BigIntegerConversions.toLocalTime(nanos, mockConverter);
        assertEquals(lt, result);
    }

    @Test
    public void testToLocalTime_OutOfRangeThrows() {
        // Negative value
        BigInteger negative = BigInteger.valueOf(-5);
        try {
            BigIntegerConversions.toLocalTime(negative, mockConverter);
            fail("Expected IllegalArgumentException for negative nanos");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0"));
        }

        // Value larger than one day
        BigInteger tooBig = BigInteger.valueOf(86_400_000_000_000L); // exactly 24h in nanos (invalid)
        try {
            BigIntegerConversions.toLocalTime(tooBig, mockConverter);
            fail("Expected IllegalArgumentException for too large nanos");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0"));
        }
    }

    @Test
    public void testToLocalDateAndDateTime() {
        LocalDate localDate = LocalDate.of(1999, 12, 31);
        LocalDateTime ldt = LocalDateTime.of(localDate, LocalTime.NOON);
        ZonedDateTime zdt = ldt.atZone(UTC_ZONE);
        Instant instant = zdt.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        assertEquals(localDate, BigIntegerConversions.toLocalDate(nanos, mockConverter));
        assertEquals(ldt, BigIntegerConversions.toLocalDateTime(nanos, mockConverter));
    }

    @Test
    public void testToOffsetTime() {
        // 01:02:03.004005006 UTC
        LocalTime lt = LocalTime.of(1, 2, 3, 4_005_006);
        long seconds = lt.toSecondOfDay();
        long nanos = lt.getNano();
        BigInteger totalNanos = BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(nanos));

        OffsetTime ot = BigIntegerConversions.toOffsetTime(totalNanos, mockConverter);
        OffsetTime expected = OffsetTime.of(lt, ZoneOffset.UTC);
        assertEquals(expected, ot);
    }

    @Test
    public void testToOffsetDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 22, 33, 44, 555_666_777, UTC_ZONE);
        Instant instant = zdt.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(nanos, mockConverter);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testToDuration() {
        // 5 days, 4 hours, 3 minutes, 2 seconds, 1 nanosecond
        Duration duration = Duration.ofDays(5)
                .plusHours(4)
                .plusMinutes(3)
                .plusSeconds(2)
                .plusNanos(1);
        long seconds = duration.getSeconds();
        int nanos = duration.getNano();
        BigInteger totalNanos = BigInteger.valueOf(seconds).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(nanos));

        Duration result = BigIntegerConversions.toDuration(totalNanos, mockConverter);
        assertEquals(duration, result);
    }
}
