//------------------------------------------------------------------------------
//  LocaleConversionsTest.java
//  Comprehensive JUnit‑4 test suite for com.cedarsoftware.util.convert.LocaleConversions
//------------------------------------------------------------------------------
//  The tests cover:
//   • Extraction of the two package‑private static conversion methods.
//   • Normal (“happy path”) usage.
//   • Edge‑case handling such as empty components and null arguments.
//   • Verification that the Map produced contains exactly the expected keys.
//------------------------------------------------------------------------------  

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.COUNTRY;
import static com.cedarsoftware.util.convert.MapConversions.LANGUAGE;
import static com.cedarsoftware.util.convert.MapConversions.SCRIPT;
import static com.cedarsoftware.util.convert.MapConversions.VARIANT;
import static org.junit.Assert.*;

public class LocaleConversionsTest {

    // -------------------------------------------------------------------------
    //  Helper – a dummy Converter (the LocaleConversions methods never use it)
    // -------------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // -------------------------------------------------------------------------
    //  toString(Object, Converter) – normal cases
    // -------------------------------------------------------------------------
    @Test
    public void testToString_BasicLocale() {
        Locale locale = Locale.US;               // language= "en", country= "US"
        String tag = LocaleConversions.toString(locale, DUMMY_CONVERTER);
        assertEquals("en-US", tag);
    }

    @Test
    public void testToString_LocaleWithScriptAndVariant() {
        // Locale with language, script, country and variant (Java 7+)
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Latn")
                .setRegion("RS")
                .setVariant("EURO")
                .build();                         // sr-Latn-RS-EURO
        String tag = LocaleConversions.toString(locale, DUMMY_CONVERTER);
        assertEquals("sr-Latn-RS-EURO", tag);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullLocale() {
        LocaleConversions.toString(null, DUMMY_CONVERTER);
    }

    // -------------------------------------------------------------------------
    //  toMap(Object, Converter) – normal cases
    // -------------------------------------------------------------------------
    @Test
    public void testToMap_OnlyLanguage() {
        Locale locale = new Locale("fr");          // language = "fr"
        Map<?, ?> map = LocaleConversions.toMap(locale, DUMMY_CONVERTER);

        assertTrue(map instanceof CompactLinkedMap);
        assertEquals(1, map.size());
        assertEquals("fr", map.get(LANGUAGE));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMap_FullLocale() {
        Locale locale = new Locale.Builder()
                .setLanguage("zh")
                .setScript("Hans")
                .setRegion("CN")
                .setVariant("POSIX")
                .build();                         // zh-Hans-CN-POSIX
        Map<?, ?> map = LocaleConversions.toMap(locale, DUMMY_CONVERTER);

        assertEquals(4, map.size());
        assertEquals("zh", map.get(LANGUAGE));
        assertEquals("CN", map.get(COUNTRY));
        assertEquals("Hans", map.get(SCRIPT));
        assertEquals("POSIX", map.get(VARIANT));
    }

    // -------------------------------------------------------------------------
    //  toMap – edge cases with empty strings
    // -------------------------------------------------------------------------
    @Test
    public void testToMap_EmptyCountryScriptVariant() {
        // Locale constructor allows empty strings; they should be ignored by hasContent()
        Locale locale = new Locale.Builder()
                .setLanguage("en")
                .setRegion("")          // empty country
                .setScript("")          // empty script
                .setVariant("")         // empty variant
                .build();
        Map<?, ?> map = LocaleConversions.toMap(locale, DUMMY_CONVERTER);

        // Only language should be present
        assertEquals(1, map.size());
        assertEquals("en", map.get(LANGUAGE));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMap_EmptyLanguage() {
        // Locale with empty language (allowed) – language key will be present but empty
        Locale locale = new Locale("", "US");
        Map<?, ?> map = LocaleConversions.toMap(locale, DUMMY_CONVERTER);

        // Language entry is always added (even if empty)
        assertEquals(2, map.size());
        assertEquals("", map.get(LANGUAGE));
        assertEquals("US", map.get(COUNTRY));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullLocale() {
        LocaleConversions.toMap(null, DUMMY_CONVERTER);
    }

    // -------------------------------------------------------------------------
    //  Additional sanity checks
    // -------------------------------------------------------------------------
    @Test
    public void testToMap_ModifyReturnedMapDoesNotAffectLocale() {
        Locale locale = Locale.CANADA_FRENCH; // fr_CA
        Map<?, ?> map = LocaleConversions.toMap(locale, DUMMY_CONVERTER);
        // Mutate the map – should not throw and not affect the original Locale
        ((Map) map).put("extra", "value");
        assertEquals("value", map.get("extra"));
        // Locale remains unchanged
        assertEquals("fr", locale.getLanguage());
        assertEquals("CA", locale.getCountry());
    }
}
