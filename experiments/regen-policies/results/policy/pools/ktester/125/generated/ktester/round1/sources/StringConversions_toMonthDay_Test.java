package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.time.format.DateTimeParseException;
import static org.mockito.ArgumentMatchers.*;
import com.cedarsoftware.util.DateUtilities;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringConversions_toMonthDay_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * A real {@link Converter} instance used for the simple ISO‑parsing tests.
     */
    private Converter realConverter;

    /**
     * A mock {@link Converter} that returns a controllable {@link ConverterOptions}.
     */
    private Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} – only the {@code getZoneId()} method is required.
     */
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock for the abstract ConverterOptions.
        ConverterOptions defaultOptions = Mockito.mock(ConverterOptions.class);
        // Use the mock when constructing real Converter instances.
        converter = new Converter(defaultOptions);
        realConverter = new Converter(defaultOptions);
        // Set up the dedicated mock converter used in the DateUtilities fallback tests.
        mockConverter = Mockito.mock(Converter.class);
        mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    /**
     * When the input string follows the ISO‑8601 month‑day format,
     * {@code MonthDay.parse} succeeds and the method returns the parsed value.
     */
    @Test
    void parsesIsoMonthDayString() {
        // ISO‑8601 month‑day representation (the leading "--" is required).
        String input = "--12-25";
        MonthDay result = StringConversions.toMonthDay(input, converter);
        assertEquals(MonthDay.of(12, 25), result, "The ISO‑8601 month‑day string should be parsed correctly.");
    }

    /**
     * When ISO parsing fails but the string matches the {@code MM_DD} pattern,
     * the method extracts the month and day via the regular expression.
     */
    @Test
    void parsesPatternMonthDayString() {
        // Matches the pattern "^(\\d{1,2}).(\\d{1,2})$" – here we use a slash as the separator.
        String input = "3/07";
        MonthDay result = StringConversions.toMonthDay(input, converter);
        assertEquals(MonthDay.of(3, 7), result, "The MM_DD pattern should be recognised and parsed into a MonthDay.");
    }

    /**
     * When the string does not match the ISO format nor the {@code MM_DD} pattern,
     * the method falls back to {@code DateUtilities.parseDate}.  For an unparsable
     * value {@code parseDate} returns {@code null}, and the conversion method
     * should consequently return {@code null}.
     */
    @Test
    void returnsNullWhenDateUtilitiesCannotParse() {
        // This string is not a valid date in any of the formats that DateUtilities knows.
        String input = "not-a-date-at-all";
        MonthDay result = StringConversions.toMonthDay(input, converter);
        assertNull(result, "When DateUtilities.parseDate returns null the conversion should also return null.");
    }

    @Test
    void patternMonthOutOfRangeThrowsDateTimeException() {
        // month 13 is invalid
        String input = "13-01";
        assertThrows(DateTimeException.class, () -> StringConversions.toMonthDay(input, realConverter), "MonthDay.of(13,1) must throw DateTimeException");
    }

    @Test
    void patternDayOutOfRangeThrowsDateTimeException() {
        // February 30th does not exist
        String input = "02-30";
        assertThrows(DateTimeException.class, () -> StringConversions.toMonthDay(input, realConverter), "MonthDay.of(2,30) must throw DateTimeException");
    }

    /* -------------------------------------------------------------
     *  3. DateUtilities fallback – successful ZonedDateTime
     * ------------------------------------------------------------- */
    @Test
    void dateUtilitiesReturnsZonedDateTime() {
        String input = "2023-04-15T10:20:30Z";
        // Mock ConverterOptions to return UTC (any zone works for the test)
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        ZonedDateTime zdt = ZonedDateTime.of(2023, 4, 15, 10, 20, 30, 0, ZoneOffset.UTC);
        try (MockedStatic<DateUtilities> mocked = Mockito.mockStatic(DateUtilities.class)) {
            mocked.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenReturn(zdt);
            MonthDay result = StringConversions.toMonthDay(input, mockConverter);
            assertEquals(MonthDay.of(4, 15), result, "DateUtilities should supply a ZonedDateTime from which month/day are extracted.");
        }
    }

    /* -------------------------------------------------------------
     *  4. DateUtilities fallback – returns null
     * ------------------------------------------------------------- */
    @Test
    void dateUtilitiesReturnsNull() {
        String input = "invalid-date";
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        try (MockedStatic<DateUtilities> mocked = Mockito.mockStatic(DateUtilities.class)) {
            mocked.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenReturn(null);
            MonthDay result = StringConversions.toMonthDay(input, mockConverter);
            assertNull(result, "When DateUtilities returns null the conversion should also return null.");
        }
    }

    /* -------------------------------------------------------------
     *  5. DateUtilities fallback – throws exception
     * ------------------------------------------------------------- */
    @Test
    void dateUtilitiesThrowsExceptionWrappedInIllegalArgumentException() {
        String input = "bad-date";
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        RuntimeException cause = new RuntimeException("boom");
        try (MockedStatic<DateUtilities> mocked = Mockito.mockStatic(DateUtilities.class)) {
            mocked.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenThrow(cause);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toMonthDay(input, mockConverter), "DateUtilities exception must be wrapped in IllegalArgumentException");
            assertTrue(ex.getMessage().contains("Unable to extract Month-Day from string: " + input));
            assertSame(cause, ex.getCause(), "The original exception should be set as the cause of the IllegalArgumentException.");
        }
    }

    /* -------------------------------------------------------------
     *  6. Null `from` argument
     * ------------------------------------------------------------- */
    @Test
    void nullFromThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toMonthDay(null, realConverter), "Passing null as the source value should result in NPE from MonthDay.parse(null).");
    }

    /* -------------------------------------------------------------
     *  7. Non‑String `from` argument
     * ------------------------------------------------------------- */
    @Test
    void nonStringFromThrowsClassCastException() {
        Integer notAString = 123;
        assertThrows(ClassCastException.class, () -> StringConversions.toMonthDay(notAString, realConverter), "A non‑String source should cause a ClassCastException at the cast site.");
    }

    /* -------------------------------------------------------------
     *  8. Null `converter` argument – triggers NPE in fallback path
     * ------------------------------------------------------------- */
    @Test
    void nullConverterThrowsNullPointerExceptionWhenFallbackIsNeeded() {
        // Use a value that will fail ISO parsing and the regex, forcing the DateUtilities path.
        String input = "some-random-text";
        // The method will attempt `converter.getOptions()` -> NPE
        assertThrows(NullPointerException.class, () -> StringConversions.toMonthDay(input, null), "A null converter should cause NullPointerException when the fallback path accesses it.");
    }

    /* -------------------------------------------------------------
     *  9. Empty string – falls through to DateUtilities which returns null
     * ------------------------------------------------------------- */
    @Test
    void emptyStringResultsInNullWhenDateUtilitiesReturnsNull() {
        String input = "";
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        try (MockedStatic<DateUtilities> mocked = Mockito.mockStatic(DateUtilities.class)) {
            mocked.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenReturn(null);
            MonthDay result = StringConversions.toMonthDay(input, mockConverter);
            assertNull(result, "Empty string should ultimately return null when DateUtilities cannot parse it.");
        }
    }
}
