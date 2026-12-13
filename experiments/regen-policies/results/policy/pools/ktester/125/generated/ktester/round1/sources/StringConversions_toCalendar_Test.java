package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.time.*;
import java.time.format.DateTimeParseException;
// <-- added static import
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCalendar_Test {

    /**
     * The Converter instance used for all tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Converter that supplies a mock ConverterOptions returning UTC.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        this.converter = mockConverter;
    }

    /**
     * Verify that a valid ISO‑8601 date‑time string is converted to a {@link Calendar}
     * whose instant and time‑zone match the expected values.
     */
    @Test
    void testToCalendar_WithValidIsoString_ReturnsCorrectCalendar() {
        // GIVEN
        String isoString = "2023-03-25T12:34:56Z";
        ZonedDateTime expectedZdt = ZonedDateTime.parse(isoString);
        // WHEN
        Calendar result = StringConversions.toCalendar(isoString, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(expectedZdt.toInstant().toEpochMilli(), result.getTimeInMillis(), "Calendar epoch milliseconds should match the ZonedDateTime instant");
        ZoneId expectedZone = expectedZdt.getZone();
        TimeZone calendarTz = result.getTimeZone();
        assertEquals(expectedZone.getId(), calendarTz.getID(), "Calendar time‑zone should match the ZonedDateTime zone");
    }

    /**
     * Verify that when the underlying {@code toZonedDateTime} conversion cannot produce a
     * {@link ZonedDateTime} (e.g., the string is not parseable) the method returns {@code null}.
     * The {@code StringConversions#toZonedDateTime} implementation returns {@code null}
     * for unparsable strings, so we use an obviously invalid value.
     */
    @Test
    void testToCalendar_WithInvalidString_ReturnsNull() {
        // GIVEN
        String invalid = "not-a-date-time";
        // WHEN
        Calendar result = StringConversions.toCalendar(invalid, converter);
        // THEN
        assertNull(result, "Result should be null when the input cannot be parsed to ZonedDateTime");
    }

    @Test
    void testToCalendar_WithEpochStart_ReturnsZeroInstantUtcCalendar() {
        // GIVEN
        String isoString = "1970-01-01T00:00:00Z";
        ZonedDateTime expectedZdt = ZonedDateTime.parse(isoString);
        // WHEN
        Calendar result = StringConversions.toCalendar(isoString, converter);
        // THEN
        assertNotNull(result);
        assertEquals(0L, result.getTimeInMillis(), "Epoch start should yield 0 milliseconds");
        assertEquals("UTC", result.getTimeZone().getID(), "Time zone for epoch start should be UTC (source zone)");
    }

    @Test
    void testToCalendar_WithUserZoneConversion_ReturnsCalendarInUserZone() {
        // GIVEN
        String input = "2023-03-15T10:30:00+02:00[Europe/Paris]";
        // The instant represented is 2023‑03‑15T08:30:00Z.
        Instant expectedInstant = Instant.parse("2023-03-15T08:30:00Z");
        // Mock a Converter whose options.zoneId is America/New_York.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        // WHEN
        Calendar result = StringConversions.toCalendar(input, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(expectedInstant.toEpochMilli(), result.getTimeInMillis(), "Calendar should contain the correct epoch milliseconds");
        assertEquals("America/New_York", result.getTimeZone().getID(), "Calendar should be created with the user zone from ConverterOptions");
    }

    @Test
    void testToCalendar_WithNullInputString_ThrowsNullPointerException() {
        // GIVEN
        String nullString = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toCalendar(nullString, converter), "Casting null to String should throw NPE");
    }

    @Test
    void testToCalendar_WithNonStringInput_ThrowsClassCastException() {
        // GIVEN
        Object nonString = new Object();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toCalendar(nonString, converter), "Providing a non‑String argument should cause a ClassCastException");
    }

    @Test
    void testToCalendar_WithNullConverter_ThrowsNullPointerException() {
        // GIVEN
        String isoString = "2023-01-01T00:00:00Z";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toCalendar(isoString, null), "Dereferencing a null converter should throw NPE");
    }

    @Test
    void testToCalendar_WithConverterHavingNullOptions_ThrowsNullPointerException() {
        // GIVEN
        String isoString = "2023-01-01T00:00:00Z";
        Converter mockConverter = Mockito.mock(Converter.class);
        // options == null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toCalendar(isoString, mockConverter), "Null options should cause NPE when getZoneId() is invoked");
    }

    @Test
    void testToCalendar_WithConverterHavingNullZoneId_ThrowsNullPointerException() {
        // GIVEN
        String isoString = "2023-01-01T00:00:00Z";
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // zoneId == null
        when(mockOptions.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toCalendar(isoString, mockConverter), "Null ZoneId should cause NPE inside withZoneSameInstant");
    }

    @Test
    void testToCalendar_WhenToZonedDateTimeReturnsNull_ShouldReturnNull() {
        // GIVEN
        String input = "invalid-date-string";
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class)) {
            // Mock the static helper to return null for this specific call.
            mocked.when(() -> StringConversions.toZonedDateTime(input, converter)).thenReturn(null);
            // WHEN
            Calendar result = StringConversions.toCalendar(input, converter);
            // THEN
            assertNull(result, "When toZonedDateTime returns null the method must return null");
            // Verify that the static method was invoked exactly once.
            mocked.verify(() -> StringConversions.toZonedDateTime(input, converter));
        }
    }

    @Test
    void testToCalendar_WhenToZonedDateTimeThrowsDateTimeParseException_Propagates() {
        // GIVEN
        String badInput = "not-a-date";
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class)) {
            mocked.when(() -> StringConversions.toZonedDateTime(badInput, converter)).thenThrow(DateTimeParseException.class);
            // WHEN / THEN
            assertThrows(DateTimeParseException.class, () -> StringConversions.toCalendar(badInput, converter), "DateTimeParseException should propagate unchanged");
        }
    }
}
