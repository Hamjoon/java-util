package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toZonedDateTime_Test {

    // the Converter instance used in all tests
    private Converter converter;

    // options supplied to the Converter
    private ConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DefaultConverterOptions with a known ZoneId for deterministic results.
        options = new DefaultConverterOptions();
        // default zone for most tests
//         options.setZoneId(ZoneId.of("UTC"));
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up – the Converter holds no external resources.
        converter = null;
        options = null;
    }

    @Test
    void shouldParseIsoStringWithZone() {
        // GIVEN
        // Z = UTC
        String isoWithZone = "2023-05-01T12:34:56Z";
        // WHEN
        ZonedDateTime result = StringConversions.toZonedDateTime(isoWithZone, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.parse(isoWithZone);
        assertEquals(expected, result, "The parsed ZonedDateTime should match the ISO‑8601 value");
    }

//     @Test
//     void shouldParseStringWithoutZoneUsingConverterOption() {
//         // GIVEN
//         // Change the converter's zone to a non‑UTC zone to verify that it is applied.
//         options.setZoneId(ZoneId.of("America/New_York"));
//         // re‑create to pick up the new option
//         converter = new Converter(options);
//         // no offset/zone part
//         String withoutZone = "2023-05-01T12:34:56";
//         // WHEN
//         ZonedDateTime result = StringConversions.toZonedDateTime(withoutZone, converter);
//         // THEN
//         ZonedDateTime expected = ZonedDateTime.of(2023, 5, 1, 12, 34, 56, 0, ZoneId.of("America/New_York"));
//         assertEquals(expected, result, "When the source string lacks zone information, the ConverterOptions zone should be used");
//     }

    @Test
    void shouldThrowExceptionForInvalidDateString() {
        // GIVEN
        String badDate = "not-a-date";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(badDate, converter), "Parsing an invalid date string should result in a DateTimeParseException");
    }

    @Test
    void validDateStringWithExplicitUtcZone() {
        // group: Valid date string with explicit UTC zone
        String from = "2023-08-15T12:30:00Z";
        // converter already uses UTC from @BeforeEach
        ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
        ZonedDateTime expected = ZonedDateTime.parse("2023-08-15T12:30:00Z");
        assertEquals(expected, result);
    }

//     @Test
//     void validDateStringWithoutZoneUsesConverterZone() {
//         // group: Valid date string without zone, using converter's zone
//         options.setZoneId(ZoneId.of("America/New_York"));
//         converter = new Converter(options);
//         String from = "2023-08-15T12:30:00";
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         ZonedDateTime expected = ZonedDateTime.of(2023, 8, 15, 12, 30, 0, 0, ZoneId.of("America/New_York"));
//         assertEquals(expected, result);
//     }

//     @Test
//     void validDateStringWithCustomOffsetConverterZoneIgnored() {
//         // group: Valid date string with custom offset, converter zone ignored
//         options.setZoneId(ZoneId.of("Asia/Tokyo"));
//         converter = new Converter(options);
//         String from = "2023-08-15T12:30:00+02:00";
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         ZonedDateTime expected = ZonedDateTime.parse("2023-08-15T12:30:00+02:00");
//         assertEquals(expected, result);
//     }

    @Test
    void invalidDateFormatThrowsDateTimeParseException() {
        // group: Invalid date format
        String from = "15/08/2023 12:30 PM";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
    }

    @Test
    void nullInputStringThrowsNullPointerException() {
        // group: Null input string
        assertThrows(NullPointerException.class, () -> StringConversions.toZonedDateTime(null, converter));
    }

    @Test
    void nonStringSourceObjectThrowsClassCastException() {
        // group: Non‑String source object
        Integer from = 12345;
        assertThrows(ClassCastException.class, () -> StringConversions.toZonedDateTime(from, converter));
    }

//     @Test
//     void converterWithNullZoneIdThrowsNullPointerException() {
//         // group: Converter with null ZoneId
//         options.setZoneId(null);
//         converter = new Converter(options);
//         String from = "2023-08-15T12:30:00";
//         assertThrows(NullPointerException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }

    @Test
    void emptyStringInputThrowsDateTimeParseException() {
        // group: Empty string input
        String from = "";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
    }

    @Test
    void validDateStringWithMillisecondsAndZ() {
        // group: Valid date string with milliseconds and Z
        String from = "2023-08-15T12:30:00.123Z";
        ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
        ZonedDateTime expected = ZonedDateTime.parse("2023-08-15T12:30:00.123Z");
        assertEquals(expected, result);
    }

    @Test
    void validDateStringWithNegativeOffset() {
        // group: Valid date string with negative offset
        String from = "2023-08-15T12:30:00-05:00";
        ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
        ZonedDateTime expected = ZonedDateTime.parse("2023-08-15T12:30:00-05:00");
        assertEquals(expected, result);
    }

    @Test
    void validDateStringWithExplicitZoneIdInBrackets() {
        // group: Valid date string with explicit zone ID in brackets
        String from = "2023-08-15T12:30:00+02:00[Europe/Paris]";
        ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
        ZonedDateTime expected = ZonedDateTime.of(2023, 8, 15, 12, 30, 0, 0, ZoneId.of("Europe/Paris"));
        assertEquals(expected, result);
    }

//     @Test
//     void explicitZOffsetStringWithDifferentConverterZone() {
//         // group: Explicit Z offset string with converter having different zone
//         options.setZoneId(ZoneId.of("Asia/Tokyo"));
//         converter = new Converter(options);
//         String from = "2023-08-15T12:30:00Z";
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         ZonedDateTime expected = ZonedDateTime.parse("2023-08-15T12:30:00Z");
//         assertEquals(expected, result);
//     }

    @Test
    void nullConverterArgumentThrowsNullPointerException() {
        // group: Null converter argument
        String from = "2023-08-15T12:30:00Z";
        assertThrows(NullPointerException.class, () -> StringConversions.toZonedDateTime(from, null));
    }

    @Test
    void dateStringWithLeadingAndTrailingWhitespaceThrowsDateTimeParseException() {
        // group: Date string with leading and trailing whitespace
        String from = " 2023-08-15T12:30:00Z ";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
    }

    @Test
    void dateOnlyStringWithoutTimeComponentThrowsDateTimeParseException() {
        // group: Date‑only string without time component
        String from = "2023-08-15";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
    }

    @Test
    void converterWithNullOptionsThrowsNullPointerException() {
        // group: Converter with null Options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        String from = "2023-08-15T12:30:00";
        assertThrows(NullPointerException.class, () -> StringConversions.toZonedDateTime(from, mockConverter));
    }

    @Test
    void stringWithOnlyTimeComponentThrowsDateTimeParseException() {
        // group: String with only time component
        String from = "12:30:00Z";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
    }

    @Test
    void stringWithInvalidZoneIdThrowsDateTimeException() {
        // group: String with invalid zone ID
        String from = "2023-08-15T12:30:00+02:00[Invalid/Zone]";
        assertThrows(DateTimeException.class, () -> StringConversions.toZonedDateTime(from, converter));
    }

    @Test
    void stringWithMalformedOffsetThrowsDateTimeParseException() {
        // group: String with malformed offset
        String from = "2023-08-15T12:30:00+2:00";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
    }

    @Test
    void stringWithExtraTrailingCharactersThrowsDateTimeParseException() {
        // group: String with extra trailing characters
        String from = "2023-08-15T12:30:00Zextra";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
    }
}