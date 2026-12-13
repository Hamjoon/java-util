package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import org.mockito.Mock;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} used by most test cases.
     */
    private static Converter defaultConverter;

    /**
     * Mocked {@link Converter} for tests that need custom behaviour.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Force the default time‑zone to UTC for deterministic results.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Initialise real Converters with default options.
        // The Converter class now requires a ConverterOptions instance.
        // Use an anonymous subclass because ConverterOptions is abstract.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        // another instance for convenience
        defaultConverter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy.
        converter = null;
        defaultConverter = null;
    }

    @Test
    void toSqlDate_fromLong_returnsDateWithSameEpochMillis() {
        // GIVEN
        // a deterministic timestamp
        long epochMillis = 1_622_548_800_123L;
        Long source = Long.valueOf(epochMillis);
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis, result.getTime(), "Date.getTime() must match the source epoch‑millisecond value");
    }

    @Test
    void toSqlDate_fromDate_returnsNewDateWithSameTime() {
        // GIVEN
        // same deterministic timestamp as above
        Date original = new Date(1_622_548_800_123L);
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(original, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(original.getTime(), result.getTime(), "Resulting Date must have the same time as the source Date");
        // Ensure a new instance is created (not the same reference)
        assertNotSame(original, result, "Result should be a new Date instance, not the original");
    }

    @Test
    void toSqlDate_fromBigInteger_isHandledViaNumberConversion() {
        // GIVEN
        // BigInteger value representing epoch milliseconds
        java.math.BigInteger source = java.math.BigInteger.valueOf(1_622_548_800_123L);
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(source.longValue(), result.getTime(), "Date.getTime() must match the BigInteger epoch‑millisecond value");
    }

    /* -------------------------------------------------------------
     *  Instant conversion
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromInstant_returnsMatchingDate() {
        Instant instant = Instant.parse("2023-01-15T12:34:56.789Z");
        Date result = BigIntegerConversions.toSqlDate(instant, null);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTime(), "Date should represent the same instant");
    }

    /* -------------------------------------------------------------
     *  java.sql.Timestamp conversion
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromTimestamp_returnsMatchingDate() {
        Timestamp ts = Timestamp.valueOf("2023-01-15 12:34:56.789");
        Date result = BigIntegerConversions.toSqlDate(ts, null);
        assertNotNull(result);
        assertEquals(ts.getTime(), result.getTime(), "Timestamp should be converted to a Date with identical epoch millis");
    }

    /* -------------------------------------------------------------
     *  LocalDateTime (system default zone, forced to UTC)
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromLocalDateTime_usesSystemDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000);
        // With UTC as default zone, the instant should be exactly the same as the UTC representation.
        Instant expected = ldt.atZone(ZoneId.systemDefault()).toInstant();
        Date result = BigIntegerConversions.toSqlDate(ldt, null);
        assertNotNull(result);
        assertEquals(expected.toEpochMilli(), result.getTime(), "LocalDateTime should be interpreted in the system default zone (UTC)");
    }

    /* -------------------------------------------------------------
     *  LocalDate (midnight)
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromLocalDate_startOfDay() {
        LocalDate ld = LocalDate.of(2023, 1, 15);
        Instant expected = ld.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date result = BigIntegerConversions.toSqlDate(ld, null);
        assertNotNull(result);
        assertEquals(expected.toEpochMilli(), result.getTime(), "LocalDate should be converted to start‑of‑day in the system default zone");
    }

    /* -------------------------------------------------------------
     *  ZonedDateTime conversion
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromZonedDateTime_convertsToInstant() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000, ZoneId.of("America/New_York"));
        // UTC instant
        Instant expected = zdt.toInstant();
        Date result = BigIntegerConversions.toSqlDate(zdt, null);
        assertNotNull(result);
        assertEquals(expected.toEpochMilli(), result.getTime(), "ZonedDateTime should be converted to the same instant in UTC");
    }

    /* -------------------------------------------------------------
     *  OffsetDateTime conversion
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromOffsetDateTime_convertsToInstant() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000, ZoneOffset.ofHours(-5));
        Instant expected = odt.toInstant();
        Date result = BigIntegerConversions.toSqlDate(odt, null);
        assertNotNull(result);
        assertEquals(expected.toEpochMilli(), result.getTime(), "OffsetDateTime should be converted to the same instant in UTC");
    }

    /* -------------------------------------------------------------
     *  LocalTime conversion (today's date, system default zone)
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromLocalTime_usesTodayInDefaultZone() {
        LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000);
        // Build the expected instant: today at the given time in the default zone.
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        Instant expected = lt.atDate(today).atZone(ZoneId.systemDefault()).toInstant();
        Date result = BigIntegerConversions.toSqlDate(lt, null);
        assertNotNull(result);
        assertEquals(expected.toEpochMilli(), result.getTime(), "LocalTime should be interpreted as today at the given time in the default zone");
    }

    /* -------------------------------------------------------------
     *  java.sql.Date conversion (subclass of java.util.Date)
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromSqlDate_behavesLikeUtilDate() {
        java.sql.Date sqlDate = new java.sql.Date(1_673_787_296_789L);
        Date result = BigIntegerConversions.toSqlDate(sqlDate, null);
        assertNotNull(result);
        assertEquals(sqlDate.getTime(), result.getTime(), "java.sql.Date should be treated like java.util.Date");
    }

    /* -------------------------------------------------------------
     *  Calendar conversion
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromCalendar_returnsMatchingDate() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_673_787_296_789L);
        Date result = BigIntegerConversions.toSqlDate(cal, null);
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.getTime(), "Calendar set to a specific instant should be converted to a Date with the same epoch millis");
    }

    /* -------------------------------------------------------------
     *  Negative epoch Instant (pre‑1970)
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromNegativeInstant_returnsNegativeEpochMillis() {
        Instant instant = Instant.parse("1965-05-01T08:30:15.123Z");
        Date result = BigIntegerConversions.toSqlDate(instant, null);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTime(), "Instant before 1970 should produce a Date with negative epoch millis");
    }

    /* -------------------------------------------------------------
     *  Instant.EPOCH (zero)
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromInstantEpoch_returnsZeroMillis() {
        Date result = BigIntegerConversions.toSqlDate(Instant.EPOCH, null);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Instant.EPOCH must produce a Date with epochMilli 0");
    }

    /* -------------------------------------------------------------
     *  Long.MAX_VALUE epoch millis
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromLongMaxValue_returnsMaxMillis() {
        Long source = Long.MAX_VALUE;
        Date result = BigIntegerConversions.toSqlDate(source, null);
        assertNotNull(result);
        assertEquals(Long.MAX_VALUE, result.getTime(), "Date should hold Long.MAX_VALUE as its epoch millis");
    }

    /* -------------------------------------------------------------
     *  Unsupported source type without converter
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromUnsupportedType_withoutConverter_throwsException() {
        String unsupported = "some‑string";
        assertThrows(RuntimeException.class, () -> BigIntegerConversions.toSqlDate(unsupported, null), "Conversion of unsupported type without a Converter should fail");
    }

    /* -------------------------------------------------------------
     *  Null source object
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_nullSource_throwsException() {
        assertThrows(RuntimeException.class, () -> BigIntegerConversions.toSqlDate(null, null), "Passing null as source should result in an exception");
    }

    /* -------------------------------------------------------------
     *  Custom Converter usage
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_usingCustomConverter_returnsConverterResult() {
        // The mock converter will return a fixed Instant for any input.
        Instant fixed = Instant.ofEpochMilli(123_456_789L);
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(fixed);
        String dummyInput = "custom-object";
        Date result = BigIntegerConversions.toSqlDate(dummyInput, mockConverter);
        assertNotNull(result);
        assertEquals(fixed.toEpochMilli(), result.getTime(), "Date should reflect the Instant supplied by the custom Converter");
        // Verify that the converter was indeed called.
        verify(mockConverter, times(1)).convert(eq(dummyInput), eq(Instant.class));
    }

    /* -------------------------------------------------------------
     *  Converter must be ignored when source is directly convertible
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_directlyConvertibleSource_doesNotInvokeConverter() {
        // Set up a mock that would fail the test if invoked.
        when(mockConverter.convert(any(), any())).thenThrow(new AssertionError("Converter should not be called"));
        Instant instant = Instant.parse("2023-01-15T12:34:56.789Z");
        Date result = BigIntegerConversions.toSqlDate(instant, mockConverter);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTime(), "Resulting Date must match the Instant value");
        // Verify no interaction with the mock.
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Ensure a new Date instance is returned even for java.util.Date input
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_fromUtilDate_returnsNewInstance() {
        Date source = new Date(1_673_787_296_789L);
        Date result = BigIntegerConversions.toSqlDate(source, null);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "Date should have the same epoch millis as the source");
        assertNotSame(source, result, "Result should be a new Date instance, not the original");
    }
}
