package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Locale;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.LOCALE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocaleConversions_toMap_Test {

    private static Stream<Arguments> provideLocaleAndExpectedString() {
        return Stream.of(// Normal conversion (default Locale.toString())
        Arguments.of(new Locale("en", "US"), "en_US"), // Locale with only language
        Arguments.of(new Locale("fr"), "fr"), // Language + country
        Arguments.of(new Locale("de", "DE"), "de_DE"), // Language + country + variant
        Arguments.of(new Locale("ja", "JP", "JP"), "ja_JP_JP"));
    }

    private static Stream<Arguments> provideConverterExceptions() {
        return Stream.of(Arguments.of(new RuntimeException("converter failure")), Arguments.of(new NullPointerException("null inside converter")));
    }

    /**
     * Verifies that {@code LocaleConversions.toMap(Object, Converter)} creates a map
     * containing a single entry whose key is {@code MapConversions.LOCALE} and whose
     * value is the result of {@code LocaleConversions.toString(Locale, Converter)}.
     *
     * The static {@code toString} method is mocked with Mockito's inline mock‑static
     * support so that the test does not depend on the actual conversion logic.
     */
    @Test
    void toMap_returnsMapWithLocaleString() {
        // GIVEN
        Locale locale = Locale.US;
        Converter mockConverter = mock(Converter.class);
        String expectedString = "en_US";
        // Mock the static toString method of LocaleConversions
        try (MockedStatic<LocaleConversions> mocked = mockStatic(LocaleConversions.class)) {
            // When toString is called with the supplied locale and converter, return the expected string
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

    /**
     * Ensures that passing a non‑Locale object results in a {@code ClassCastException}
     * because the implementation casts the input to {@code Locale} without checks.
     */
    @Test
    void toMap_throwsClassCastExceptionWhenInputIsNotLocale() {
        // GIVEN
        Object notALocale = "not a locale";
        Converter mockConverter = mock(Converter.class);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocaleConversions.toMap(notALocale, mockConverter), "Expected ClassCastException when input is not a Locale");
    }

    /* -------------------------------------------------------------
     *  Null input handling
     * ------------------------------------------------------------- */
    @Test
    void toMap_throwsNullPointerExceptionWhenSourceIsNull() {
        // GIVEN
        Locale nullLocale = null;
        Converter mockConverter = mock(Converter.class);
        try (MockedStatic<LocaleConversions> mocked = mockStatic(LocaleConversions.class)) {
            // Simulate NPE inside toString when source is null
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
            // Simulate NPE inside toString when converter is null
            mocked.when(() -> LocaleConversions.toString(locale, nullConverter)).thenThrow(NullPointerException.class);
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> LocaleConversions.toMap(locale, nullConverter), "Expected NullPointerException when Converter argument is null");
        }
    }

    /* -------------------------------------------------------------
     *  Converter custom behaviour (upper‑casing, null return)
     * ------------------------------------------------------------- */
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
            mocked.when(() -> LocaleConversions.toString(locale, mockConverter)).thenReturn(// converter returns null
            null);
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

    /* -------------------------------------------------------------
     *  Converter exception propagation (RuntimeException, NPE)
     * ------------------------------------------------------------- */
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
