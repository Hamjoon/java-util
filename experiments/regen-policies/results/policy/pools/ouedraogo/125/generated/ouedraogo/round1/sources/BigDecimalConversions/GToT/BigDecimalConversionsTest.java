package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BigDecimalConversions}.
 *
 * The tests are written in the same package as the class under test so that the
 * package‑private static methods are directly accessible.
 *
 * Mockito is used only to create a lightweight {@link Converter} and a
 * {@link ConverterOptions} instance; no other library classes are mocked.
 */
public class BigDecimalConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");
    private static final TimeZone TEST_TZ = TimeZone.getTimeZone("UTC");

    @Before
    public void setUp() {
        mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getTimeZone()).thenReturn(TEST_TZ);
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);

        mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. toCalendar                                                          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToCalendar_basic() {
        BigDecimal seconds = new BigDecimal("1.5");               // 1.5 s = 1500 ms
        Calendar cal = BigDecimalConversions.toCalendar(seconds, mockConverter);
        assertThat(cal.getTimeInMillis(), is(1500L));
        assertThat(cal.getTimeZone(), is(TEST_TZ));
    }

    /* ---------------------------------------------------------------------- */
    /* 2. toInstant                                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToInstant_basic() {
        // 10.123456789 seconds → epoch second 10, nanos 123456789
        BigDecimal seconds = new BigDecimal("10.123456789");
        Instant instant = BigDecimalConversions.toInstant(seconds, mockConverter);
        assertThat(instant.getEpochSecond(), is(10L));
        assertThat(instant.getNano(), is(123456789));
    }

    @Test
    public void testToInstant_noFraction() {
        BigDecimal seconds = new BigDecimal("42");
        Instant instant = BigDecimalConversions.toInstant(seconds, mockConverter);
        assertThat(instant.getEpochSecond(), is(42L));
        assertThat(instant.getNano(), is(0));
    }

    /* ---------------------------------------------------------------------- */
    /* 3. toDuration                                                          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToDuration_basic() {
        BigDecimal seconds = new BigDecimal("5.5");   // 5 seconds + 0.5 s = 500_000_000 ns
        Duration dur = BigDecimalConversions.toDuration(seconds, mockConverter);
        assertThat(dur.getSeconds(), is(5L));
        assertThat(dur.getNano(), is(500_000_000));
    }

    /* ---------------------------------------------------------------------- */
    /* 4. toLocalTime                                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTime_basic() {
        // 3661.5 seconds = 01:01:01.500000000
        BigDecimal seconds = new BigDecimal("3661.5");
        LocalTime time = BigDecimalConversions.toLocalTime(seconds, mockConverter);
        assertThat(time, is(LocalTime.of(1, 1, 1, 500_000_000)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_negative() {
        BigDecimal seconds = new BigDecimal("-0.1");
        BigDecimalConversions.toLocalTime(seconds, mockConverter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_tooLarge() {
        // 86400 seconds = exactly 24 hours → out of range (max 86399.999999999)
        BigDecimal seconds = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(seconds, mockConverter);
    }

    /* ---------------------------------------------------------------------- */
    /* 5. toLocalDate                                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate_epoch() {
        // 0 seconds = 1970‑01‑01
        BigDecimal seconds = BigDecimal.ZERO;
        LocalDate date = BigDecimalConversions.toLocalDate(seconds, mockConverter);
        assertThat(date, is(LocalDate.of(1970, 1, 1)));
    }

    /* ---------------------------------------------------------------------- */
    /* 6. toLocalDateTime                                                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime_epoch() {
        BigDecimal seconds = BigDecimal.ZERO;
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(seconds, mockConverter);
        assertThat(ldt, is(LocalDateTime.ofInstant(Instant.EPOCH, TEST_ZONE)));
    }

    /* ---------------------------------------------------------------------- */
    /* 7. toOffsetDateTime                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_epoch() {
        BigDecimal seconds = BigDecimal.ZERO;
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(seconds, mockConverter);
        assertThat(odt.toInstant(), is(Instant.EPOCH));
        assertThat(odt.getOffset(), is(TEST_ZONE.getRules().getOffset(Instant.EPOCH)));
    }

    /* ---------------------------------------------------------------------- */
    /* 8. toZonedDateTime                                                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_epoch() {
        BigDecimal seconds = BigDecimal.ZERO;
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, mockConverter);
        assertThat(zdt.toInstant(), is(Instant.EPOCH));
        assertThat(zdt.getZone(), is(TEST_ZONE));
    }

    /* ---------------------------------------------------------------------- */
    /* 9. toDate                                                              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToDate_basic() {
        BigDecimal seconds = new BigDecimal("2.75"); // 2 s + 750 ms
        Date date = BigDecimalConversions.toDate(seconds, mockConverter);
        assertThat(date.getTime(), is(2_750L));
    }

    /* ---------------------------------------------------------------------- */
    /* 10. toSqlDate                                                          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDate_basic() {
        BigDecimal seconds = new BigDecimal("1.234");
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(seconds, mockConverter);
        // 1.234 s = 1234 ms → 1970‑01‑01 00:00:01.234 UTC
        assertThat(sqlDate.getTime(), is(1_234L));
    }

    /* ---------------------------------------------------------------------- */
    /* 11. toTimestamp                                                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToTimestamp_basic() {
        BigDecimal seconds = new BigDecimal("0.001"); // 1 ms
        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, mockConverter);
        assertThat(ts.getTime(), is(1L));
        assertThat(ts.getNanos(), is(1_000_000)); // 1 ms = 1,000,000 ns
    }

    /* ---------------------------------------------------------------------- */
    /* 12. toBigInteger                                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_truncatesFraction() {
        BigDecimal bd = new BigDecimal("123.999");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, mockConverter);
        assertThat(bi, is(BigInteger.valueOf(123)));
    }

    @Test
    public void testToBigInteger_negative() {
        BigDecimal bd = new BigDecimal("-42.5");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, mockConverter);
        assertThat(bi, is(BigInteger.valueOf(-42)));
    }

    /* ---------------------------------------------------------------------- */
    /* 13. toString                                                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToString_stripsTrailingZeros() {
        BigDecimal bd = new BigDecimal("100.2000");
        String s = BigDecimalConversions.toString(bd, mockConverter);
        assertThat(s, is("100.2"));
    }

    @Test
    public void testToString_noTrailingZeros() {
        BigDecimal bd = new BigDecimal("0.000001");
        String s = BigDecimalConversions.toString(bd, mockConverter);
        assertThat(s, is("0.000001"));
    }

    /* ---------------------------------------------------------------------- */
    /* 14. toUUID                                                             */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToUUID_zero() {
        // 0 as a BigDecimal should map to the UUID of all zeros.
        BigDecimal zero = BigDecimal.ZERO;
        UUID uuid = BigDecimalConversions.toUUID(zero, mockConverter);
        assertThat(uuid, is(new UUID(0L, 0L)));
    }

    @Test
    public void testToUUID_random() {
        // Use a known positive long value to build a UUID via the underlying
        // BigIntegerConversions (which uses the 128‑bit integer representation).
        BigInteger bi = new BigInteger("123456789012345678901234567890123456");
        BigDecimal bd = new BigDecimal(bi);
        UUID expected = BigIntegerConversions.toUUID(bi, mockConverter);
        UUID actual = BigDecimalConversions.toUUID(bd, mockConverter);
        assertThat(actual, is(expected));
    }

    /* ---------------------------------------------------------------------- */
    /* 15. secondsAndNanosToDouble                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSecondsAndNanosToDouble_basic() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertThat(result, comparesEqualTo(new BigDecimal("5.25")));
    }

    @Test
    public void testSecondsAndNanosToDouble_zeroNanos() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(7L, 0L);
        assertThat(result, comparesEqualTo(BigDecimal.valueOf(7)));
    }

    @Test
    public void testSecondsAndNanosToDouble_maxNanos() {
        // 1 second + 999,999,999 nanoseconds = just under 2 seconds
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(1L, 999_999_999L);
        assertThat(result, comparesEqualTo(new BigDecimal("1.999999999")));
    }

    /* ---------------------------------------------------------------------- */
    /* Helper matcher for BigDecimal equality that ignores scale            */
    /* ---------------------------------------------------------------------- */
    private static org.hamcrest.Matcher<BigDecimal> comparesEqualTo(BigDecimal expected) {
        return new org.hamcrest.TypeSafeMatcher<BigDecimal>() {
            @Override
            protected boolean matchesSafely(BigDecimal actual) {
                return actual.compareTo(expected) == 0;
            }
            @Override
            public void describeTo(org.hamcrest.Description description) {
                description.appendText("a BigDecimal equal to ").appendValue(expected);
            }
        };
    }
}
