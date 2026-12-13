package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.UUID;
import java.time.temporal.ChronoUnit;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toTimestamp_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions provides the standard configuration.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to release; the Converter does not hold external resources.
        sharedConverter = null;
    }

    @Test
    void toTimestamp_fromBigDecimal_secondsSinceEpoch() {
        // 2021‑01‑01T00:00:00Z  → 1609459200 seconds since epoch
        BigDecimal bd = BigDecimal.valueOf(1_609_459_200L);
        Timestamp ts = BigDecimalConversions.toTimestamp(bd, sharedConverter);
        assertNotNull(ts);
        assertEquals(Instant.ofEpochSecond(1_609_459_200L), ts.toInstant(), "Timestamp should represent the exact instant represented by the BigDecimal");
    }

    @Test
    void toTimestamp_fromBigDecimal_fractionalSeconds() {
        // 2021‑01‑01T00:00:00.123Z  → 1609459200.123 seconds
        BigDecimal bd = new BigDecimal("1609459200.123");
        Timestamp ts = BigDecimalConversions.toTimestamp(bd, sharedConverter);
        assertNotNull(ts);
        Instant expected = Instant.ofEpochSecond(1_609_459_200L, 123_000_000);
        assertEquals(expected, ts.toInstant(), "Fractional part of the BigDecimal must be converted to nanos");
    }

    @Test
    void toTimestamp_fromString_ISO8601() {
        String iso = "2022-03-15T12:34:56Z";
        Timestamp ts = BigDecimalConversions.toTimestamp(iso, sharedConverter);
        assertNotNull(ts);
        Instant expected = Instant.parse(iso);
        assertEquals(expected, ts.toInstant(), "ISO‑8601 string should be parsed to the correct Instant");
    }

    @Test
    void toTimestamp_fromDate() {
        // java.util.Date holds milliseconds since epoch
        // 2022‑01‑01T00:00:00Z
        Date date = new Date(1_640_995_200_000L);
        Timestamp ts = BigDecimalConversions.toTimestamp(date, sharedConverter);
        assertNotNull(ts);
        Instant expected = Instant.ofEpochMilli(date.getTime());
        assertEquals(expected, ts.toInstant(), "Date should be converted preserving its epoch‑millis value");
    }

    @Test
    void toTimestamp_fromLocalDateTime_assumedUtc() {
        // LocalDateTime has no zone; the conversion logic treats it as UTC.
        LocalDateTime ldt = LocalDateTime.of(2023, Month.APRIL, 5, 10, 20, 30, 400_000_000);
        Timestamp ts = BigDecimalConversions.toTimestamp(ldt, sharedConverter);
        assertNotNull(ts);
        Instant expected = ldt.toInstant(ZoneOffset.UTC);
        assertEquals(expected, ts.toInstant(), "LocalDateTime should be interpreted as UTC when converting to Timestamp");
    }

    @Test
    void toTimestamp_fromInstant() {
        Instant instant = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Timestamp ts = BigDecimalConversions.toTimestamp(instant, sharedConverter);
        assertNotNull(ts);
        assertEquals(instant, ts.toInstant(), "Instant should be returned unchanged (aside from the Timestamp wrapper)");
    }

    @Test
    void toTimestamp_fromNull_returnsNull() {
        Timestamp ts = BigDecimalConversions.toTimestamp(null, sharedConverter);
        assertNull(ts, "Converting a null source should yield a null Timestamp");
    }

    @Test
    void toTimestamp_unsupportedType_throwsException() {
        // No conversion rule for plain Object → Timestamp
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(unsupported, sharedConverter), "Unsupported source types should cause an IllegalArgumentException");
    }

    @Test
    void toTimestamp_fromSqlTimestamp_returnsEqualInstance() {
        Timestamp source = Timestamp.valueOf("2022-12-01 08:15:30.456");
        Timestamp ts = BigDecimalConversions.toTimestamp(source, null);
        assertNotNull(ts);
        assertEquals(source, ts, "When the source is already a Timestamp the method should return an equal instance");
    }

    @Test
    void toTimestamp_fromCalendar_utc() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2021-01-01T00:00:00.123Z
        cal.setTimeInMillis(1_609_459_200_123L);
        Timestamp ts = BigDecimalConversions.toTimestamp(cal, null);
        assertNotNull(ts);
        Instant expected = Instant.ofEpochMilli(1_609_459_200_123L);
        assertEquals(expected, ts.toInstant(), "Calendar should be converted to the instant it represents");
    }

    @Test
    void toTimestamp_fromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        Timestamp ts = BigDecimalConversions.toTimestamp(zdt, null);
        assertNotNull(ts);
        Instant expected = zdt.toInstant();
        assertEquals(expected, ts.toInstant(), "ZonedDateTime's instant should be used directly");
    }

    @Test
    void toTimestamp_fromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.parse("2019-12-31T23:00:00-05:00");
        Timestamp ts = BigDecimalConversions.toTimestamp(odt, null);
        assertNotNull(ts);
        Instant expected = odt.toInstant();
        assertEquals(expected, ts.toInstant(), "OffsetDateTime should be converted using its embedded offset");
    }

    @Test
    void toTimestamp_fromBigInteger_seconds() {
        // 2000-01-01T00:00:00Z
        BigInteger bi = new BigInteger("946684800");
        Timestamp ts = BigDecimalConversions.toTimestamp(bi, null);
        assertNotNull(ts);
        Instant expected = Instant.ofEpochSecond(946_684_800L);
        assertEquals(expected, ts.toInstant(), "BigInteger interpreted as whole seconds since epoch");
    }

    @Test
    void toTimestamp_fromLocalDateTime_systemDefault() {
        // The implementation under test interprets a LocalDateTime in the system default zone.
        LocalDateTime ldt = LocalDateTime.of(2021, 6, 15, 14, 30, 45, 987_000_000);
        Timestamp ts = BigDecimalConversions.toTimestamp(ldt, null);
        assertNotNull(ts);
        Instant expected = ldt.atZone(ZoneId.systemDefault()).toInstant();
        assertEquals(expected, ts.toInstant(), "LocalDateTime should be interpreted in the system default time‑zone");
    }

    @Test
    void toTimestamp_fromNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toTimestamp(null, null), "Passing a null source object should result in a NullPointerException");
    }

    @Test
    void toTimestamp_fromInstantOutOfRange_throwsException() {
        Instant farFuture = Instant.ofEpochSecond(Long.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(farFuture, null), "Instant far beyond Timestamp range should cause IllegalArgumentException");
    }

    @Test
    void toTimestamp_fromInstantNegativeOutOfRange_throwsException() {
        Instant farPast = Instant.ofEpochSecond(Long.MIN_VALUE);
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(farPast, null), "Instant far before Timestamp range should cause IllegalArgumentException");
    }

    @Test
    void toTimestamp_fromDateOutOfRange_throwsException() {
        Date tooBig = new Date(Long.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(tooBig, null), "Date with epoch millis beyond Timestamp limits should cause IllegalArgumentException");
    }

    @Test
    void toTimestamp_fromBigDecimalOutOfRange_throwsException() {
        // A value far beyond the range of java.sql.Timestamp
        BigDecimal huge = new BigDecimal("9223372036854775807");
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(huge, null), "BigDecimal representing seconds far beyond Timestamp limits should cause IllegalArgumentException");
    }

    @Test
    void toTimestamp_fromBigIntegerOutOfRange_throwsException() {
        BigInteger huge = new BigInteger("9223372036854775807");
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(huge, null), "BigInteger far beyond Timestamp range should cause IllegalArgumentException");
    }

    @Test
    void toTimestamp_fromLocalDateTimeOutOfRange_throwsException() {
        // Year 1 000 000 000 is far beyond Timestamp's supported range.
        LocalDateTime ldt = LocalDateTime.of(1_000_000_000, 1, 1, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(ldt, null), "LocalDateTime far beyond Timestamp range should cause IllegalArgumentException");
    }

    @Test
    void toTimestamp_fromZonedDateTimeOutOfRange_throwsException() {
        ZonedDateTime zdt = ZonedDateTime.of(1_000_000_000, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(zdt, null), "ZonedDateTime far beyond Timestamp range should cause IllegalArgumentException");
    }
}