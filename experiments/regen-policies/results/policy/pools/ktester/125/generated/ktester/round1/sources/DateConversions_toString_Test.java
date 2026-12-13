package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toString_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for each test.
        mocks = MockitoAnnotations.openMocks(this);
        // Default stubbing – each test can override the zone as needed.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset mock interactions and close the mock context.
        reset(mockConverter, mockOptions);
        mocks.close();
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// 2023-03-15T12:34:56.789Z in UTC
        Arguments.of(Date.from(Instant.parse("2023-03-15T12:34:56.789Z")), ZoneId.of("UTC"), "2023-03-15T12:34:56.789+00:00"), // 2023-01-15T12:00:00.000Z -> America/New_York (UTC‑05:00, no DST)
        Arguments.of(Date.from(Instant.parse("2023-01-15T12:00:00.000Z")), ZoneId.of("America/New_York"), "2023-01-15T07:00:00.000-05:00"), // 2023-06-01T00:00:00.000Z -> Asia/Tokyo (+09:00)
        Arguments.of(Date.from(Instant.parse("2023-06-01T00:00:00.000Z")), ZoneId.of("Asia/Tokyo"), "2023-06-01T09:00:00.000+09:00"));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// Unix epoch, UTC
        Arguments.of(Date.from(Instant.EPOCH), ZoneId.of("UTC"), "1970-01-01T00:00:00.000+00:00"), // Leap day 2020-02-29 23:59:59.999 UTC
        Arguments.of(Date.from(Instant.parse("2020-02-29T23:59:59.999Z")), ZoneId.of("UTC"), "2020-02-29T23:59:59.999+00:00"), // DST start in New York (2021-03-14 07:30Z => 03:30-04:00)
        Arguments.of(Date.from(Instant.parse("2021-03-14T07:30:00.000Z")), ZoneId.of("America/New_York"), "2021-03-14T03:30:00.000-04:00"), // Pre‑epoch date, UTC
        Arguments.of(// 1965-07-20T12:00:00.000Z
        new Date(-139_500_000_000L), ZoneId.of("UTC"), "1965-07-20T12:00:00.000+00:00"));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        // Helper mocks for the various exceptional scenarios
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Converter with null options
        Converter converterWithNullOptions = mock(Converter.class);
        when(converterWithNullOptions.getOptions()).thenReturn(null);
        // Converter whose options return null zoneId
        Converter converterWithNullZone = mock(Converter.class);
        ConverterOptions optionsWithNullZone = mock(ConverterOptions.class);
        when(converterWithNullZone.getOptions()).thenReturn(optionsWithNullZone);
        when(optionsWithNullZone.getZoneId()).thenReturn(null);
        return Stream.of(// Null source object
        Arguments.of(null, mockConverter, NullPointerException.class), // Null converter argument
        Arguments.of(Date.from(Instant.parse("2023-01-01T00:00:00.000Z")), null, NullPointerException.class), // Converter with null options
        Arguments.of(Date.from(Instant.parse("2023-01-01T00:00:00.000Z")), converterWithNullOptions, NullPointerException.class), // Source object not a Date (ClassCastException)
        Arguments.of("not a date", mockConverter, ClassCastException.class), // Converter with non‑null options but null zoneId
        Arguments.of(Date.from(Instant.parse("2023-01-01T00:00:00.000Z")), converterWithNullZone, NullPointerException.class));
    }

    /**
     * Verify that a Date is formatted correctly when the converter's zone is UTC.
     */
    @Test
    void toString_UtcZone_FormatsWithZ() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Date date = Date.from(Instant.parse("2023-01-02T03:04:05.006Z"));
        // WHEN
        String result = DateConversions.toString(date, mockConverter);
        // THEN
        assertEquals("2023-01-02T03:04:05.006Z", result, "The formatted string should use the UTC zone and display a literal 'Z' offset.");
    }

    /**
     * Verify that a Date is converted to the target zone and that the offset is rendered
     * correctly (e.g., -05:00).
     */
    @Test
    void toString_NonUtcZone_FormatsWithOffset() {
        // GIVEN
        ZoneId offsetMinusFive = ZoneOffset.of("-05:00");
        when(mockOptions.getZoneId()).thenReturn(offsetMinusFive);
        // Instant is the same as in the UTC test; the formatter will shift it to the target zone.
        Date date = Date.from(Instant.parse("2023-01-02T03:04:05.006Z"));
        // WHEN
        String result = DateConversions.toString(date, mockConverter);
        // THEN
        // 2023‑01‑02T03:04:05.006Z shifted to -05:00 becomes 2022‑12‑31T22:04:05.006-05:00
        assertEquals("2022-12-31T22:04:05.006-05:00", result, "The formatted string should reflect the provided non‑UTC offset.");
    }

    @ParameterizedTest(name = "[{index}] Normal case: {2}")
    @MethodSource("normalCasesProvider")
    void toString_NormalCases(Date from, ZoneId zoneId, String expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // WHEN
        String result = DateConversions.toString(from, mockConverter);
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] Edge case: {2}")
    @MethodSource("edgeCasesProvider")
    void toString_EdgeCases(Date from, ZoneId zoneId, String expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // WHEN
        String result = DateConversions.toString(from, mockConverter);
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] Exception case: {2}")
    @MethodSource("exceptionCasesProvider")
    void toString_ExceptionCases(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> DateConversions.toString(from, converter));
    }
}
