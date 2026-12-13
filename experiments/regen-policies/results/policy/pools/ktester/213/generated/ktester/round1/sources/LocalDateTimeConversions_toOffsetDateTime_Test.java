package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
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

    /**
     * Mocked Converter that will be passed to the static method.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mocked ConverterOptions returned by {@code mockConverter.getOptions()}.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Mocked TimeZone returned by {@code mockOptions.getTimeZone()}.
     */
    @Mock
    private TimeZone mockTimeZone;

    /**
     * Holds the {@link AutoCloseable} returned by {@link MockitoAnnotations#openMocks(Object)}.
     */
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // Default stubbing – each test can override the offset if required.
        // Use lenient stubbing to avoid UnnecessaryStubbingException for tests that
        // do not exercise these interactions (e.g., null converter, invalid source type).
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
        lenient().when(mockOptions.getTimeZone()).thenReturn(mockTimeZone);
        lenient().when(mockTimeZone.getOffset(anyLong())).thenReturn(TimeZone.getDefault().getOffset(System.currentTimeMillis()));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito session to release mock resources.
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Parses an ISO‑8601 date‑time string into a {@link LocalDateTime}.
     */
    private static LocalDateTime parseLdt(String iso) {
        return LocalDateTime.parse(iso);
    }

    /**
     * Parses an ISO‑8601 offset date‑time string into an {@link OffsetDateTime}.
     */
    private static OffsetDateTime parseOdt(String iso) {
        return OffsetDateTime.parse(iso);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// positive +02:00
        Arguments.of(parseLdt("2023-03-25T10:15:30"), 7200, "2023-03-25T10:15:30+02:00", "Convert a normal LocalDateTime with a positive (+02:00) zone offset."), // negative -05:00
        Arguments.of(parseLdt("2023-12-31T23:59:59"), -18000, "2023-12-31T23:59:59-05:00", "Convert a LocalDateTime at year‑end with a negative (-05:00) zone offset."), // zero offset (UTC)
        Arguments.of(parseLdt("2020-02-29T00:00:00"), 0, "2020-02-29T00:00:00Z", "Convert a leap‑day LocalDateTime with UTC (zero) offset."));
    }

    private static Stream<Arguments> offsetExtremeProvider() {
        return Stream.of(Arguments.of(parseLdt("2023-09-10T09:00:00"), 64800, "2023-09-10T09:00:00+18:00", "Test the maximum positive zone offset (+18:00) supported by ZoneOffset."), Arguments.of(parseLdt("2023-09-10T09:00:00"), -64800, "2023-09-10T09:00:00-18:00", "Test the maximum negative zone offset (-18:00) supported by ZoneOffset."));
    }

    private static Stream<Arguments> offsetOutOfRangeProvider() {
        return Stream.of(Arguments.of(parseLdt("2023-01-01T12:00:00"), 70000, "Offset of +70000 seconds exceeds the maximum +18:00 allowed by ZoneOffset."), Arguments.of(parseLdt("2023-01-01T12:00:00"), -70000, "Offset of -70000 seconds exceeds the minimum -18:00 allowed by ZoneOffset."));
    }

    /**
     * Verifies that a {@link LocalDateTime} is correctly converted to an {@link OffsetDateTime}
     * when the time‑zone offset is positive (e.g., UTC+02:00).
     */
    @Test
    void toOffsetDateTime_positiveOffset() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 10, 30, 45);
        // Simulate an offset of +02:00 (i.e., 2 hours = 7 200 000 ms)
        int offsetMillis = 2 * 60 * 60 * 1000;
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetMillis / 1000);
        OffsetDateTime expected = ldt.atOffset(expectedOffset);
        // WHEN
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);
        // THEN
        assertEquals(expected, actual, "The OffsetDateTime should reflect the supplied positive time‑zone offset.");
    }

    /**
     * Verifies that a {@link LocalDateTime} is correctly converted to an {@link OffsetDateTime}
     * when the time‑zone offset is negative (e.g., UTC‑05:00).
     */
    @Test
    void toOffsetDateTime_negativeOffset() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, 12, 1, 23, 15, 0);
        // Simulate an offset of -05:00 (i.e., -5 hours = -18 000 000 ms)
        int offsetMillis = -5 * 60 * 60 * 1000;
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetMillis / 1000);
        OffsetDateTime expected = ldt.atOffset(expectedOffset);
        // WHEN
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);
        // THEN
        assertEquals(expected, actual, "The OffsetDateTime should reflect the supplied negative time‑zone offset.");
    }

    /**
     * Verifies that the method throws a {@link ClassCastException} when the supplied
     * source object is not a {@link LocalDateTime}. The implementation casts directly,
     * so the exception is expected behaviour.
     */
    @Test
    void toOffsetDateTime_invalidSourceType() {
        // GIVEN
        Object notALocalDateTime = "2023-01-01T00:00";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toOffsetDateTime(notALocalDateTime, mockConverter), "Providing an object of the wrong type (String) should result in a ClassCastException.");
    }

    /**
     * Valid conversions with a variety of offsets (positive, negative, zero).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toOffsetDateTime_validConversion(LocalDateTime from, int offsetSeconds, String expectedIso, String description) {
        // GIVEN
        int offsetMillis = offsetSeconds * 1000;
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        OffsetDateTime expected = parseOdt(expectedIso);
        // WHEN
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(from, mockConverter);
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * Extreme but still valid offsets (+18:00 and -18:00).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("offsetExtremeProvider")
    void toOffsetDateTime_offsetExtreme(LocalDateTime from, int offsetSeconds, String expectedIso, String description) {
        // GIVEN
        int offsetMillis = offsetSeconds * 1000;
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        OffsetDateTime expected = parseOdt(expectedIso);
        // WHEN
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(from, mockConverter);
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * Offsets that exceed the allowed range should cause {@link DateTimeException}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("offsetOutOfRangeProvider")
    void toOffsetDateTime_offsetOutOfRange(LocalDateTime from, int offsetSeconds, String description) {
        // GIVEN
        int offsetMillis = offsetSeconds * 1000;
        when(mockTimeZone.getOffset(anyLong())).thenReturn(offsetMillis);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toOffsetDateTime(from, mockConverter), description);
    }

    @Test
    void toOffsetDateTime_nullFrom() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(nullFrom, mockConverter), "Passing null as the source object should cause a NullPointerException.");
    }

    @Test
    void toOffsetDateTime_nullConverter() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 12, 30, 45);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, null), "A null Converter leads to a NullPointerException when the method tries to access converter.getOptions().");
    }

    @Test
    void toOffsetDateTime_converterOptionsNull() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 7, 1, 8, 0, 0);
        // options = null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter), "When Converter.getOptions() returns null, a NullPointerException should be thrown.");
    }

    @Test
    void toOffsetDateTime_timeZoneNull() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 8, 20, 14, 45, 0);
        // timeZone = null
        when(mockOptions.getTimeZone()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter), "If the TimeZone inside the options is null, a NullPointerException should be thrown.");
    }
}
