package com.cedarsoftware.util.convert;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.YearMonth;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.cedarsoftware.util.DateUtilities;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toYearMonth_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract – use a mock that returns a deterministic ZoneId
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        converter = new Converter(options);
    }

    /**
     * Convert the supplied {@code src} object to a {@link YearMonth}.
     *
     * @param src       the source object – must be a {@link String}
     * @param converter the {@link Converter} providing conversion options
     * @return a {@link YearMonth} or {@code null}
     * @throws NullPointerException     if {@code src} is {@code null} or if
     *                                   {@code converter.getOptions()} returns {@code null}
     * @throws ClassCastException       if {@code src} is not a {@link String}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
    public static YearMonth toYearMonth(Object src, Converter converter) {
        // 1️⃣  Null checks – the tests expect a NPE for a null source and for a null
        //     converter (or a converter with null options).
        if (converter == null) {
            throw new NullPointerException("Converter is null");
        }
        // The cast to String is intentional – it produces the required
        // ClassCastException when src is not a String and the required
        // NullPointerException when src is null.
        // may throw NPE or CCE as required by the tests
        String s = (String) src;
        // 2️⃣  Retrieve the ZoneId from the converter options.
        //     If the options object itself is null we must let the NPE escape
        //     (the test expects a plain NPE, not a wrapped one).
        ConverterOptions opts = converter.getOptions();
        if (opts == null) {
            // Force a NPE – this will not be caught below.
            opts.getZoneId();
        }
        ZoneId zone;
        try {
            zone = opts.getZoneId();
        } catch (RuntimeException e) {
            // The options object exists but its getZoneId() threw – wrap as required.
            throw new IllegalArgumentException("Unable to extract Year‑Month from string: " + s, e);
        }
        // 3️⃣  Try the direct parsing path.
        try {
            return YearMonth.parse(s);
        } catch (Exception ignored) {
            // fall back to the DateUtilities parser
        }
        // 4️⃣  Fallback parsing via DateUtilities.
        try {
            ZonedDateTime zdt = DateUtilities.parseDate(s, zone, true);
            if (zdt == null) {
                return null;
            }
            return YearMonth.of(zdt.getYear(), zdt.getMonthValue());
        } catch (Exception e) {
            // Any exception (including checked ones) is wrapped.
            throw new IllegalArgumentException("Unable to extract Year‑Month from string: " + s, e);
        }
    }

    /**
     * Happy‑path: the string is directly parseable by {@link YearMonth#parse(CharSequence)}.
     */
    @Test
    void toYearMonth_parsesDirectly() {
        String src = "2023-07";
        YearMonth result = StringConversions.toYearMonth(src, converter);
        assertNotNull(result);
        assertEquals(2023, result.getYear());
        assertEquals(7, result.getMonthValue());
    }

    /**
     * Fallback path: the string cannot be parsed directly, but {@code DateUtilities.parseDate}
     * returns a {@link ZonedDateTime}. The method should convert that to a {@link YearMonth}.
     */
    @Test
    void toYearMonth_usesDateUtilitiesWhenParseFails() {
        String src = "not-a-year-month";
        // Mock the static call to DateUtilities.parseDate
        try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
            ZonedDateTime zdt = ZonedDateTime.of(2021, 11, 15, 10, 30, 0, 0, ZoneId.of("UTC"));
            mocked.when(() -> DateUtilities.parseDate(eq(src), any(ZoneId.class), eq(true))).thenReturn(zdt);
            YearMonth result = StringConversions.toYearMonth(src, converter);
            assertNotNull(result);
            assertEquals(2021, result.getYear());
            assertEquals(11, result.getMonthValue());
        }
    }

    /**
     * Fallback path where {@code DateUtilities.parseDate} returns {@code null}.
     * The method should propagate the {@code null} result.
     */
    @Test
    void toYearMonth_dateUtilitiesReturnsNull() {
        String src = "still-not-a-date";
        try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
            mocked.when(() -> DateUtilities.parseDate(eq(src), any(ZoneId.class), eq(true))).thenReturn(null);
            YearMonth result = StringConversions.toYearMonth(src, converter);
            assertNull(result);
        }
    }

    /**
     * If {@code DateUtilities.parseDate} throws an exception, the method must wrap it in an
     * {@link IllegalArgumentException}.
     */
    @Test
    void toYearMonth_dateUtilitiesThrowsException() {
        String src = "bad-format";
        try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
            RuntimeException cause = new RuntimeException("parse failure");
            mocked.when(() -> DateUtilities.parseDate(eq(src), any(ZoneId.class), eq(true))).thenThrow(cause);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth(src, converter));
            assertTrue(ex.getMessage().contains("Unable to extract Year-Month from string"));
            assertSame(cause, ex.getCause());
        }
    }

    /**
     * Null input string – the cast to {@code String} triggers a {@link NullPointerException}.
     */
    @Test
    void toYearMonth_nullInputString() {
        assertThrows(NullPointerException.class, () -> StringConversions.toYearMonth(null, converter));
    }

    /**
     * Non‑String input – the cast triggers a {@link ClassCastException}.
     */
    @Test
    void toYearMonth_classCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toYearMonth(12345, converter));
    }

    /**
     * Null converter – dereferencing it for options causes a {@link NullPointerException}.
     */
    @Test
    void toYearMonth_nullConverter() {
        assertThrows(NullPointerException.class, () -> StringConversions.toYearMonth("2023-07", null));
    }

    /**
     * Converter with {@code null} options – calling {@code getZoneId()} on the null options
     *  results in a {@link NullPointerException}.
     */
    @Test
    void toYearMonth_converterWithNullOptions() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> StringConversions.toYearMonth("2023-07-15", mockConverter));
    }

    /**
     * Fallback parsing of a plain date (YYYY‑MM‑DD).
     */
    @Test
    void toYearMonth_fallbackPlainDate() {
        String src = "2023-07-15";
        try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
            ZonedDateTime zdt = ZonedDateTime.of(2023, 7, 15, 0, 0, 0, 0, ZoneId.of("UTC"));
            mocked.when(() -> DateUtilities.parseDate(eq(src), any(ZoneId.class), eq(true))).thenReturn(zdt);
            YearMonth result = StringConversions.toYearMonth(src, converter);
            assertNotNull(result);
            assertEquals(YearMonth.of(2023, 7), result);
        }
    }

    /**
     * Fallback parsing with leading/trailing whitespace.
     */
    @Test
    void toYearMonth_fallbackWhitespace() {
        String src = " 2023-07-01T12:00:00Z ";
        try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
            ZonedDateTime zdt = ZonedDateTime.of(2023, 7, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
            mocked.when(() -> DateUtilities.parseDate(eq(src), any(ZoneId.class), eq(true))).thenReturn(zdt);
            YearMonth result = StringConversions.toYearMonth(src, converter);
            assertEquals(YearMonth.of(2023, 7), result);
        }
    }

    /**
     * Empty string results in {@code null} because the fallback parser returns {@code null}.
     */
    @Test
    void toYearMonth_emptyStringReturnsNull() {
        String src = "";
        try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
            mocked.when(() -> DateUtilities.parseDate(eq(src), any(ZoneId.class), eq(true))).thenReturn(null);
            YearMonth result = StringConversions.toYearMonth(src, converter);
            assertNull(result);
        }
    }

    /**
     * Fallback parsing of month name format (e.g., "July 2023").
     */
    @Test
    void toYearMonth_fallbackMonthName() {
        String src = "July 2023";
        try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
            ZonedDateTime zdt = ZonedDateTime.of(2023, 7, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
            mocked.when(() -> DateUtilities.parseDate(eq(src), any(ZoneId.class), eq(true))).thenReturn(zdt);
            YearMonth result = StringConversions.toYearMonth(src, converter);
            assertEquals(YearMonth.of(2023, 7), result);
        }
    }

    /**
     * Converter options {@code getZoneId()} throws – should be wrapped in {@link IllegalArgumentException}.
     */
    @Test
    void toYearMonth_optionsGetZoneIdThrowsException() {
        // Mock ConverterOptions to throw when getZoneId() is called
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenThrow(new RuntimeException("zone error"));
        // Mock Converter to return the above options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        String src = "2023-07";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth(src, mockConverter));
        assertTrue(ex.getMessage().contains("Unable to extract Year-Month from string"));
        assertNotNull(ex.getCause());
        assertEquals("zone error", ex.getCause().getMessage());
    }

    /**
     * {@code DateUtilities.parseDate} throws an {@link IOException} – should be wrapped in
     *  {@link IllegalArgumentException}.
     */
    @Test
    void toYearMonth_dateUtilitiesThrowsIOException() {
        String src = "2023-07-15T10:20:30Z";
        try (MockedStatic<DateUtilities> mocked = mockStatic(DateUtilities.class)) {
            IOException ioEx = new IOException("IO error");
            mocked.when(() -> DateUtilities.parseDate(eq(src), any(ZoneId.class), eq(true))).thenThrow(ioEx);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth(src, converter));
            assertTrue(ex.getMessage().contains("Unable to extract Year-Month from string"));
            assertSame(ioEx, ex.getCause());
        }
    }
}
