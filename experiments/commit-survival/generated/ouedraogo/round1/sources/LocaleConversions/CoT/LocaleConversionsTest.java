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

    // a reusable Converter instance – the implementation details are not needed for these tests
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /** -----------------------------------------------------------------------
     *  Public method signatures extracted from LocaleConversions
     *  -----------------------------------------------------------------------
     *  static String toString(Object from, Converter converter)
     *  static Map<?, ?> toMap(Object from, Converter converter)
     *  -----------------------------------------------------------------------
     */

    /** --------------------------- Basic functionality tests --------------------------- */

    @Test
    public void testToString_basicLocale() {
        Locale locale = Locale.forLanguageTag("en-US");
        String result = LocaleConversions.toString(locale, CONVERTER);
        assertEquals("en-US", result);
    }

    @Test
    public void testToMap_languageOnly() {
        Locale locale = new Locale("fr");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, CONVERTER);

        assertEquals(1, map.size());
        assertEquals("fr", map.get(LANGUAGE));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMap_languageAndCountry() {
        Locale locale = new Locale("de", "DE");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, CONVERTER);

        assertEquals(2, map.size());
        assertEquals("de", map.get(LANGUAGE));
        assertEquals("DE", map.get(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMap_withScript() {
        Locale locale = new Locale.Builder()
                .setLanguage("zh")
                .setScript("Hans")
                .build();
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, CONVERTER);

        assertEquals(2, map.size());
        assertEquals("zh", map.get(LANGUAGE));
        assertEquals("Hans", map.get(SCRIPT));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMap_withVariant() {
        Locale locale = new Locale("en", "GB", "POSIX");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, CONVERTER);

        assertEquals(3, map.size());
        assertEquals("en", map.get(LANGUAGE));
        assertEquals("GB", map.get(COUNTRY));
        assertEquals("POSIX", map.get(VARIANT));
        assertFalse(map.containsKey(SCRIPT));
    }

    @Test
    public void testToMap_allFieldsPresent() {
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Latn")
                .setRegion("RS")
                .setVariant("EURO")
                .build();
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, CONVERTER);

        assertEquals(4, map.size());
        assertEquals("sr", map.get(LANGUAGE));
        assertEquals("RS", map.get(COUNTRY));
        assertEquals("Latn", map.get(SCRIPT));
        assertEquals("EURO", map.get(VARIANT));
    }

    /** --------------------------- Edge case & exception tests --------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToString_nullFrom_throwsNPE() {
        LocaleConversions.toString(null, CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_invalidFrom_throwsClassCastException() {
        LocaleConversions.toString("not a locale", CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_nullFrom_throwsNPE() {
        LocaleConversions.toMap(null, CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_invalidFrom_throwsClassCastException() {
        LocaleConversions.toMap(12345, CONVERTER);
    }

    @Test
    public void testToMap_emptyLanguage_andCountryAreOmitted() {
        // Locale with empty language and country – both should be omitted from the map
        Locale locale = new Locale("", "");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, CONVERTER);

        // Even though language is empty, the method still puts the LANGUAGE key with empty string
        // because it does not check for content on language (only on country, script, variant).
        assertEquals(1, map.size());
        assertEquals("", map.get(LANGUAGE));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMap_scriptAndVariantEmptyAreOmitted() {
        // Locale with language and country, but empty script and variant strings
        Locale locale = new Locale.Builder()
                .setLanguage("en")
                .setRegion("US")
                .setScript("")
                .setVariant("")
                .build();
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, CONVERTER);

        assertEquals(2, map.size());
        assertEquals("en", map.get(LANGUAGE));
        assertEquals("US", map.get(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    /** --------------------------- Additional sanity checks --------------------------- */

    @Test
    public void testToString_usingLocaleBuilderProducesCorrectTag() {
        Locale locale = new Locale.Builder()
                .setLanguage("es")
                .setRegion("MX")
                .setScript("Latn")
                .setVariant("POSIX")
                .build();
        String tag = LocaleConversions.toString(locale, CONVERTER);
        // The exact format depends on JDK implementation, but it must contain language, script, region and variant
        assertTrue(tag.startsWith("es"));
        assertTrue(tag.contains("Latn"));
        assertTrue(tag.contains("MX"));
        assertTrue(tag.contains("POSIX"));
    }
}
