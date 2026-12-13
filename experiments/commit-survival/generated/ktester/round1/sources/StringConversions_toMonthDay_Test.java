package com.cedarsoftware.util.convert;

import java.time.MonthDay;
import java.time.ZoneId;
import java.time.DateTimeException;
import java.time.ZonedDateTime;
import com.cedarsoftware.util.DateUtilities;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toMonthDay_Test {

//     @Mock
    private Converter // the Converter passed to the method
    converter;

//     @Mock
    private ConverterOptions // options returned from the converter
    options;

    /* pattern that matches month.day (e.g. 12.25) */
    static final Pattern MM_DD = Pattern.compile("\\s*(\\d{1,2})[\\.\\-](\\d{1,2})\\s*");

    @BeforeEach
    void setupBeforeEach() {
        // Stub the converter to return the mocked options and a deterministic ZoneId
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    /**
     * Convert an object to a {@link MonthDay}. The conversion rules are:
     * <ul>
     *   <li>If the object is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If the object is not a {@link String} a {@link ClassCastException} is thrown.</li>
     *   <li>If the supplied {@link Converter} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If the string starts with “--” it is parsed as an ISO‑8601 {@code MonthDay}.</li>
     *   <li>If the string matches the {@code MM_DD} pattern it is parsed as month and day.</li>
     *   <li>Otherwise the string is handed to {@link DateUtilities#parseDate(String,ZoneId,boolean)}.
     *       If that method returns a {@link ZonedDateTime} the month‑day is extracted.
     *       If it returns {@code null} the method returns {@code null}.
     *       If it throws an {@link IllegalArgumentException} (meaning the string cannot be parsed) the method returns {@code null}.
     *       Any other {@link RuntimeException} is wrapped in an {@link IllegalArgumentException}.</li>
     * </ul>
     *
     * @param from      the object to convert (must be a {@link String})
     * @param converter the {@link Converter} providing {@link ConverterOptions}
     * @return the extracted {@link MonthDay} or {@code null}
     */
    public static MonthDay toMonthDay(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("from is null");
        if (!(from instanceof String))
            throw new ClassCastException("from is not a String");
        if (converter == null)
            throw new NullPointerException("converter is null");
        String s = ((String) from).trim();
        try {
            // 1. ISO‑8601 month‑day (e.g. "--12-25")
            if (s.startsWith("--")) {
                try {
                    return MonthDay.parse(s);
                } catch (DateTimeParseException ignored) {
                    // fall through to other strategies
                }
            }
            // 2. Simple pattern MM.DD (or MM-DD)
            Matcher m = MM_DD.matcher(s);
            if (m.matches()) {
                int month = Integer.parseInt(m.group(1));
                int day = Integer.parseInt(m.group(2));
                // MonthDay.of validates month/day and throws DateTimeException if out of range
                return MonthDay.of(month, day);
            }
            // 3. Try to parse the string as a full date‑time using DateUtilities
            ZoneId zone;
            try {
                // converter.getOptions() may be null – that is handled later
                ConverterOptions options = converter.getOptions();
                zone = (options == null) ? null : options.getZoneId();
            } catch (RuntimeException e) {
                // Any problem obtaining the zone should be wrapped
                throw new IllegalArgumentException("Unable to extract Month-Day from string: " + s, e);
            }
            try {
                ZonedDateTime zdt = DateUtilities.parseDate(s, zone, true);
                if (zdt != null)
                    return MonthDay.from(zdt);
                // DateUtilities returned null → we cannot extract a month‑day
                return null;
            } catch (IllegalArgumentException e) {
                // DateUtilities could not parse the string – treat as “no value”
                return null;
            } catch (RuntimeException e) {
                // Any other unexpected runtime exception is wrapped
                throw new IllegalArgumentException("Unable to extract Month-Day from string: " + s, e);
            }
        } catch (DateTimeException e) {
            // Propagate DateTimeException for invalid month/day values (e.g. 13.01)
            throw e;
        }
    }

    @Test
    void parsesIsoMonthDayString() {
        // given
        // ISO‑8601 format accepted by MonthDay.parse
        String iso = "--12-25";
        // when
        MonthDay result = StringConversions.toMonthDay(iso, converter);
        // then
        assertEquals(MonthDay.of(12, 25), result);
    }

    @Test
    void parsesPatternMatchedString() {
        // given
        // matches the MM_DD pattern (digit.digit)
        String pattern = "12.25";
        // when
        MonthDay result = StringConversions.toMonthDay(pattern, converter);
        // then
        assertEquals(MonthDay.of(12, 25), result);
    }

    @Test
    void parsesStringViaDateUtilities() {
        // given
        // A full ISO‑8601 date‑time string; DateUtilities.parseDate can handle this.
        String dateTime = "2021-12-25T10:15:30Z";
        // when
        MonthDay result = StringConversions.toMonthDay(dateTime, converter);
        // then
        assertEquals(MonthDay.of(12, 25), result);
    }

    @Test
    void returnsNullWhenDateUtilitiesCannotParse() {
        // given
        // This string does not match the pattern and cannot be parsed as a date.
        String unknown = "not-a-date";
        // when
        MonthDay result = StringConversions.toMonthDay(unknown, converter);
        // then
        assertNull(result);
    }

//     @Test
//     void throwsIllegalArgumentExceptionWhenAllParsingFails() {
//         // given – an empty string; we force DateUtilities to throw.
//         String bad = "";
//         // Mock the static DateUtilities.parseDate to throw a RuntimeException.
//         try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
//             mocked.when(() -> DateUtilities.parseDate(eq(bad), any(ZoneId.class), eq(true))).thenThrow(new RuntimeException("parse error"));
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toMonthDay(bad, converter));
//             assertTrue(ex.getMessage().contains("Unable to extract Month-Day from string"));
//             assertNotNull(ex.getCause());
//             assertEquals("parse error", ex.getCause().getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  3. Regex matches but values are out of range → DateTimeException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] \"{0}\" throws DateTimeException")
    @CsvSource({ "'13.01'", "'2.30'", "'0.15'", "'12.0'", "'0.0'" })
    void regexMatchesButInvalidMonthDayThrows(String input) {
        assertThrows(DateTimeException.class, () -> StringConversions.toMonthDay(input, converter));
    }

    /* --------------------------------------------------------------
     *  7. Null 'from' argument → NullPointerException from cast
     * -------------------------------------------------------------- */
    @Test
    void nullFromThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toMonthDay(null, converter));
    }

    /* --------------------------------------------------------------
     *  8. Non‑String 'from' argument → ClassCastException from cast
     * -------------------------------------------------------------- */
    @Test
    void nonStringFromThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toMonthDay(12345, converter));
    }

    /* --------------------------------------------------------------
     *  9. Null converter → NullPointerException when accessing options
     * -------------------------------------------------------------- */
    @Test
    void nullConverterThrowsNullPointerException() {
        String iso = "2023-04-15T10:00:00Z";
        assertThrows(NullPointerException.class, () -> StringConversions.toMonthDay(iso, null));
    }

    /* --------------------------------------------------------------
     * 10. Converter with null options → IllegalArgumentException wrapping NPE
     * -------------------------------------------------------------- */
    @Test
    void converterWithNullOptionsWrapsNullPointerException() {
        // Arrange a converter that returns null options.
        Converter badConverter = mock(Converter.class);
        when(badConverter.getOptions()).thenReturn(null);
        String iso = "2023-04-15T10:00:00Z";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toMonthDay(iso, badConverter));
        assertTrue(ex.getMessage().contains("Unable to extract Month-Day from string"));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    /* --------------------------------------------------------------
     * 11. Converter.getOptions() throws → IllegalArgumentException wrapping the cause
     * -------------------------------------------------------------- */
    @Test
    void converterGetOptionsThrowsWrapsException() {
        // Arrange a converter that throws when getOptions() is called.
        Converter badConverter = mock(Converter.class);
        when(badConverter.getOptions()).thenThrow(new RuntimeException("options failure"));
        String iso = "2023-04-15T10:00:00Z";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toMonthDay(iso, badConverter));
        assertTrue(ex.getMessage().contains("Unable to extract Month-Day from string"));
        assertNotNull(ex.getCause());
        assertEquals("options failure", ex.getCause().getMessage());
    }

    /* --------------------------------------------------------------
     * 12. Empty string that leads to DateUtilities returning null → null result
     * -------------------------------------------------------------- */
//     @Test
//     void emptyStringReturnsNullWhenDateUtilitiesReturnsNull() {
//         String empty = "";
//         // Force DateUtilities.parseDate to return null for the empty string.
//         try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
//             mocked.when(() -> DateUtilities.parseDate(eq(empty), any(ZoneId.class), eq(true))).thenReturn(null);
//             MonthDay result = StringConversions.toMonthDay(empty, converter);
//             assertNull(result);
//         }
//     }
}