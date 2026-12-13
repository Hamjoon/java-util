package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toCurrency_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Use the default options provided by the no‑arg constructor of ConverterOptions.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        converter = null;
    }

    @Test
    void toCurrency_givenCurrencyInstance_returnsSameInstance() {
        Currency usd = Currency.getInstance("USD");
        Currency result = MapConversions.toCurrency(usd, converter);
        assertSame(usd, result, "When the source object is already a Currency, the same instance should be returned.");
    }

    @Test
    void toCurrency_givenMapWithValueKey_convertsToCurrency() {
        Map<String, Object> map = new HashMap<>();
        // ISO‑4217 code
        map.put("value", "EUR");
        Currency result = MapConversions.toCurrency(map, converter);
        assertNotNull(result, "Result should not be null for a valid currency code.");
        assertEquals(Currency.getInstance("EUR"), result, "Currency should be correctly resolved from the 'value' key.");
    }

    @Test
    void toCurrency_givenMapWithLegacyKey_convertsToCurrency() {
        Map<String, Object> map = new HashMap<>();
        // legacy key used by the library
        map.put("_v", "JPY");
        Currency result = MapConversions.toCurrency(map, converter);
        assertNotNull(result, "Result should not be null for a valid currency code.");
        assertEquals(Currency.getInstance("JPY"), result, "Currency should be correctly resolved from the legacy '_v' key.");
    }

    @Test
    void toCurrency_givenNull_returnsNull() {
        Currency result = MapConversions.toCurrency(null, converter);
        assertNull(result, "Null source should produce a null result.");
    }

    @Test
    void toCurrency_givenMapWithInvalidCode_throwsException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "NOT_A_CURRENCY");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCurrency(map, converter), "An invalid ISO‑4217 code should cause an IllegalArgumentException.");
    }

    @Test
    void toCurrency_givenStringCurrencyCode_convertsToCurrency() {
        Currency result = MapConversions.toCurrency("EUR", null);
        assertEquals(Currency.getInstance("EUR"), result, "A valid ISO‑4217 string should be converted to the corresponding Currency.");
    }

    @Test
    void toCurrency_givenCharSequenceCurrencyCode_convertsToCurrency() {
        StringBuilder sb = new StringBuilder("JPY");
        Currency result = MapConversions.toCurrency(sb, null);
        assertEquals(Currency.getInstance("JPY"), result, "A CharSequence containing a valid code should be converted.");
    }

    @Test
    void toCurrency_givenMapWithBothKeys_valueTakesPrecedence() {
        Map<String, Object> map = Map.of("value", "CAD", "_v", "AUD");
        Currency result = MapConversions.toCurrency(map, null);
        assertEquals(Currency.getInstance("CAD"), result, "\"value\" key should win over \"_v\" when both are present.");
    }

    @Test
    void toCurrency_givenMapBothKeysValueNullLegacyValid_fallsBackToLegacy() {
        Map<String, Object> map = Map.of("value", null, "_v", "USD");
        Currency result = MapConversions.toCurrency(map, null);
        assertEquals(Currency.getInstance("USD"), result, "When \"value\" is null, the method should fall back to \"_v\".");
    }

    @Test
    void toCurrency_givenNullSource_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCurrency(null, null), "A null source should trigger IllegalArgumentException.");
    }

    @Test
    void toCurrency_givenUnsupportedType_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCurrency(12345, null), "Unsupported source types (e.g., Integer) must cause IllegalArgumentException.");
    }

    @Test
    void toCurrency_givenMalformedCurrencyCodeString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCurrency("XYZ", null), "An unknown ISO‑4217 code should result in IllegalArgumentException.");
    }

    @Test
    void toCurrency_givenEmptyString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCurrency("", null), "Empty string cannot be converted to a Currency.");
    }

    @Test
    void toCurrency_givenWhitespaceString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCurrency("   ", null), "Whitespace‑only string cannot be converted to a Currency.");
    }

    @Test
    void toCurrency_givenEmptyMap_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCurrency(Collections.emptyMap(), null), "An empty map does not contain a recognizable key.");
    }

    @Test
    void toCurrency_givenMapWithValueKeyNullValue_throwsNullPointerException() {
        Map<String, Object> map = Collections.singletonMap("value", null);
        assertThrows(NullPointerException.class, () -> MapConversions.toCurrency(map, null), "Null value for key \"value\" should propagate NullPointerException from Currency.getInstance(null).");
    }

    @Test
    void toCurrency_givenMapWithLegacyKeyNullValue_throwsNullPointerException() {
        Map<String, Object> map = Collections.singletonMap("_v", null);
        assertThrows(NullPointerException.class, () -> MapConversions.toCurrency(map, null), "Null value for key \"_v\" should propagate NullPointerException from Currency.getInstance(null).");
    }

    @Test
    void toCurrency_givenMapWithNonStringValue_throwsIllegalArgumentException() {
        Map<String, Object> map = Collections.singletonMap("value", 123);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCurrency(map, null), "Non‑String map values cannot be interpreted as currency codes.");
    }

    @Test
    void toCurrency_givenMapBothKeysBothInvalid_throwsIllegalArgumentException() {
        Map<String, Object> map = Map.of("value", "XYZ", "_v", "ABC");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCurrency(map, null), "Both entries invalid – should result in IllegalArgumentException.");
    }
}