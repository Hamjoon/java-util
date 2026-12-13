package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.StringUtilities;
import java.util.Locale;
import java.util.Map;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocaleConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper constants – they are defined in MapConversions and imported statically
     * ---------------------------------------------------------------------- */
    private static final String LANG_KEY = MapConversions.LANGUAGE;
    private static final String COUNTRY_KEY = MapConversions.COUNTRY;
    private static final String SCRIPT_KEY = MapConversions.SCRIPT;
    private static final String VARIANT_KEY = MapConversions.VARIANT;

    /* ----------------------------------------------------------------------
     * toString() tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToString_SimpleLocale() {
        Locale locale = Locale.US; // en-US
        String tag = LocaleConversions.toString(locale, null);
        assertEquals("en-US", tag);
    }

    @Test
    public void testToString_WithScriptAndVariant() {
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Latn")
                .setRegion("RS")
                .setVariant("rozaj")
                .build(); // sr-Latn-RS-rozaj
        String tag = LocaleConversions.toString(locale, null);
        assertEquals("sr-Latn-RS-rozaj", tag);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullLocale_ThrowsNPE() {
        LocaleConversions.toString(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WrongType_ThrowsClassCastException() {
        LocaleConversions.toString("not a locale", null);
    }

    /* ----------------------------------------------------------------------
     * toMap() tests – typical, edge and error scenarios
     * ---------------------------------------------------------------------- */

    @Test
    public void testToMap_OnlyLanguage() {
        Locale locale = Locale.ENGLISH; // language = "en", other fields empty
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        assertEquals(1, map.size());
        assertTrue(map.containsKey(LANG_KEY));
        assertEquals("en", map.get(LANG_KEY));

        // No other keys should be present
        assertFalse(map.containsKey(COUNTRY_KEY));
        assertFalse(map.containsKey(SCRIPT_KEY));
        assertFalse(map.containsKey(VARIANT_KEY));
    }

    @Test
    public void testToMap_LanguageAndCountry() {
        Locale locale = new Locale("en", "GB"); // en-GB
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        assertEquals(2, map.size());
        assertEquals("en", map.get(LANG_KEY));
        assertEquals("GB", map.get(COUNTRY_KEY));

        // script and variant must be absent
        assertFalse(map.containsKey(SCRIPT_KEY));
        assertFalse(map.containsKey(VARIANT_KEY));
    }

    @Test
    public void testToMap_AllFieldsPresent() {
        Locale locale = new Locale.Builder()
                .setLanguage("zh")
                .setScript("Hans")
                .setRegion("CN")
                .setVariant("POSIX")
                .build(); // zh-Hans-CN-POSIX
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        assertEquals(4, map.size());
        assertEquals("zh", map.get(LANG_KEY));
        assertEquals("CN", map.get(COUNTRY_KEY));
        assertEquals("Hans", map.get(SCRIPT_KEY));
        assertEquals("POSIX", map.get(VARIANT_KEY));
    }

    @Test
    public void testToMap_InsertionOrderIsPreserved() {
        Locale locale = new Locale.Builder()
                .setLanguage("fr")
                .setRegion("CA")
                .setScript("Latn")
                .setVariant("1901")
                .build();
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        // CompactMap.Builder().insertionOrder() guarantees iteration order
        List<String> expectedOrder = new ArrayList<>();
        expectedOrder.add(LANG_KEY);
        expectedOrder.add(COUNTRY_KEY);
        expectedOrder.add(SCRIPT_KEY);
        expectedOrder.add(VARIANT_KEY);

        List<String> actualOrder = new ArrayList<>();
        for (Object key : map.keySet()) {
            actualOrder.add((String) key);
        }

        assertEquals(expectedOrder, actualOrder);
    }

    @Test
    public void testToMap_EmptyLanguageRootLocale() {
        Locale locale = Locale.ROOT; // language = "", no other parts
        Map<?, ?> map = LocaleConversions.toMap(locale, null);

        // Language key is always added, even if empty
        assertEquals(1, map.size());
        assertTrue(map.containsKey(LANG_KEY));
        assertEquals("", map.get(LANG_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullLocale_ThrowsNPE() {
        LocaleConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType_ThrowsClassCastException() {
        LocaleConversions.toMap("not a locale", null);
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks – ensure the returned map is a CompactMap
     * ---------------------------------------------------------------------- */

    @Test
    public void testToMap_ReturnsCompactMapInstance() {
        Locale locale = Locale.CANADA_FRENCH;
        Map<?, ?> map = LocaleConversions.toMap(locale, null);
        assertTrue(map instanceof CompactMap);
    }
}
