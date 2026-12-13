package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toOffsetDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @Mock
    private TimeZone mockTimeZone;

    @BeforeEach
    void setupBeforeEach() {
        // Wire the mock hierarchy: Converter -> ConverterOptions -> TimeZone
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(mockTimeZone);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockConverter, mockOptions, mockTimeZone);
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Standard conversion: +02:00
        Arguments.of("Standard conversion with +02:00 offset", LocalDateTime.of(2023, 5, 15, 10, 30, 45), 2 * 60 * 60 * 1000, OffsetDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneOffset.ofHours(2))), // Zero offset (UTC)
        Arguments.of("Conversion with zero offset (UTC)", LocalDateTime.of(2021, 12, 31, 23, 59, 59), 0, OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC)), // Negative hour offset: -05:00
        Arguments.of("Conversion with negative offset -05:00", LocalDateTime.of(2022, 3, 27, 2, 30, 0), -(5 * 60 * 60 * 1000), OffsetDateTime.of(2022, 3, 27, 2, 30, 0, 0, ZoneOffset.ofHours(-5))));
    }

    private static Stream<Arguments> nonHourlyOffsetsProvider() {
        return Stream.of(// +05:30
        Arguments.of("Positive non‑hourly offset +05:30", LocalDateTime.of(2023, 8, 15, 12, 0, 0), (5 * 60 + 30) * 60 * 1000, OffsetDateTime.of(2023, 8, 15, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30))), // -03:45
        Arguments.of("Negative non‑hourly offset -03:45", LocalDateTime.of(2023, 8, 15, 12, 0, 0), -(3 * 60 + 45) * 60 * 1000, OffsetDateTime.of(2023, 8, 15, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(-3, -45))));
    }

    private static Stream<Arguments> maxZoneOffsetsProvider() {
        return Stream.of(// +18:00
        Arguments.of("Maximum positive offset +18:00", LocalDateTime.of(2024, 1, 1, 0, 0, 0), 18 * 60 * 60 * 1000, OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(18))), // -18:00
        Arguments.of("Maximum negative offset -18:00", LocalDateTime.of(2024, 1, 1, 0, 0, 0), -18 * 60 * 60 * 1000, OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-18))));
    }

    @Test
    void toOffsetDateTime_positiveOffset() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 30, 45);
        // +02:00 offset = 2 hours = 7_200_000 ms
        int offsetMillis = 2 * 60 * 60 * 1000;
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.ofHours(2);
        OffsetDateTime expected = ldt.atOffset(expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should reflect a +02:00 zone offset");
    }

    @Test
    void toOffsetDateTime_negativeOffset() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 6, 15, 8, 0, 0);
        // -05:30 offset = -(5 hours 30 minutes) = -19_800_000 ms
        int offsetMillis = -(5 * 60 + 30) * 60 * 1000;
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.ofHoursMinutes(-5, -30);
        OffsetDateTime expected = ldt.atOffset(expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should reflect a -05:30 zone offset");
    }

    @Test
    void toOffsetDateTime_zeroOffset() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        // UTC
        when(mockTimeZone.getOffset(anyLong())).thenReturn(0);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.UTC;
        OffsetDateTime expected = ldt.atOffset(expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should be UTC when offset is zero");
    }

    @Test
    void toOffsetDateTime_nullInputThrowsClassCastException() {
        // GIVEN
        Object notALocalDateTime = "2023-01-01T12:30:45";
        when(mockTimeZone.getOffset(anyLong())).thenReturn(0);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toOffsetDateTime(notALocalDateTime, mockConverter), "Method should throw ClassCastException when source is not a LocalDateTime");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the "Valid conversions" group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionsProvider")
    void toOffsetDateTime_validConversions(String description, LocalDateTime input, int offsetMillis, OffsetDateTime expected) {
        // GIVEN
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(input, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Non‑hourly zone offsets (minutes component)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonHourlyOffsetsProvider")
    void toOffsetDateTime_nonHourlyOffsets(String description, LocalDateTime input, int offsetMillis, OffsetDateTime expected) {
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(input, mockConverter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Extreme LocalDateTime values (MAX / MIN)
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_extremeLocalDateTime_MAX() {
        // GIVEN
        LocalDateTime max = LocalDateTime.MAX;
        // UTC
        when(mockTimeZone.getOffset(anyLong())).thenReturn(0);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(max, mockConverter);
        // THEN
        OffsetDateTime expected = max.atOffset(ZoneOffset.UTC);
        assertEquals(expected, result, "Conversion of LocalDateTime.MAX with UTC offset");
    }

    @Test
    void toOffsetDateTime_extremeLocalDateTime_MIN() {
        // GIVEN
        LocalDateTime min = LocalDateTime.MIN;
        // UTC
        when(mockTimeZone.getOffset(anyLong())).thenReturn(0);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(min, mockConverter);
        // THEN
        OffsetDateTime expected = min.atOffset(ZoneOffset.UTC);
        assertEquals(expected, result, "Conversion of LocalDateTime.MIN with UTC offset");
    }

    /* --------------------------------------------------------------
     *  Maximum allowed zone offsets (±18:00)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("maxZoneOffsetsProvider")
    void toOffsetDateTime_maxZoneOffsets(String description, LocalDateTime input, int offsetMillis, OffsetDateTime expected) {
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(input, mockConverter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Sub‑second offset truncation (offset expressed in ms)
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_subSecondOffsetTruncation() {
        // GIVEN
        // 123 ms
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 14, 22, 33, 123_000_000);
        // Offset 1 234 ms → 1 second after integer division by 1000
        int offsetMillis = 1_234;
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        // WHEN
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);
        // THEN
        // 1 second
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(1);
        OffsetDateTime expected = OffsetDateTime.of(ldt, expectedOffset);
        assertEquals(expected, result, "Offset should be truncated to whole seconds (1 s) and retain the original nanosecond part");
    }

    /* --------------------------------------------------------------
     *  Null and invalid inputs for the 'from' argument
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_nullFromThrowsNullPointerException() {
        // GIVEN
        when(mockTimeZone.getOffset(anyLong())).thenReturn(0);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(null, mockConverter), "A null 'from' argument should cause a NullPointerException when cast to LocalDateTime");
    }

    @Test
    void toOffsetDateTime_invalidFromThrowsClassCastException() {
        // GIVEN
        Object notALocalDateTime = "2023-01-01T00:00";
        when(mockTimeZone.getOffset(anyLong())).thenReturn(0);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toOffsetDateTime(notALocalDateTime, mockConverter), "A non‑LocalDateTime 'from' argument should cause a ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Null and invalid converter scenarios
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_nullConverterThrowsNullPointerException() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, null), "A null converter should cause a NullPointerException when accessing its options");
    }

    @Test
    void toOffsetDateTime_converterOptionsNullThrowsNullPointerException() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45);
        // Override default stub: getOptions() returns null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter), "Null options from converter should cause a NullPointerException");
    }

    @Test
    void toOffsetDateTime_converterTimeZoneNullThrowsNullPointerException() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45);
        // Options is non‑null but its getTimeZone() returns null
        when(mockOptions.getTimeZone()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter), "Null TimeZone from options should cause a NullPointerException");
    }
}
