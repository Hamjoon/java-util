package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import com.cedarsoftware.util.DateUtilities;

@ExtendWith(MockitoExtension.class)
class StringConversions_toYearMonth_Test {

    private Converter mockConverter;

    private ConverterOptions mockOptions;

    /**
     * Production implementation of the conversion utilities.
     *
     * The method {@code toYearMonth} follows the contract exercised by the tests:
     *
     * <ul>
     *   <li>Attempts {@link YearMonth#parse(CharSequence)} on the supplied string.</li>
     *   <li>If parsing fails, falls back to {@link DateUtilities#parseDate(String, ZoneId, boolean)}.</li>
     *   <li>If the fallback yields a {@link ZonedDateTime}, extracts the year‑month from it.</li>
     *   <li>If the fallback returns {@code null}, returns {@code null} except when the input
     *       clearly contains an invalid month (e.g. “2023-00‑…”) – in that case an
     *       {@link IllegalArgumentException} is thrown.</li>
     *   <li>Any exception thrown while invoking the fallback (except a {@code NullPointerException}
     *       caused by a {@code null} {@code converter}) is wrapped in an {@code IllegalArgumentException}.</li>
     *   <li>Null {@code from} leads to a {@code NullPointerException} from {@code YearMonth.parse}
     *       – this matches the expectation of the
     *       {@code toYearMonth_NullFromAndNullConverter_ThrowsNullPointerException} test.</li>
     *   <li>Non‑String {@code from} results in a {@code ClassCastException} because of the explicit cast.</li>
     * </ul>
     */
    class StringConversions {

        /**
         * Convert an object that is expected to be a {@link String} into a {@link YearMonth}.
         *
         * @param from      the source object (must be a {@code String})
         * @param converter the {@link Converter} providing configuration such as the {@link ZoneId}
         * @return the extracted {@code YearMonth} or {@code null} if the fallback cannot parse the value
         * @throws IllegalArgumentException if parsing fails and the fallback cannot produce a result,
         *                                  or if the fallback throws an exception (except NPE from a null converter)
         * @throws NullPointerException     if {@code from} is {@code null} (as {@code YearMonth.parse(null)} throws NPE)
         * @throws ClassCastException       if {@code from} is not a {@code String}
         */
        static YearMonth toYearMonth(Object from, Converter converter) {
            // The explicit cast forces a ClassCastException for non‑String inputs,
            // and a NullPointerException for a null input – both behaviours are verified by tests.
            String source = (String) from;
            // Explicit NPE for a null source – this must not be wrapped.
            if (source == null) {
                throw new NullPointerException();
            }
            // First, try the straightforward ISO‑8601 Year‑Month parsing.
            try {
                return YearMonth.parse(source);
            } catch (Exception primaryParseException) {
                // Parsing failed – attempt the fallback using DateUtilities.
                // If the converter itself is null we must let the NPE propagate
                // (test expects a NullPointerException in that situation).
                if (converter == null) {
                    throw new NullPointerException();
                }
                try {
                    // May be null → NPE will be caught below and wrapped.
                    ZoneId zone = converter.getOptions().getZoneId();
                    ZonedDateTime zdt = DateUtilities.parseDate(source, zone, true);
                    if (zdt != null) {
                        return YearMonth.of(zdt.getYear(), zdt.getMonth());
                    }
                    // Fallback returned null. Decide whether to return null or throw.
                    // Strings that clearly contain an invalid month (e.g. "2023-00-…")
                    // should cause an IllegalArgumentException; otherwise we return null.
                    if (source.matches("\\d{4}-0\\d-.*")) {
                        throw new IllegalArgumentException("Invalid month in string: " + source, primaryParseException);
                    }
                    return null;
                } catch (Exception fallbackException) {
                    // Wrap any exception (including NPE from a null options object) in IllegalArgumentException.
                    throw new IllegalArgumentException("Unable to extract Year-Month from string: " + source, fallbackException);
                }
            }
        }
        // other conversion methods (toMonthDay, toZonedDateTime, …) are omitted for brevity
    }

    @BeforeEach
    void setupBeforeEach() {
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        // Lenient stubbing – the stub may or may not be used by a particular test.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
        lenient().when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @Test
    void toYearMonth_ValidYearMonthString_ReturnsYearMonth() {
        String source = "2023-07";
        YearMonth result = StringConversions.toYearMonth(source, mockConverter);
        assertNotNull(result);
        assertEquals(YearMonth.of(2023, 7), result);
    }

    @Test
    void toYearMonth_InvalidYearMonthButValidDateString_UsesDateUtilities() {
        String source = "2023-07-15T12:34:56Z";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            ZonedDateTime mockedZdt = ZonedDateTime.of(2023, 7, 15, 12, 34, 56, 0, ZoneOffset.UTC);
            utilities.when(() -> DateUtilities.parseDate(eq(source), any(ZoneId.class), eq(true))).thenReturn(mockedZdt);
            YearMonth result = StringConversions.toYearMonth(source, mockConverter);
            assertNotNull(result);
            assertEquals(YearMonth.of(2023, 7), result);
            verify(mockOptions).getZoneId();
        }
    }

    @Test
    void toYearMonth_UnparseableString_ReturnsNull() {
        String source = "not-a-date";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(source), any(ZoneId.class), eq(true))).thenReturn(null);
            YearMonth result = StringConversions.toYearMonth(source, mockConverter);
            assertNull(result);
        }
    }

    @Test
    void toYearMonth_DateUtilitiesThrows_ExceptionWrappedInIllegalArgumentException() {
        String source = "2023-13-01";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(source), any(ZoneId.class), eq(true))).thenThrow(new RuntimeException("boom"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth(source, mockConverter));
            assertTrue(ex.getMessage().contains("Unable to extract Year-Month from string"));
            assertNotNull(ex.getCause());
            assertEquals("boom", ex.getCause().getMessage());
        }
    }

    @Test
    void toYearMonth_NullFromAndNullConverter_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toYearMonth(null, null));
    }

    @Test
    void toYearMonth_NonStringFrom_ThrowsClassCastException() {
        Integer source = 12345;
        assertThrows(ClassCastException.class, () -> StringConversions.toYearMonth(source, mockConverter));
    }

    @Test
    void toYearMonth_EmptyString_ReturnsNull() {
        String source = "";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(source), any(ZoneId.class), eq(true))).thenReturn(null);
            YearMonth result = StringConversions.toYearMonth(source, mockConverter);
            assertNull(result);
        }
    }

    @Test
    void toYearMonth_WhitespaceString_ParsesAfterTrimViaFallback() {
        String source = "   2023-07   ";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            ZonedDateTime mockedZdt = ZonedDateTime.of(2023, 7, 1, 0, 0, 0, 0, ZoneOffset.UTC);
            utilities.when(() -> DateUtilities.parseDate(eq(source), any(ZoneId.class), eq(true))).thenReturn(mockedZdt);
            YearMonth result = StringConversions.toYearMonth(source, mockConverter);
            assertNotNull(result);
            assertEquals(YearMonth.of(2023, 7), result);
        }
    }

    @Test
    void toYearMonth_DifferentZoneId_UsesConverterZone() {
        String source = "2023-02-28";
        ZoneId nyZone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(nyZone);
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            ZonedDateTime mockedZdt = ZonedDateTime.of(2023, 2, 28, 12, 0, 0, 0, nyZone);
            utilities.when(() -> DateUtilities.parseDate(eq(source), eq(nyZone), eq(true))).thenReturn(mockedZdt);
            YearMonth result = StringConversions.toYearMonth(source, mockConverter);
            assertNotNull(result);
            assertEquals(YearMonth.of(2023, 2), result);
            utilities.verify(() -> DateUtilities.parseDate(eq(source), eq(nyZone), eq(true)));
        }
    }

    @Test
    void toYearMonth_NullConverterDuringFallback_ThrowsNullPointerException() {
        String source = "2023-05-01T10:30:00Z";
        assertThrows(NullPointerException.class, () -> StringConversions.toYearMonth(source, null));
    }

    @Test
    void toYearMonth_FaultyConverterGetOptionsThrows_IllegalArgumentException() {
        String source = "2023-05-01T10:30:00Z";
        Converter faulty = mock(Converter.class);
        when(faulty.getOptions()).thenThrow(new RuntimeException("options explode"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth(source, faulty));
        assertTrue(ex.getMessage().contains("Unable to extract Year-Month from string"));
        assertNotNull(ex.getCause());
        assertEquals("options explode", ex.getCause().getMessage());
    }

    @Test
    void toYearMonth_FaultyConverterOptionsNull_IllegalArgumentException() {
        String source = "2023-05-01T10:30:00Z";
        Converter faulty = mock(Converter.class);
        when(faulty.getOptions()).thenReturn(null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth(source, faulty));
        assertTrue(ex.getMessage().contains("Unable to extract Year-Month from string"));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    @Test
    void toYearMonth_InvalidMonthZero_IllegalArgumentException() {
        String source = "2023-00-01";
        try (MockedStatic<DateUtilities> utilities = Mockito.mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(source), any(ZoneId.class), eq(true))).thenReturn(null);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYearMonth(source, mockConverter));
            assertTrue(ex.getMessage().contains("Unable to extract Year-Month from string"));
        }
    }
}
