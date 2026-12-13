package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toCalendar_Test {

    @Mock
    private Converter // mock of the Converter dependency
    mockConverter;

    // for closing the mock context
    private AutoCloseable mocks;

    /**
     * Simple wrapper used to test a custom {@link Converter} implementation.
     */
    private static final class MyNumber {

        private final long value;

        MyNumber(long value) {
            this.value = value;
        }

        long getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (the @Mock field)
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the mock to avoid cross‑test interference
        reset(mockConverter);
        // Close the Mockito context
        mocks.close();
    }

    private static Stream<Arguments> validNumericProvider() {
        return Stream.of(// Direct Long value
        Arguments.of("Direct Long value", 1622548800000L, 1622548800000L), // Integer value
        Arguments.of("Integer value", 12345, 12345L), // String containing a numeric value
        Arguments.of("String numeric", "12345", 12345L));
    }

    private static Stream<Arguments> validDateTimeProvider() {
        Date date = new Date(1622548800000L);
        Timestamp ts = Timestamp.valueOf("2021-06-01 12:00:00");
        Instant instant = Instant.ofEpochMilli(1622548800000L);
        return Stream.of(Arguments.of("java.util.Date", date, 1622548800000L), Arguments.of("java.sql.Timestamp", ts, ts.getTime()), Arguments.of("java.time.Instant", instant, 1622548800000L));
    }

    private static Stream<Arguments> validJavaTimeProvider() {
        // Helper constants
        ZoneOffset utc = ZoneOffset.UTC;
        LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 0, 0);
        long ldtMillis = ldt.atZone(utc).toInstant().toEpochMilli();
        LocalDate ld = LocalDate.of(2021, 6, 1);
        long ldMillis = ld.atStartOfDay(utc).toInstant().toEpochMilli();
        ZonedDateTime zdt = ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris"));
        long zdtMillis = zdt.toInstant().toEpochMilli();
        OffsetDateTime odt = OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2));
        long odtMillis = odt.toInstant().toEpochMilli();
        Year year = Year.of(2021);
        long yearMillis = year.atDay(1).atStartOfDay(utc).toInstant().toEpochMilli();
        Duration duration = Duration.ofHours(5).plusMinutes(30);
        // epoch + duration
        long durationMillis = duration.toMillis();
        return Stream.of(Arguments.of("LocalDateTime (UTC)", ldt, ldtMillis), Arguments.of("LocalDate (UTC start of day)", ld, ldMillis), Arguments.of("ZonedDateTime (Europe/Paris)", zdt, zdtMillis), Arguments.of("OffsetDateTime (+02:00)", odt, odtMillis), Arguments.of("Year (first day UTC)", year, yearMillis), Arguments.of("Duration (epoch + duration)", duration, durationMillis));
    }

    private static Stream<Arguments> nonNumericStringProvider() {
        return Stream.of(Arguments.of("Non‑numeric string", "abc123"), Arguments.of("Empty string", ""), Arguments.of("Whitespace‑only string", "   "), Arguments.of("Decimal string", "12345.67"));
    }

    private static Stream<Arguments> invalidDoubleProvider() {
        return Stream.of(Arguments.of("NaN double value", Double.NaN), Arguments.of("Positive Infinity double value", Double.POSITIVE_INFINITY));
    }

    /**
     * Verify that a numeric value supplied via the {@link Converter}
     * is correctly turned into a {@link Calendar} whose epoch‑millis
     * matches the supplied long.
     */
    @Test
    void toCalendar_usesLongFromConverter() {
        // GIVEN
        // any object – the converter decides how to turn it into a long
        Object source = "123456789";
        long expectedMillis = 1_234_567_890L;
        when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expectedMillis);
        // WHEN
        Calendar result = NumberConversions.toCalendar(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar time should reflect the long value returned by the Converter");
        // Verify that the converter was asked exactly once for a Long conversion
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    /**
     * Verify handling of a {@code null} source object – the mocked
     * converter returns {@code 0L}, and the calendar should represent the epoch.
     */
    @Test
    void toCalendar_nullSourceMapsToEpoch() {
        // GIVEN
        Object source = null;
        when(mockConverter.convert(isNull(), eq(Long.class))).thenReturn(0L);
        // WHEN
        Calendar result = NumberConversions.toCalendar(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(0L, result.getTimeInMillis(), "A null source should be converted to epoch (0 ms) by the mocked Converter");
        verify(mockConverter, times(1)).convert(isNull(), eq(Long.class));
    }

    /**
     * Verify that negative epoch values are preserved.
     */
    @Test
    void toCalendar_negativeMillis() {
        // GIVEN
        Object source = -987654321L;
        long expectedMillis = -987_654_321L;
        when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expectedMillis);
        // WHEN
        Calendar result = NumberConversions.toCalendar(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTimeInMillis(), "Negative millisecond values should be reflected in the Calendar");
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    /**
     * Valid numeric conversions where the {@code Converter} argument is {@code null}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumericProvider")
    void toCalendar_validNumericConversions(String description, Object from, long expectedMillis) {
        Calendar cal = NumberConversions.toCalendar(from, null);
        assertNotNull(cal, "Calendar must not be null");
        assertEquals(expectedMillis, cal.getTimeInMillis(), () -> "Expected epoch millis " + expectedMillis + " for input: " + from);
    }

    /**
     * Valid date/time object conversions (converter = null).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validDateTimeProvider")
    void toCalendar_validDateTimeConversions(String description, Object from, long expectedMillis) {
        Calendar cal = NumberConversions.toCalendar(from, null);
        assertNotNull(cal);
        assertEquals(expectedMillis, cal.getTimeInMillis(), () -> "Expected epoch millis " + expectedMillis + " for " + description);
    }

    /**
     * Valid conversions for additional java.time types (converter = null).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validJavaTimeProvider")
    void toCalendar_validJavaTimeTypes(String description, Object from, long expectedMillis) {
        Calendar cal = NumberConversions.toCalendar(from, null);
        assertNotNull(cal);
        assertEquals(expectedMillis, cal.getTimeInMillis(), () -> "Expected epoch millis " + expectedMillis + " for " + description);
    }

    /**
     * Custom converter that knows how to turn {@code MyNumber} into a long.
     */
    @Test
    void toCalendar_customConverterHandlesMyNumber() {
        // GIVEN
        MyNumber myNumber = new MyNumber(777L);
        when(mockConverter.convert(eq(myNumber), eq(Long.class))).thenReturn(777L);
        // WHEN
        Calendar cal = NumberConversions.toCalendar(myNumber, mockConverter);
        // THEN
        assertNotNull(cal);
        assertEquals(777L, cal.getTimeInMillis(), "Calendar should reflect the value supplied by the custom converter");
        verify(mockConverter, times(1)).convert(eq(myNumber), eq(Long.class));
    }

    /**
     * Custom converter that throws a {@link RuntimeException};
     * the exception must propagate unchanged.
     */
    @Test
    void toCalendar_customConverterThrowsRuntimeException() {
        // GIVEN
        String source = "123";
        RuntimeException ex = new RuntimeException("boom");
        when(mockConverter.convert(eq(source), eq(Long.class))).thenThrow(ex);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> NumberConversions.toCalendar(source, mockConverter), "Exception from the converter should be propagated");
        assertSame(ex, thrown, "The same RuntimeException instance should be thrown");
    }

    @Test
    void toCalendar_nullSourceThrowsNPE() {
        // When the source is null and no converter is supplied, toLong will NPE.
        assertThrows(NullPointerException.class, () -> NumberConversions.toCalendar(null, null), "Null source without a converter should result in NullPointerException");
    }

    @Test
    void toCalendar_unsupportedBooleanThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCalendar(true, null), "Boolean cannot be converted to long");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonNumericStringProvider")
    void toCalendar_nonNumericStringThrowsNumberFormatException(String description, String input) {
        assertThrows(NumberFormatException.class, () -> NumberConversions.toCalendar(input, null), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidDoubleProvider")
    void toCalendar_invalidDoubleThrowsIllegalArgumentException(String description, Double value) {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCalendar(value, null), description);
    }
}
