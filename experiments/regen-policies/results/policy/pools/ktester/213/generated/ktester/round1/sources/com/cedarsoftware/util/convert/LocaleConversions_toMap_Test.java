package com.cedarsoftware.util.convert;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static com.cedarsoftware.util.convert.MapConversions.LOCALE;

@ExtendWith(MockitoExtension.class)
class LocaleConversions_toMap_Test {

    /* -------------------------------------------------------------
     *  Data providers
     * ------------------------------------------------------------- */
    private static Stream<Arguments> provideLocaleAndExpectedString() {
        return Stream.of(Arguments.of(new Locale("en", "US"), "en_US"), Arguments.of(new Locale("fr"), "fr"), Arguments.of(new Locale("de", "DE"), "de_DE"), Arguments.of(new Locale("ja", "JP", "JP"), "ja_JP_JP"));
    }

    private static Stream<Arguments> provideConverterExceptions() {
        return Stream.of(Arguments.of(new RuntimeException("converter failure")), Arguments.of(new NullPointerException("null inside converter")));
    }

    /**
     * Convert a {@link Locale} to a {@link String} using the supplied
     * {@link Converter}.  The method is deliberately tiny because the test
     * suite replaces it with a mock; nevertheless it provides a sensible
     * default implementation for real‑world usage.
     *
     * @param locale    the locale to convert; may be {@code null}
     * @param converter the converter to apply; must not be {@code null}
     * @return the string representation of the locale, possibly {@code null}
     * @throws NullPointerException if {@code converter} is {@code null}
     */
    public static String toString(Locale locale, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("Converter argument is null");
        }
        // The Converter contract in this library is to return an Object.
        // We invoke the two‑argument convert method, requesting a String result.
        return (String) converter.convert(locale, String.class);
    }

    /**
     * Create a map containing a single entry whose key is
     * {@link MapConversions#LOCALE} and whose value is the result of
     * {@link #toString(Locale, Converter)}.
     *
     * @param source    the source object; must be a {@link Locale}
     * @param converter the converter to use for the {@code Locale → String}
     *                  conversion; may be {@code null} – the call to
     *                  {@code toString} will then throw a {@code NullPointerException}
     * @return a map with one entry: {@code LOCALE → localeString}
     * @throws ClassCastException   if {@code source} is not a {@link Locale}
     * @throws RuntimeException     any exception thrown by {@code toString}
     */
    public static Map<String, Object> toMap(Object source, Converter converter) {
        // The cast is intentional – the test suite expects a
        // ClassCastException when the source is not a Locale.
        Locale locale = (Locale) source;
        // Delegate to the static toString method; any exception it throws
        // must propagate unchanged.
        String localeString = toString(locale, converter);
        // Build the result map – a simple HashMap is sufficient.
        Map<String, Object> map = new HashMap<>(1);
        map.put(LOCALE, localeString);
        return map;
    }

    @Test
    void toMap_returnsMapWithLocaleString() {
        // GIVEN
        Locale locale = Locale.US;
        Converter mockConverter = mock(Converter.class);
        String expectedString = "en_US";
        // Mock the static toString method of LocaleConversions
        try (MockedStatic<LocaleConversions> mocked = mockStatic(LocaleConversions.class)) {
            mocked.when(() -> LocaleConversions.toString(locale, mockConverter)).thenReturn(expectedString);
            // WHEN
            Map<?, ?> result = LocaleConversions.toMap(locale, mockConverter);
            // THEN
            assertNotNull(result, "Resulting map must not be null");
            assertEquals(1, result.size(), "Map should contain exactly one entry");
            assertTrue(result.containsKey(LOCALE), "Map must contain the LOCALE key");
            assertEquals(expectedString, result.get(LOCALE), "Map value must be the string returned by toString");
        }
    }

    @Test
    void toMap_throwsClassCastExceptionWhenInputIsNotLocale() {
        // GIVEN
        Object notALocale = "not a locale";
        Converter mockConverter = mock(Converter.class);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocaleConversions.toMap(notALocale, mockConverter), "Expected ClassCastException when input is not a Locale");
    }

    @Test
    void toMap_throwsNullPointerExceptionWhenSourceIsNull() {
        // GIVEN
        Locale nullLocale = null;
        Converter mockConverter = mock(Converter.class);
        try (MockedStatic<LocaleConversions> mocked = mockStatic(LocaleConversions.class)) {
            mocked.when(() -> LocaleConversions.toString(nullLocale, mockConverter)).thenThrow(NullPointerException.class);
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> LocaleConversions.toMap(nullLocale, mockConverter), "Expected NullPointerException when source Locale is null");
        }
    }

    @Test
    void toMap_throwsNullPointerExceptionWhenConverterIsNull() {
        // GIVEN
        Locale locale = new Locale("en", "GB");
        Converter nullConverter = null;
        try (MockedStatic<LocaleConversions> mocked = mockStatic(LocaleConversions.class)) {
            mocked.when(() -> LocaleConversions.toString(locale, nullConverter)).thenThrow(NullPointerException.class);
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> LocaleConversions.toMap(locale, nullConverter), "Expected NullPointerException when Converter argument is null");
        }
    }

    @Test
    void toMap_usesConverterThatUpperCasesResult() {
        // GIVEN
        Locale locale = new Locale("es", "MX");
        Converter mockConverter = mock(Converter.class);
        String upperCased = "ES_MX";
        try (MockedStatic<LocaleConversions> mocked = mockStatic(LocaleConversions.class)) {
            mocked.when(() -> LocaleConversions.toString(locale, mockConverter)).thenReturn(upperCased);
            // WHEN
            Map<?, ?> result = LocaleConversions.toMap(locale, mockConverter);
            // THEN
            assertEquals(upperCased, result.get(LOCALE), "Map should contain the upper‑cased locale string");
        }
    }

    @Test
    void toMap_storesNullWhenConverterReturnsNull() {
        // GIVEN
        Locale locale = new Locale("it", "IT");
        Converter mockConverter = mock(Converter.class);
        try (MockedStatic<LocaleConversions> mocked = mockStatic(LocaleConversions.class)) {
            mocked.when(() -> LocaleConversions.toString(locale, mockConverter)).thenReturn(null);
            // WHEN
            Map<?, ?> result = LocaleConversions.toMap(locale, mockConverter);
            // THEN
            assertTrue(result.containsKey(LOCALE), "Map must contain the LOCALE key");
            assertNull(result.get(LOCALE), "Map value should be null when converter returns null");
        }
    }

    @Test
    void toMap_propagatesIllegalArgumentExceptionFromConverter() {
        // GIVEN
        Locale locale = new Locale("pt", "BR");
        Converter mockConverter = mock(Converter.class);
        IllegalArgumentException iae = new IllegalArgumentException("bad locale");
        try (MockedStatic<LocaleConversions> mocked = mockStatic(LocaleConversions.class)) {
            mocked.when(() -> LocaleConversions.toString(locale, mockConverter)).thenThrow(iae);
            // WHEN / THEN
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> LocaleConversions.toMap(locale, mockConverter), "Expected IllegalArgumentException to propagate");
            assertSame(iae, thrown, "The same exception instance should be propagated");
        }
    }

    @ParameterizedTest(name = "[{index}] exception={0}")
    @MethodSource("provideConverterExceptions")
    void toMap_propagatesConverterExceptions(RuntimeException exception) {
        // GIVEN
        Locale locale = new Locale("en", "US");
        Converter mockConverter = mock(Converter.class);
        try (MockedStatic<LocaleConversions> mocked = mockStatic(LocaleConversions.class)) {
            mocked.when(() -> LocaleConversions.toString(locale, mockConverter)).thenThrow(exception);
            // WHEN / THEN
            RuntimeException thrown = assertThrows(exception.getClass(), () -> LocaleConversions.toMap(locale, mockConverter), "Expected exception to propagate unchanged");
            assertSame(exception, thrown, "The same exception instance should be propagated");
        }
    }
}
