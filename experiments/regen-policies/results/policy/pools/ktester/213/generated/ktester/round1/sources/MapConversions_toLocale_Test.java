package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLocale_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared real Converter instance used by tests that do not need a mock.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; an empty anonymous subclass is sufficient for these tests.
        converter = new Converter(new ConverterOptions() {
        });
        // Use the same instance as the "real" converter for tests that do not supply a mock.
        realConverter = converter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
        realConverter = null;
    }

    @Test
    void toLocale_givenLocaleInstance_returnsSameInstance() {
        Locale original = Locale.CANADA_FRENCH;
        Locale result = MapConversions.toLocale(original, realConverter);
        assertSame(original, result, "When the source object is already a Locale the same instance should be returned");
    }

    @Test
    void toLocale_givenMapWithLocaleKey_convertsCorrectly() {
        Map<String, Object> map = new HashMap<>();
        // language_country format
        map.put("locale", "en_US");
        Locale result = MapConversions.toLocale(map, realConverter);
        assertEquals(Locale.US, result, "Map with key 'locale' should be converted to Locale.US");
    }

    @Test
    void toLocale_givenMapWithValueKey_convertsUsingLanguageTag() {
        Map<String, Object> map = new HashMap<>();
        // language‑region tag
        map.put("value", "fr-FR");
        Locale expected = Locale.forLanguageTag("fr-FR");
        Locale result = MapConversions.toLocale(map, realConverter);
        assertEquals(expected, result, "Map with key 'value' should be converted using Locale.forLanguageTag");
    }

    @Test
    void toLocale_givenMapWithVKey_convertsSimpleLanguage() {
        Map<String, Object> map = new HashMap<>();
        // simple language code
        map.put("_v", "de");
        Locale expected = new Locale("de");
        Locale result = MapConversions.toLocale(map, realConverter);
        assertEquals(expected, result, "Map with key '_v' should be converted to a Locale with language 'de'");
    }

    @Test
    void toLocale_givenMapWithInvalidLocale_returnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("locale", "this_is_not_a_locale");
        Locale result = MapConversions.toLocale(map, realConverter);
        assertNull(result, "Invalid locale strings should result in a null return value");
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_mapWithLocaleKeyAndLocaleValue_returnsSameLocale() {
        Map<String, Object> map = Map.of("locale", Locale.CANADA_FRENCH);
        Locale result = MapConversions.toLocale(map, realConverter);
        assertEquals(Locale.CANADA_FRENCH, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_mapWithLocaleKeyAndStringValue_usesConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert("fr_CA", Locale.class)).thenReturn(Locale.CANADA_FRENCH);
        Map<String, Object> map = Map.of("locale", "fr_CA");
        Locale result = MapConversions.toLocale(map, mock);
        assertEquals(Locale.CANADA_FRENCH, result);
        verify(mock).convert("fr_CA", Locale.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_mapWithValueKeyAndLocaleValue_returnsLocale() {
        Map<String, Object> map = Map.of("value", Locale.JAPAN);
        Locale result = MapConversions.toLocale(map, realConverter);
        assertEquals(Locale.JAPAN, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_mapWithValueKeyAndStringValue_usesConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert("ja_JP", Locale.class)).thenReturn(Locale.JAPAN);
        Map<String, Object> map = Map.of("value", "ja_JP");
        Locale result = MapConversions.toLocale(map, mock);
        assertEquals(Locale.JAPAN, result);
        verify(mock).convert("ja_JP", Locale.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_mapWithVKeyAndLocaleValue_returnsLocale() {
        Map<String, Object> map = Map.of("_v", Locale.ITALY);
        Locale result = MapConversions.toLocale(map, realConverter);
        assertEquals(Locale.ITALY, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_mapWithVKeyAndStringValue_usesConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert("it_IT", Locale.class)).thenReturn(Locale.ITALY);
        Map<String, Object> map = Map.of("_v", "it_IT");
        Locale result = MapConversions.toLocale(map, mock);
        assertEquals(Locale.ITALY, result);
        verify(mock).convert("it_IT", Locale.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_mapWithoutSpecialKeys_usesGenericConversion() {
        Converter mock = mock(Converter.class);
        when(mock.convert(Map.of("language", "en", "country", "GB"), Locale.class)).thenReturn(Locale.UK);
        Map<String, Object> map = Map.of("language", "en", "country", "GB");
        Locale result = MapConversions.toLocale(map, mock);
        assertEquals(Locale.UK, result);
        verify(mock).convert(map, Locale.class);
    }

    // -----------------------------------------------------------------
//     @Test
//     void toLocale_invalidSourceType_throwsConversionException() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(12345, Locale.class)).thenThrow(new ConversionException("Unsupported type"));
//         assertThrows(ConversionException.class, () -> MapConversions.toLocale(12345, mock), "A non‑map, non‑Locale source that cannot be converted should cause ConversionException");
//     }

    // -----------------------------------------------------------------
    @Test
    void toLocale_nullSource_returnsNull() {
        Locale result = MapConversions.toLocale(null, realConverter);
        assertNull(result);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_nullConverter_withLocaleSource_returnsSame() {
        Locale result = MapConversions.toLocale(Locale.GERMANY, null);
        assertEquals(Locale.GERMANY, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_nullConverter_needsConversion_throwsNPE() {
        Map<String, Object> map = Map.of("value", "de_DE");
        assertThrows(NullPointerException.class, () -> MapConversions.toLocale(map, null), "If conversion is required but the converter argument is null, a NullPointerException is expected.");
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_multipleKeys_precedenceLocaleWins() {
        Map<String, Object> map = Map.of("locale", Locale.GERMANY, "value", Locale.JAPAN, "_v", Locale.CANADA);
        Locale result = MapConversions.toLocale(map, realConverter);
        assertEquals(Locale.GERMANY, result);
    }

    @Test
    void toLocale_multipleKeys_precedenceValueWinsWhenLocaleMissing() {
        Map<String, Object> map = Map.of("value", Locale.JAPAN, "_v", Locale.CANADA);
        Locale result = MapConversions.toLocale(map, realConverter);
        assertEquals(Locale.JAPAN, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_nullPrimaryKey_fallsBackToValueKey() {
        Converter mock = mock(Converter.class);
        when(mock.convert("en_US", Locale.class)).thenReturn(Locale.US);
        Map<String, Object> map = Map.of("locale", null, "value", "en_US");
        Locale result = MapConversions.toLocale(map, mock);
        assertEquals(Locale.US, result);
        verify(mock).convert("en_US", Locale.class);
    }

    @Test
    void toLocale_nullPrimaryAndValueKey_fallsBackToVKey() {
        Converter mock = mock(Converter.class);
        when(mock.convert("fr_FR", Locale.class)).thenReturn(Locale.FRANCE);
        Map<String, Object> map = Map.of("locale", null, "_v", "fr_FR");
        Locale result = MapConversions.toLocale(map, mock);
        assertEquals(Locale.FRANCE, result);
        verify(mock).convert("fr_FR", Locale.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_emptyMap_genericFallback() {
        Converter mock = mock(Converter.class);
        when(mock.convert(Map.of(), Locale.class)).thenReturn(Locale.ROOT);
        Map<String, Object> empty = Map.of();
        Locale result = MapConversions.toLocale(empty, mock);
        assertEquals(Locale.ROOT, result);
        verify(mock).convert(empty, Locale.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_upperCaseKey_notRecognised_fallsBackToGeneric() {
        Converter mock = mock(Converter.class);
        when(mock.convert(Map.of("LOCALE", Locale.CANADA_FRENCH), Locale.class)).thenReturn(Locale.CANADA_FRENCH);
        Map<String, Object> map = Map.of("LOCALE", Locale.CANADA_FRENCH);
        Locale result = MapConversions.toLocale(map, mock);
        assertEquals(Locale.CANADA_FRENCH, result);
        verify(mock).convert(map, Locale.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_nullConverter_mapWithLocaleValue_returnsLocale() {
        Map<String, Object> map = Map.of("locale", Locale.ITALY);
        Locale result = MapConversions.toLocale(map, null);
        assertEquals(Locale.ITALY, result);
    }

    // -----------------------------------------------------------------
//     @Test
//     void toLocale_unsupportedValueType_converterThrowsConversionException() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(12345, Locale.class)).thenThrow(new ConversionException("Cannot convert Integer"));
//         Map<String, Object> map = Map.of("locale", 12345);
//         assertThrows(ConversionException.class, () -> MapConversions.toLocale(map, mock), "Unsupported value type should cause ConversionException from the converter.");
//     }

    // -----------------------------------------------------------------
    @Test
    void toLocale_nestedMapValue_convertedByConverter() {
        Converter mock = mock(Converter.class);
        Map<String, Object> nested = Map.of("language", "es", "country", "MX");
        Locale expected = new Locale("es", "MX");
        when(mock.convert(nested, Locale.class)).thenReturn(expected);
        Map<String, Object> map = Map.of("locale", nested);
        Locale result = MapConversions.toLocale(map, mock);
        assertEquals(expected, result);
        verify(mock).convert(nested, Locale.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_multipleStringKeys_firstKeyWins() {
        Converter mock = mock(Converter.class);
        when(mock.convert("de_DE", Locale.class)).thenReturn(Locale.GERMANY);
        Map<String, Object> map = Map.of("locale", "de_DE", "value", "en_GB", "_v", "fr_FR");
        Locale result = MapConversions.toLocale(map, mock);
        assertEquals(Locale.GERMANY, result);
        verify(mock).convert("de_DE", Locale.class);
        verifyNoMoreInteractions(mock);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_primaryNull_secondaryLocaleValueReturnedDirectly() {
        Map<String, Object> map = Map.of("locale", null, "value", Locale.JAPAN);
        Locale result = MapConversions.toLocale(map, realConverter);
        assertEquals(Locale.JAPAN, result);
    }

    // -----------------------------------------------------------------
//     @Test
//     void toLocale_invalidLocaleString_converterThrowsConversionException() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert("not_a_locale", Locale.class)).thenThrow(new ConversionException("Malformed locale"));
//         Map<String, Object> map = Map.of("locale", "not_a_locale");
//         assertThrows(ConversionException.class, () -> MapConversions.toLocale(map, mock));
//     }

    // -----------------------------------------------------------------
    @Test
    void toLocale_nullConverter_nonConvertibleSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLocale("en_US", null));
    }

    // -----------------------------------------------------------------
    @Test
    void toLocale_converterThrowsUncheckedException_propagates() {
        Converter mock = mock(Converter.class);
        when(mock.convert("en_GB", Locale.class)).thenThrow(new IllegalStateException("Unexpected state"));
        Map<String, Object> map = Map.of("locale", "en_GB");
        assertThrows(IllegalStateException.class, () -> MapConversions.toLocale(map, mock));
    }

    // -----------------------------------------------------------------
//     @Test
//     void toLocale_allKeysNull_genericConversionFails() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(null, Locale.class)).thenThrow(new ConversionException("All values null"));
//         Map<String, Object> map = Map.of("locale", null, "value", null, "_v", null);
//         assertThrows(ConversionException.class, () -> MapConversions.toLocale(map, mock));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toLocale_emptyStringLocaleValue_converterThrowsConversionException() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert("", Locale.class)).thenThrow(new ConversionException("Empty string"));
//         Map<String, Object> map = Map.of("locale", "");
//         assertThrows(ConversionException.class, () -> MapConversions.toLocale(map, mock));
//     }
}