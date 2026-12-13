package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toDate_Test {

    /**
     * Mocked Converter used in all test cases.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple holder for a test argument and the expected ISO‑8601 instant.
     */
    private static final class ArgumentsHolder {

        final Object source;

        final String expectedIso;

        ArgumentsHolder(Object source, String expectedIso) {
            this.source = source;
            this.expectedIso = expectedIso;
        }

        @Override
        public String toString() {
            return source.getClass().getSimpleName() + " -> " + expectedIso;
        }
    }

    /**
     * Initializes Mockito annotations before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already creates the mock, but we keep this method
        // for symmetry with the provided template and for possible future
        // extensions (e.g., resetting stubs).
        MockitoAnnotations.openMocks(this);
    }

    /**
     * No per‑test teardown required beyond Mockito reset.
     */
    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(mockConverter);
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the built‑in conversion logic (converter = null)
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> supportedSourceProvider() {
        return Stream.of(// java.util.Date
        new ArgumentsHolder(new Date(1622548800000L), "2021-06-01T12:00:00.000Z"), // java.sql.Timestamp (preserves nanos)
        new ArgumentsHolder(Timestamp.valueOf("2021-06-01 12:00:00.123"), "2021-06-01T12:00:00.123Z"), // LocalDateTime (interpreted as UTC)
        new ArgumentsHolder(LocalDateTime.of(2021, 6, 1, 12, 0, 0, 0), "2021-06-01T12:00:00.000Z"), // LocalDate (midnight UTC)
        new ArgumentsHolder(LocalDate.of(2021, 6, 1), "2021-06-01T00:00:00.000Z"), // LocalTime (combined with epoch date)
        new ArgumentsHolder(LocalTime.of(12, 30, 15, 0), "1970-01-01T12:30:15.000Z"), // Instant
        new ArgumentsHolder(Instant.ofEpochMilli(1622548800123L), "2021-06-01T12:00:00.123Z"), // ZonedDateTime (Europe/Paris, summer DST = UTC+2)
        new ArgumentsHolder(ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris")), "2021-06-01T10:00:00.000Z"), // OffsetDateTime (UTC‑5)
        new ArgumentsHolder(OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5)), "2021-06-01T17:00:00.000Z"), // BigDecimal (epoch millis)
        new ArgumentsHolder(new BigDecimal("1622548800000"), "2021-06-01T12:00:00.000Z"), // BigInteger (epoch millis)
        new ArgumentsHolder(new BigInteger("1622548800000"), "2021-06-01T12:00:00.000Z"), // Calendar (UTC zone, explicit millis)
        new ArgumentsHolder(createUtcCalendar(1622548800000L), "2021-06-01T12:00:00.000Z"), // AtomicLong
        new ArgumentsHolder(new AtomicLong(1622548800000L), "2021-06-01T12:00:00.000Z"), // ISO‑8601 string
        new ArgumentsHolder("2021-06-01T12:00:00Z", "2021-06-01T12:00:00.000Z"), // java.sql.Date (date only)
        new ArgumentsHolder(java.sql.Date.valueOf("2021-06-01"), "2021-06-01T00:00:00.000Z"), // java.sql.Time (time only)
        new ArgumentsHolder(Time.valueOf("12:30:15"), "1970-01-01T12:30:15.000Z"), // OffsetTime (+02:00)
        new ArgumentsHolder(OffsetTime.of(12, 30, 15, 0, ZoneOffset.ofHours(2)), "1970-01-01T10:30:15.000Z"), // Calendar with non‑UTC zone (value stored as epoch millis)
        new ArgumentsHolder(createCalendarWithZone(1622548800000L, "America/New_York"), "2021-06-01T12:00:00.000Z"), // Wrapper Long
        new ArgumentsHolder(Long.valueOf(1622548800123L), "2021-06-01T12:00:00.123Z"), // Wrapper Double (fractional part represents millis)
        new ArgumentsHolder(Double.valueOf(1622548800123.0), "2021-06-01T12:00:00.123Z"));
    }

    /* --------------------------------------------------------------
     *  Helper methods and holder class
     * -------------------------------------------------------------- */
    private static Calendar createUtcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    private static Calendar createCalendarWithZone(long epochMillis, String zoneId) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Verify that a numeric {@code Long} input is converted to a {@code Date}
     * whose epoch‑millisecond value matches the supplied long.
     */
    @Test
    void toDate_givenLong_returnsDateWithSameEpoch() {
        // GIVEN
        Long source = 1_617_283_945_123L;
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(source);
        // WHEN
        Date result = LocalDateTimeConversions.toDate(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(source.longValue(), result.getTime(), "Date should contain the same epoch milliseconds as the supplied Long");
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    /**
     * Verify that a {@code String} representation of a number is converted to a {@code Date}
     * using the mocked {@link Converter}.
     */
    @Test
    void toDate_givenStringNumber_returnsDateWithConvertedEpoch() {
        // GIVEN
        String source = "1620000000000";
        Long expectedMillis = 1_620_000_000_000L;
        when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expectedMillis);
        // WHEN
        Date result = LocalDateTimeConversions.toDate(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expectedMillis.longValue(), result.getTime(), "Date should contain the epoch milliseconds returned by the mock converter");
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    /**
     * Verify that a {@code java.util.Date} input is handled correctly.
     * The mock converter returns the same epoch millis as the original date.
     */
    @Test
    void toDate_givenDate_returnsSameInstantDate() {
        // GIVEN
        Date source = new Date(1_600_000_000_000L);
        when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(source.getTime());
        // WHEN
        Date result = LocalDateTimeConversions.toDate(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(source.getTime(), result.getTime(), "Resulting Date should have the same epoch as the source Date");
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    /**
     * Verify that a {@code null} source value results in a {@code Date}
     * representing epoch 0, assuming the mock converter returns {@code null}
     * for a null-to-Long conversion (the implementation treats null as 0).
     */
    @Test
    void toDate_givenNull_returnsEpochZeroDate() {
        // GIVEN
        when(mockConverter.convert(isNull(), eq(Long.class))).thenReturn(null);
        // WHEN
        Date result = LocalDateTimeConversions.toDate(null, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(0L, result.getTime(), "Date for null input should represent the epoch start (0 milliseconds)");
        verify(mockConverter, times(1)).convert(isNull(), eq(Long.class));
    }

    @ParameterizedTest(name = "[{index}] source={0}")
    @MethodSource("supportedSourceProvider")
    void toDate_supportedSources_convertToExpectedInstant(ArgumentsHolder holder) {
        // GIVEN
        Object source = holder.source;
        // WHEN
        Date result = LocalDateTimeConversions.toDate(source, null);
        // THEN
        assertNotNull(result, "Resulting Date must not be null");
        Instant expected = Instant.parse(holder.expectedIso);
        assertEquals(expected.toEpochMilli(), result.getTime(), () -> "Converted Date from " + source.getClass().getSimpleName() + " should match expected instant " + holder.expectedIso);
    }

    /* --------------------------------------------------------------
     *  Tests for unsupported source types without a custom converter
     * -------------------------------------------------------------- */
    @Test
    void toDate_unknownSource_withoutConverter_throwsIllegalArgumentException() {
        Object unknown = new Object();
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(unknown, null));
    }

    @Test
    void toDate_yearWithoutConverter_throwsIllegalArgumentException() {
        Year year = Year.of(2021);
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(year, null));
    }

    /* --------------------------------------------------------------
     *  Parsing of non‑ISO‑8601 strings – expect DateTimeParseException
     * -------------------------------------------------------------- */
    @Test
    void toDate_nonIsoString_slashFormat_throwsDateTimeParseException() {
        String src = "2021/06/01 12:00:00";
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toDate(src, null));
    }

    @Test
    void toDate_nonIsoString_verboseFormat_throwsDateTimeParseException() {
        String src = "June 1, 2021 12:00 PM";
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toDate(src, null));
    }

    /* --------------------------------------------------------------
     *  Converter‑induced exception scenarios
     * -------------------------------------------------------------- */
    @Test
    void toDate_converterReturnsNull_throwsNullPointerException() {
        Converter bad = mock(Converter.class);
        when(bad.convert(any(), any())).thenReturn(null);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toDate(new Object(), bad));
    }

//     @Test
//     void toDate_converterReturnsWrongType_throwsClassCastException() {
//         Converter bad = mock(Converter.class);
//         // Force the generic type to Object so that Mockito accepts a String return value.
//         when(bad.<Object>convert(any(), eq(Long.class))).thenReturn("notALong");
//         assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toDate(new Object(), bad));
//     }

    @Test
    void toDate_converterThrowsRuntimeException_propagates() {
        Converter bad = mock(Converter.class);
        when(bad.convert(any(), any())).thenThrow(new IllegalStateException("converter failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> LocalDateTimeConversions.toDate(new Object(), bad));
        assertEquals("converter failure", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Numeric parsing exception scenarios
     * -------------------------------------------------------------- */
    @Test
    void toDate_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toDate("notANumber", null));
    }

    @Test
    void toDate_overflowNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toDate("9223372036854775808", null));
    }

    /* --------------------------------------------------------------
     *  BigDecimal with fractional part – should raise ArithmeticException
     * -------------------------------------------------------------- */
    @Test
    void toDate_bigDecimalWithFraction_throwsArithmeticException() {
        BigDecimal bd = new BigDecimal("123.456");
        assertThrows(ArithmeticException.class, () -> LocalDateTimeConversions.toDate(bd, null));
    }
}