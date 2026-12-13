package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toOffsetDateTime_Test {

    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter constructor now requires a ConverterOptions instance.
        // Use a default‑constructed options object.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared converter reference
        sharedConverter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        // java.util.Date (epoch millis) – 2023‑01‑01T00:00:00Z
        Date date = new Date(1672531200000L);
        OffsetDateTime expDate = Instant.ofEpochMilli(1672531200000L).atZone(systemZone).toOffsetDateTime();
        // java.time.Instant (UTC)
        Instant instant = Instant.parse("2023-03-15T12:30:45Z");
        OffsetDateTime expInstant = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
        // java.time.ZonedDateTime (Europe/Paris)
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneId.of("Europe/Paris"));
        OffsetDateTime expZdt = zdt.toOffsetDateTime();
        // java.time.OffsetDateTime (already correct)
        OffsetDateTime already = OffsetDateTime.parse("2021-06-01T10:15:30+02:00");
        OffsetDateTime expAlready = already;
        // java.time.LocalDateTime (system default zone)
        LocalDateTime ldt = LocalDateTime.of(2020, 5, 20, 14, 45, 0);
        OffsetDateTime expLdt = ldt.atZone(systemZone).toOffsetDateTime();
        // Long epoch millis (UTC) – 2021‑01‑01T00:00:00Z
        Long epochLong = 1609459200000L;
        OffsetDateTime expLong = OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochLong), ZoneOffset.UTC);
        // ISO‑8601 string with explicit offset
        String isoString = "2022-08-15T09:30:00-04:00";
        OffsetDateTime expString = OffsetDateTime.parse(isoString);
        // java.util.Calendar (America/New_York) – fixed instant for determinism
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        // 2021‑06‑01T00:00:00Z
        cal.setTimeInMillis(1622505600000L);
        OffsetDateTime expCal = cal.toInstant().atZone(TimeZone.getTimeZone("America/New_York").toZoneId()).toOffsetDateTime();
        // java.sql.Timestamp (treated as UTC)
        Timestamp ts = Timestamp.valueOf("2021-12-31 23:59:59.123");
        OffsetDateTime expTs = OffsetDateTime.ofInstant(ts.toInstant(), ZoneOffset.UTC);
        // java.time.LocalDate (midnight, system default)
        LocalDate ld = LocalDate.of(2022, 2, 28);
        OffsetDateTime expLd = ld.atStartOfDay(systemZone).toOffsetDateTime();
        // java.time.Year (first day of year, midnight, system default)
        Year yr = Year.of(1999);
        OffsetDateTime expYr = yr.atDay(1).atStartOfDay(systemZone).toOffsetDateTime();
        // Numeric epoch conversions
        BigDecimal bdZero = new BigDecimal("0");
        OffsetDateTime expBdZero = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        // -1 day expressed as milliseconds
        BigInteger biNeg = new BigInteger("-86400000");
        OffsetDateTime expBiNeg = OffsetDateTime.ofInstant(Instant.ofEpochMilli(-86400000L), ZoneOffset.UTC);
        AtomicLong atomicLong = new AtomicLong(1622505600000L);
        OffsetDateTime expAtomicLong = OffsetDateTime.ofInstant(Instant.ofEpochMilli(1622505600000L), ZoneOffset.UTC);
        // String without explicit offset – parsed as LocalDateTime then system offset
        String isoNoOffset = "2022-12-31T23:59:59";
        LocalDateTime ldtNoOffset = LocalDateTime.parse(isoNoOffset);
        OffsetDateTime expNoOffset = ldtNoOffset.atZone(systemZone).toOffsetDateTime();
        return Stream.of(Arguments.of(date, expDate), Arguments.of(instant, expInstant), Arguments.of(zdt, expZdt), Arguments.of(already, expAlready), Arguments.of(ldt, expLdt), Arguments.of(epochLong, expLong), Arguments.of(isoString, expString), Arguments.of(cal, expCal), Arguments.of(ts, expTs), Arguments.of(ld, expLd), Arguments.of(yr, expYr), Arguments.of(bdZero, expBdZero), Arguments.of(biNeg, expBiNeg), Arguments.of(atomicLong, expAtomicLong), Arguments.of(isoNoOffset, expNoOffset));
    }

    private static Stream<Arguments> exceptionProvider() {
        // Unsupported type
        AtomicInteger atomicInt = new AtomicInteger(123);
        // LocalTime (no date)
        LocalTime lt = LocalTime.of(12, 30);
        // YearMonth (no day)
        YearMonth ym = YearMonth.of(2023, 5);
        // MonthDay (no year)
        MonthDay md = MonthDay.of(2, 29);
        // ZoneId alone
        ZoneId zid = ZoneId.of("Europe/Paris");
        // Invalid date string
        String invalidDateStr = "2022-02-30T10:00:00+01:00";
        // Empty / whitespace strings
        String emptyStr = "";
        String blankStr = "   ";
        // Month out of range
        String badMonthStr = "2022-13-01T00:00:00Z";
        // Numeric overflow (> Long.MAX_VALUE)
        BigDecimal bdOverflow = new BigDecimal("9223372036854775808");
        BigInteger biOverflow = new BigInteger("9223372036854775808");
        // NaN and Infinity
        Double nan = Double.NaN;
        Double posInf = Double.POSITIVE_INFINITY;
        // Timestamp out of range – use a value that will overflow Instant when converted
        Timestamp tsOutOfRange = new Timestamp(Long.MAX_VALUE);
        return Stream.of(// Null source
        Arguments.of(null, NullPointerException.class), // Unsupported Boolean
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class), // Unsupported AtomicInteger
        Arguments.of(atomicInt, IllegalArgumentException.class), // Unsupported LocalTime
        Arguments.of(lt, IllegalArgumentException.class), // Unsupported YearMonth
        Arguments.of(ym, IllegalArgumentException.class), // Unsupported MonthDay
        Arguments.of(md, IllegalArgumentException.class), // Unsupported ZoneId
        Arguments.of(zid, IllegalArgumentException.class), // Invalid date string (parsing error)
        Arguments.of(invalidDateStr, DateTimeParseException.class), // Empty string
        Arguments.of(emptyStr, DateTimeParseException.class), // Whitespace only string
        Arguments.of(blankStr, DateTimeParseException.class), // Bad month value
        Arguments.of(badMonthStr, DateTimeParseException.class), // Epoch millis overflow (Long.MAX_VALUE+1) – DateTimeException
        Arguments.of(bdOverflow, DateTimeException.class), Arguments.of(biOverflow, DateTimeException.class), // NaN – IllegalArgumentException
        Arguments.of(nan, IllegalArgumentException.class), // Positive Infinity – DateTimeException
        Arguments.of(posInf, DateTimeException.class), // Timestamp beyond Instant range
        Arguments.of(tsOutOfRange, DateTimeException.class));
    }

    /**
     * Verify conversion from {@link LocalDateTime} to {@link OffsetDateTime}.
     */
    @Test
    void toOffsetDateTime_fromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45);
        OffsetDateTime expected = ldt.atZone(ZoneId.systemDefault()).toOffsetDateTime();
        OffsetDateTime actual = NumberConversions.toOffsetDateTime(ldt, sharedConverter);
        assertEquals(expected, actual, "OffsetDateTime derived from LocalDateTime should match expected value");
    }

    /**
     * Verify conversion from {@link Instant} to {@link OffsetDateTime}.
     */
    @Test
    void toOffsetDateTime_fromInstant() {
        Instant instant = Instant.now();
        OffsetDateTime expected = instant.atZone(ZoneId.systemDefault()).toOffsetDateTime();
        OffsetDateTime actual = NumberConversions.toOffsetDateTime(instant, sharedConverter);
        assertEquals(expected, actual, "OffsetDateTime derived from Instant should match expected value");
    }

    /**
     * Verify conversion from {@link Date} to {@link OffsetDateTime}.
     */
    @Test
    void toOffsetDateTime_fromDate() {
        Date date = new Date();
        OffsetDateTime expected = date.toInstant().atZone(ZoneId.systemDefault()).toOffsetDateTime();
        OffsetDateTime actual = NumberConversions.toOffsetDateTime(date, sharedConverter);
        assertEquals(expected, actual, "OffsetDateTime derived from Date should match expected value");
    }

    /**
     * Verify conversion from {@link ZonedDateTime} to {@link OffsetDateTime}.
     */
    @Test
    void toOffsetDateTime_fromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("Europe/Paris"));
        OffsetDateTime expected = zdt.toOffsetDateTime();
        OffsetDateTime actual = NumberConversions.toOffsetDateTime(zdt, sharedConverter);
        assertEquals(expected, actual, "OffsetDateTime derived from ZonedDateTime should match expected value");
    }

    /**
     * Verify that a {@code null} source value results in a {@link NullPointerException},
     * because {@code toZonedDateTime} returns {@code null} and the subsequent call to
     * {@code toOffsetDateTime()} dereferences it.
     */
    @Test
    void toOffsetDateTime_fromNull_throwsNPE() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toOffsetDateTime(null, sharedConverter), "Calling toOffsetDateTime with a null source should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Valid conversion test cases (parameterized)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("validConversionProvider")
    void toOffsetDateTime_valid(Object from, OffsetDateTime expected) {
        OffsetDateTime actual = NumberConversions.toOffsetDateTime(from, sharedConverter);
        assertEquals(expected, actual, () -> "Conversion of " + from.getClass().getSimpleName() + " did not match expected value");
    }

    /* -------------------------------------------------------------
     *  Exception test cases (parameterized)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} expects {1}")
    @MethodSource("exceptionProvider")
    void toOffsetDateTime_exceptions(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.toOffsetDateTime(from, sharedConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }

    /**
     * Verify that a {@code null} source value results in {@code null}.
     */
    @Test
    void toOffsetDateTime_fromNull_returnsNull() {
        OffsetDateTime actual = NumberConversions.toOffsetDateTime(null, sharedConverter);
        assertNull(actual, "Calling toOffsetDateTime with a null source should return null");
    }
}