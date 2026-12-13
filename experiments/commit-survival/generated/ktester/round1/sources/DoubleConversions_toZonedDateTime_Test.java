package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toZonedDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields for each test.
        mocks = MockitoAnnotations.openMocks(this);
        // The Converter always provides its options; we mock the zone to be UTC for deterministic results.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito open mocks to avoid memory leaks.
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void toZonedDateTime_givenInstant_returnsZonedDateTimeInConverterZone() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-15T12:34:56.123Z");
        // WHEN
        ZonedDateTime result = DoubleConversions.toZonedDateTime(instant, mockConverter);
        // THEN
        ZonedDateTime expected = instant.atZone(ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_givenDate_returnsZonedDateTimeInConverterZone() {
        // GIVEN
        Instant instant = Instant.parse("2022-07-04T08:15:30Z");
        Date date = Date.from(instant);
        // WHEN
        ZonedDateTime result = DoubleConversions.toZonedDateTime(date, mockConverter);
        // THEN
        ZonedDateTime expected = instant.atZone(ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_givenLocalDateTime_usesConverterZone() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, Month.DECEMBER, 31, 23, 59, 59);
        // Convert the LocalDateTime to an Instant assuming the converter's zone (UTC) for comparison.
        Instant instant = ldt.atZone(ZoneId.of("UTC")).toInstant();
        // WHEN
        ZonedDateTime result = DoubleConversions.toZonedDateTime(ldt, mockConverter);
        // THEN
        ZonedDateTime expected = instant.atZone(ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_givenNull_returnsNull() {
        // GIVEN
        Object nullInput = null;
        // WHEN
        ZonedDateTime result = DoubleConversions.toZonedDateTime(nullInput, mockConverter);
        // THEN
        assertNull(result);
    }

    @Test
    @DisplayName("Null converter argument should cause NullPointerException")
    void test_null_converter() {
        // GIVEN
        Date someDate = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(someDate, null), "Method should throw NPE when converter is null");
    }

    @Test
    @DisplayName("Converter returns null options – should cause NullPointerException")
    void test_null_converter_options() {
        // GIVEN
        Converter mockConverterWithNullOptions = mock(Converter.class);
        when(mockConverterWithNullOptions.getOptions()).thenReturn(null);
        Date someDate = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(someDate, mockConverterWithNullOptions), "Method should throw NPE when converter.getOptions() returns null");
    }

    @Test
    @DisplayName("Converter options contain null ZoneId – should cause NullPointerException")
    void test_null_zone_id() {
        // GIVEN
        ConverterOptions mockOptionsWithNullZone = mock(ConverterOptions.class);
        when(mockOptionsWithNullZone.getZoneId()).thenReturn(null);
        Converter mockConverterWithNullZoneId = mock(Converter.class);
        when(mockConverterWithNullZoneId.getOptions()).thenReturn(mockOptionsWithNullZone);
        Date someDate = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(someDate, mockConverterWithNullZoneId), "Method should throw NPE when options.getZoneId() returns null");
    }

    @Test
    @DisplayName("Null source object should cause NullPointerException")
    void test_null_from() {
        // GIVEN
        // Using the regular mockConverter (which returns a valid ZoneId)
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(nullFrom, mockConverter), "Method should throw NPE when source object is null");
    }

    @Test
    @DisplayName("Unsupported source type should cause IllegalArgumentException")
    void test_unsupported_type() {
        // GIVEN
        // not a date/time type
        Object unsupported = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toZonedDateTime(unsupported, mockConverter), "Method should throw IllegalArgumentException for unsupported source types");
    }

    @Test
    @DisplayName("Invalid date string should cause DateTimeParseException")
    void test_invalid_string_format() {
        // GIVEN
        String badString = "not-a-date";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> DoubleConversions.toZonedDateTime(badString, mockConverter), "Method should throw DateTimeParseException when parsing an invalid date string");
    }
}
