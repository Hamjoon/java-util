package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import com.cedarsoftware.util.DateUtilities;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toYearMonth_Test {

    private static Converter converter;

    /**
     * Real converter used for the direct‑parse test cases.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the no‑arg constructor (it creates a Converter with default options).
//         converter = new Converter();
//         realConverter = new Converter();
    }

    /**
     * Helper that creates a mock {@link Converter} whose {@link Converter#getOptions()}
     * returns a mock {@link ConverterOptions} with a deterministic {@link ZoneId}.
     */
    private static Converter mockConverterWithZone(ZoneId zone) {
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(zone);
        return mockConverter;
    }

    @Test
    @DisplayName("Valid ISO‑8601 YearMonth string is parsed directly")
    void parsesValidYearMonthString() {
        YearMonth expected = YearMonth.of(2023, 5);
        YearMonth actual = StringConversions.toYearMonth("2023-05", converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("String that is not a YearMonth but can be parsed as a date falls back to DateUtilities")
    void fallsBackToDateParsing() {
        // "2023-07-15" is not a YearMonth, but DateUtilities can parse it to a ZonedDateTime.
        YearMonth expected = YearMonth.of(2023, 7);
        YearMonth actual = StringConversions.toYearMonth("2023-07-15", converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Invalid string results in IllegalArgumentException")
    void throwsOnUnparseableString() {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth("not-a-date", converter));
    }

    @Test
    @DisplayName("Null source value causes NullPointerException")
    void throwsOnNullInput() {
        assertThrows(NullPointerException.class, () -> StringConversions.toYearMonth(null, converter));
    }

    @Test
    @DisplayName("Direct parsing – valid ISO‑8601 YearMonth string")
    void directParsing_validIsoString() {
        YearMonth expected = YearMonth.of(2023, 7);
        YearMonth actual = StringConversions.toYearMonth("2023-07", realConverter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Direct parsing – ISO‑8601 year‑month with leading zero month")
    void directParsing_leadingZeroMonth() {
        YearMonth expected = YearMonth.of(2023, 1);
        YearMonth actual = StringConversions.toYearMonth("2023-01", realConverter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Fallback – DateUtilities.parseDate returns null")
    void fallbackParseDateReturnsNull() {
        // Input is not a valid YearMonth, causing YearMonth.parse to throw.
        String input = "2023-13";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenReturn(null);
            Converter mockConverter = mockConverterWithZone(ZoneId.of("UTC"));
            YearMonth result = StringConversions.toYearMonth(input, mockConverter);
            assertNull(result, "When DateUtilities returns null the method should return null");
        }
    }

    @Test
    @DisplayName("Fallback – empty string leads to null result")
    void fallbackEmptyStringReturnsNull() {
        String input = "";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenReturn(null);
            Converter mockConverter = mockConverterWithZone(ZoneId.of("UTC"));
            YearMonth result = StringConversions.toYearMonth(input, mockConverter);
            assertNull(result);
        }
    }

    @Test
    @DisplayName("Fallback – whitespace string leads to null result")
    void fallbackWhitespaceStringReturnsNull() {
        String input = "   ";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenReturn(null);
            Converter mockConverter = mockConverterWithZone(ZoneId.of("UTC"));
            YearMonth result = StringConversions.toYearMonth(input, mockConverter);
            assertNull(result);
        }
    }

    @Test
    @DisplayName("Fallback – DateUtilities parses full date‑time with offset")
    void fallbackParseDateReturnsZonedDateTime_withOffset() {
        String input = "2023-07-15T10:20:30+02:00";
        ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(2023, 7, 15, 10, 20, 30), ZoneOffset.ofHours(2));
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenReturn(zdt);
            Converter mockConverter = mockConverterWithZone(ZoneId.of("UTC"));
            YearMonth actual = StringConversions.toYearMonth(input, mockConverter);
            assertEquals(YearMonth.of(2023, 7), actual);
        }
    }

    @Test
    @DisplayName("Fallback – DateUtilities parses date without time‑zone (midnight)")
    void fallbackParseDateReturnsZonedDateTime_withoutOffset() {
        String input = "2022-12-31";
        ZonedDateTime zdt = ZonedDateTime.of(LocalDate.of(2022, 12, 31).atStartOfDay(), ZoneId.of("UTC"));
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenReturn(zdt);
            Converter mockConverter = mockConverterWithZone(ZoneId.of("UTC"));
            YearMonth actual = StringConversions.toYearMonth(input, mockConverter);
            assertEquals(YearMonth.of(2022, 12), actual);
        }
    }

    @Test
    @DisplayName("Fallback – DateUtilities throws exception, method re‑throws IllegalArgumentException")
    void fallbackParseDateThrowsException() {
        String input = "invalid-date";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenThrow(new RuntimeException("Parsing failed"));
            Converter mockConverter = mockConverterWithZone(ZoneId.of("UTC"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth(input, mockConverter));
            assertTrue(ex.getCause() instanceof RuntimeException);
            assertEquals("Parsing failed", ex.getCause().getMessage());
        }
    }

    @Test
    @DisplayName("Null source value causes NullPointerException")
    void nullInputThrowsNPE() {
        assertThrows(NullPointerException.class, () -> StringConversions.toYearMonth(null, realConverter));
    }

    @Test
    @DisplayName("Non‑String input causes ClassCastException")
    void nonStringInputThrowsClassCastException() {
        Integer notAString = 12345;
        assertThrows(ClassCastException.class, () -> StringConversions.toYearMonth(notAString, realConverter));
    }

    @Test
    @DisplayName("Invalid ISO‑8601 string results in IllegalArgumentException")
    void invalidIsoStringThrowsIllegalArgumentException() {
        // YearMonth.parse fails, DateUtilities is mocked to throw an exception.
        String input = "not-a-date";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenThrow(new RuntimeException("Bad date"));
            Converter mockConverter = mockConverterWithZone(ZoneId.of("UTC"));
            assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth(input, mockConverter));
        }
    }
}