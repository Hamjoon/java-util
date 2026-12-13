package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toOffsetDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @Mock
    private TimeZone mockTimeZone;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // Common stubbing for the converter hierarchy.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(mockTimeZone);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Verify that no unexpected interactions occurred.
        verifyNoMoreInteractions(mockConverter, mockOptions, mockTimeZone);
        // Close the mocks to release resources.
        mocks.close();
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for valid conversions with different offsets
     * -------------------------------------------------------------- */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// UTC (zero offset)
        Arguments.of(LocalDateTime.of(2023, 3, 15, 12, 30, 45), 0L, OffsetDateTime.of(LocalDateTime.of(2023, 3, 15, 12, 30, 45), ZoneOffset.UTC)), // Positive whole‑hour offset (+02:00)
        Arguments.of(LocalDateTime.of(2023, 12, 31, 23, 59, 59), 2L * 60L * 60L * 1000L, OffsetDateTime.of(LocalDateTime.of(2023, 12, 31, 23, 59, 59), ZoneOffset.ofHours(2))), // Negative whole‑hour offset (‑05:00)
        Arguments.of(LocalDateTime.of(2022, 6, 1, 8, 0, 0), -5L * 60L * 60L * 1000L, OffsetDateTime.of(LocalDateTime.of(2022, 6, 1, 8, 0, 0), ZoneOffset.ofHours(-5))), // Non‑hourly offset (+05:30)
        Arguments.of(LocalDateTime.of(2021, 11, 7, 1, 30, 0), (5L * 60L + 30L) * 60L * 1000L, OffsetDateTime.of(LocalDateTime.of(2021, 11, 7, 1, 30, 0), ZoneOffset.ofHoursMinutes(5, 30))));
    }

    @Test
    void toOffsetDateTime_positiveTwoHourOffset() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 10, 15, 30, 45);
        // TimeZone offset is expressed in milliseconds.
        // +02:00
        when(mockTimeZone.getOffset(anyLong())).thenReturn(2 * 60 * 60 * 1000);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.of(ldt, ZoneOffset.ofHours(2));
        assertEquals(expected, result);
        verify(mockTimeZone).getOffset(anyLong());
    }

    @Test
    void toOffsetDateTime_negativeFiveHourOffset() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, Month.DECEMBER, 25, 8, 15, 0);
        // -05:00
        when(mockTimeZone.getOffset(anyLong())).thenReturn(-5 * 60 * 60 * 1000);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.of(ldt, ZoneOffset.ofHours(-5));
        assertEquals(expected, result);
        verify(mockTimeZone).getOffset(anyLong());
    }

    @Test
    void toOffsetDateTime_zeroOffset() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2020, Month.JANUARY, 1, 0, 0, 0);
        // UTC
        when(mockTimeZone.getOffset(anyLong())).thenReturn(0);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.of(ldt, ZoneOffset.UTC);
        assertEquals(expected, result);
        verify(mockTimeZone).getOffset(anyLong());
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toOffsetDateTime_validConversions(LocalDateTime input, long offsetMillis, OffsetDateTime expected) {
        // GIVEN
        when(mockTimeZone.getOffset(anyLong())).thenReturn((int) offsetMillis);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(input, mockConverter);
        // THEN
        assertEquals(expected, result, "The resulting OffsetDateTime does not match the expected value.");
        // Verify the exact interaction chain.
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
        verify(mockTimeZone).getOffset(anyLong());
    }

    /* --------------------------------------------------------------
     *  Null and invalid input tests
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_nullFrom_throwsNPE() {
        // GIVEN
        // stub to avoid NPE later
        when(mockTimeZone.getOffset(anyLong())).thenReturn(0);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(null, mockConverter), "Expected NullPointerException when 'from' is null.");
        // Verify interactions up to the point of failure.
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
        verify(mockTimeZone).getOffset(anyLong());
    }

    @Test
    void toOffsetDateTime_wrongTypeFrom_throwsClassCastException() {
        // GIVEN
        String notALocalDateTime = "2023-01-01T00:00";
        when(mockTimeZone.getOffset(anyLong())).thenReturn(0);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toOffsetDateTime(notALocalDateTime, mockConverter), "Expected ClassCastException when 'from' is not a LocalDateTime.");
        // Verify the same interaction chain as for a valid conversion.
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
        verify(mockTimeZone).getOffset(anyLong());
    }

    @Test
    void toOffsetDateTime_nullConverter_throwsNPE() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, null), "Expected NullPointerException when 'converter' is null.");
        // No interactions with mocks because the method fails before dereferencing them.
    }

    @Test
    void toOffsetDateTime_converterReturnsNullOptions_throwsNPE() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
        // override common stubbing
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter), "Expected NullPointerException when converter.getOptions() returns null.");
        // Verify that getOptions() was called; no further interactions should occur.
        verify(mockConverter).getOptions();
    }

    @Test
    void toOffsetDateTime_optionsReturnNullTimeZone_throwsNPE() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
        // override common stubbing
        when(mockOptions.getTimeZone()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter), "Expected NullPointerException when options.getTimeZone() returns null.");
        // Verify the interaction chain up to the null TimeZone.
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    /* --------------------------------------------------------------
     *  Invalid TimeZone offsets – expect DateTimeException
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_offsetNotWholeMinute_throwsDateTimeException() {
        // GIVEN: 45 seconds offset (non‑minute)
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
        // 45 seconds in ms
        when(mockTimeZone.getOffset(anyLong())).thenReturn(45_000);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter), "Expected DateTimeException for a non‑minute offset.");
        // Verify interaction chain.
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
        verify(mockTimeZone).getOffset(anyLong());
    }

    @Test
    void toOffsetDateTime_offsetBeyondMaximum_throwsDateTimeException() {
        // GIVEN: +20:00 exceeds ZoneOffset's +18:00 maximum
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
        // +20 hours in ms
        long offsetMillis = 20L * 60 * 60 * 1000;
        when(mockTimeZone.getOffset(anyLong())).thenReturn((int) offsetMillis);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter), "Expected DateTimeException for offset +20:00 (beyond allowed range).");
        // Verify interaction chain.
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
        verify(mockTimeZone).getOffset(anyLong());
    }

    @Test
    void toOffsetDateTime_offsetBeyondMinimum_throwsDateTimeException() {
        // GIVEN: -20:00 exceeds ZoneOffset's -18:00 minimum
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
        // -20 hours in ms
        long offsetMillis = -20L * 60 * 60 * 1000;
        when(mockTimeZone.getOffset(anyLong())).thenReturn((int) offsetMillis);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter), "Expected DateTimeException for offset -20:00 (below allowed range).");
        // Verify interaction chain.
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
        verify(mockTimeZone).getOffset(anyLong());
    }
}
