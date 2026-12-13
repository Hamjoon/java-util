package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;
import static com.cedarsoftware.util.convert.MapConversions.*;

public class LocaleConversionsTest {

    /*** toString tests ***/

    @Test
    public void toString_languageOnly() {
        Locale locale = new Locale("en");
        String tag = LocaleConversions.toString(locale, null);
        assertEquals("en", tag);
    }

    @Test
    public void toString_languageAndCountry() {
        Locale locale = new Locale("en", "US");
        String tag = LocaleConversions.toString(locale, null);
        assertEquals("en-US", tag);
    }

    @Test
    public void toString_languageCountryVariant() {
        Locale locale = new Locale("en", "GB", "POSIX");
        String tag = LocaleConversions.toString(locale, null);
        // The language tag for a variant is "en-GB-POSIX"
        assertEquals("en-GB-POSIX", tag);
    }

    @Test
    public void toString_languageAndScript() {
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Latn")
                .build();
        String tag = LocaleConversions.toString(locale, null);
        assertEquals("sr-Latn", tag);
    }

    @Test
    public void toString_fullLocale() {
        Locale locale = new Locale.Builder()
                .setLanguage("zh")
                .setScript("Hans")
                .setRegion("CN")
                .setVariant("POSIX")
                .build();
        String tag = LocaleConversions.toString(locale, null);
        // Expected format: language-script-region-variant
        assertEquals("zh-Hans-CN-POSIX", tag);
    }

    /*** toMap tests ***/

    @Test
    public void toMap_languageOnly() {
        Locale locale = new Locale("fr");
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        assertEquals(1, map.size());
        assertEquals("fr", map.get(LANGUAGE));
        assertNull(map.get(COUNTRY));
        assertNull(map.get(SCRIPT));
        assertNull(map.get(VARIANT));
    }

    @Test
    public void toMap_languageAndCountry() {
        Locale locale = new Locale("de", "DE");
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        assertEquals(2, map.size());
        assertEquals("de", map.get(LANGUAGE));
        assertEquals("DE", map.get(COUNTRY));
        assertNull(map.get(SCRIPT));
        assertNull(map.get(VARIANT));
    }

    @Test
    public void toMap_languageCountryVariant() {
        Locale locale = new Locale("es", "MX", "POSIX");
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        assertEquals(3, map.size());
        assertEquals("es", map.get(LANGUAGE));
        assertEquals("MX", map.get(COUNTRY));
        assertEquals("POSIX", map.get(VARIANT));
        assertNull(map.get(SCRIPT));
    }

    @Test
    public void toMap_languageAndScript() {
        Locale locale = new Locale.Builder()
                .setLanguage("ru")
                .setScript("Cyrl")
                .build();
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        assertEquals(2, map.size());
        assertEquals("ru", map.get(LANGUAGE));
        assertEquals("Cyrl", map.get(SCRIPT));
        assertNull(map.get(COUNTRY));
        assertNull(map.get(VARIANT));
    }

    @Test
    public void toMap_allComponents() {
        Locale locale = new Locale.Builder()
                .setLanguage("en")
                .setRegion("GB")
                .setScript("Latn")
                .setVariant("POSIX")
                .build();
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        // All four keys should be present
        assertEquals(4, map.size());
        assertEquals("en", map.get(LANGUAGE));
        assertEquals("GB", map.get(COUNTRY));
        assertEquals("Latn", map.get(SCRIPT));
        assertEquals("POSIX", map.get(VARIANT));
    }

    @Test
    public void toMap_usesCompactLinkedMapImplementation() {
        Locale locale = new Locale("it", "IT");
        Map<?, ?> map = LocaleConversions.toMap(locale, null);
        // The concrete type should be CompactLinkedMap as per implementation
        assertTrue(map instanceof CompactLinkedMap);
    }

    @Test
    public void toMap_ignoresEmptyStrings() {
        // Construct a Locale where country, script and variant are empty strings
        Locale locale = new Locale.Builder()
                .setLanguage("ja")
                .setRegion("")   // empty region
                .setScript("")   // empty script
                .setVariant("")  // empty variant
                .build();
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        // Only language should be present
        assertEquals(1, map.size());
        assertEquals("ja", map.get(LANGUAGE));
        assertNull(map.get(COUNTRY));
        assertNull(map.get(SCRIPT));
        assertNull(map.get(VARIANT));
    }
}
