package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocaleConversionsTest {

    /** Helper to create a dummy Converter – not used by the methods under test but required by the signature. */
    private Converter dummyConverter() {
        // ConverterOptions has a public no‑arg ctor in the library – use default options.
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------
     * Tests for LocaleConversions.toString(Object, Converter)
     * -------------------------------------------------------------- */

    @Test
    public void toString_simpleLanguage_onlyLanguage() {
        Locale locale = new Locale("fr");               // French, no country/script/variant
        String result = LocaleConversions.toString(locale, dummyConverter());

        // Locale.toLanguageTag() for a language‑only locale returns the language code.
        assertEquals("fr", result);
    }

    @Test
    public void toString_fullLocale_includingScriptAndVariant() {
        Locale locale = new Locale.Builder()
                .setLanguage("en")
                .setScript("Latn")
                .setRegion("GB")
                .setVariant("POSIX")
                .build();                                 // en‑Latn‑GB‑POSIX

        String result = LocaleConversions.toString(locale, dummyConverter());

        // The expected BCP‑47 tag for the above locale.
        assertEquals("en-Latn-GB-POSIX", result);
    }

    @Test(expected = ClassCastException.class)
    public void toString_invalidObject_throwsClassCastException() {
        // Passing a non‑Locale object should cause the cast inside the method to fail.
        LocaleConversions.toString("not a locale", dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toString_nullInput_throwsNullPointerException() {
        // Null is dereferenced when attempting the cast.
        LocaleConversions.toString(null, dummyConverter());
    }

    /* --------------------------------------------------------------
     * Tests for LocaleConversions.toMap(Object, Converter)
     * -------------------------------------------------------------- */

    @Test
    public void toMap_allComponentsPresent() {
        Locale locale = new Locale.Builder()
                .setLanguage("de")
                .setScript("Latn")
                .setRegion("CH")
                .setVariant("1901")
                .build();                                 // de‑Latn‑CH‑1901

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, dummyConverter());

        // Verify map type – the implementation returns a CompactLinkedMap.
        assertThat(map, instanceOf(CompactLinkedMap.class));

        // All expected keys must be present with correct values.
        assertEquals("de", map.get(MapConversions.LANGUAGE));
        assertEquals("CH", map.get(MapConversions.COUNTRY));
        assertEquals("Latn", map.get(MapConversions.SCRIPT));
        assertEquals("1901", map.get(MapConversions.VARIANT));

        // No extra keys.
        assertEquals(4, map.size());
    }

    @Test
    public void toMap_onlyLanguageAndCountry() {
        Locale locale = new Locale("es", "MX"); // Spanish (Mexico), no script/variant

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, dummyConverter());

        assertEquals("es", map.get(MapConversions.LANGUAGE));
        assertEquals("MX", map.get(MapConversions.COUNTRY));

        // Script and variant should be omitted because they are empty.
        assertFalse(map.containsKey(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.VARIANT));

        assertEquals(2, map.size());
    }

    @Test
    public void toMap_languageOnly() {
        Locale locale = new Locale("ja"); // Japanese, nothing else

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, dummyConverter());

        assertEquals("ja", map.get(MapConversions.LANGUAGE));
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.VARIANT));

        assertEquals(1, map.size());
    }

    @Test(expected = ClassCastException.class)
    public void toMap_invalidObject_throwsClassCastException() {
        LocaleConversions.toMap(12345, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toMap_nullInput_throwsNullPointerException() {
        LocaleConversions.toMap(null, dummyConverter());
    }

    @Test
    public void toMap_usesStringUtilitiesHasContent() {
        // Construct a locale where country is an empty string – StringUtilities.hasContent should reject it.
        Locale locale = new Locale.Builder()
                .setLanguage("it")
                .setRegion("")          // empty country
                .setScript("")          // empty script
                .setVariant("")         // empty variant
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, dummyConverter());

        // Only language should survive.
        assertEquals("it", map.get(MapConversions.LANGUAGE));
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.VARIANT));

        assertEquals(1, map.size());
    }
}
