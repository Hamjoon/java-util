package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.LOCALE;
import static org.junit.Assert.*;

public class LocaleConversionsTest {

    /**
     * Typical usage: a regular Locale object is converted to its language‑tag string.
     */
    @Test
    public void testToStringTypical() {
        Locale locale = Locale.US; // en-US
        String result = LocaleConversions.toString(locale, null);
        assertEquals("en-US", result);
    }

    /**
     * Edge case: Locale with only language (no country or variant).
     */
    @Test
    public void testToStringLanguageOnly() {
        Locale locale = new Locale("fr"); // French, no country
        String result = LocaleConversions.toString(locale, null);
        assertEquals("fr", result);
    }

    /**
     * Edge case: ROOT locale – its language tag is the empty string.
     */
    @Test
    public void testToStringRootLocale() {
        Locale locale = Locale.ROOT;
        String result = LocaleConversions.toString(locale, null);
        assertEquals("", result);
    }

    /**
     * Error scenario: passing null should throw a NullPointerException
     * (the method casts the argument to Locale before calling any method).
     */
    @Test(expected = NullPointerException.class)
    public void testToStringNullArgument() {
        LocaleConversions.toString(null, null);
    }

    /**
     * Error scenario: passing an object that is not a Locale should throw a ClassCastException.
     */
    @Test(expected = ClassCastException.class)
    public void testToStringWrongType() {
        Object notALocale = "not a locale";
        LocaleConversions.toString(notALocale, null);
    }

    /**
     * Typical usage of toMap: the map contains exactly one entry with the LOCALE key
     * and the language‑tag string as the value.
     */
    @Test
    public void testToMapTypical() {
        Locale locale = Locale.CANADA_FRENCH; // fr-CA
        Map<?, ?> map = LocaleConversions.toMap(locale, null);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(LOCALE));
        assertEquals("fr-CA", map.get(LOCALE));
    }

    /**
     * Edge case: ROOT locale should result in an empty string value.
     */
    @Test
    public void testToMapRootLocale() {
        Locale locale = Locale.ROOT;
        Map<?, ?> map = LocaleConversions.toMap(locale, null);
        assertEquals("", map.get(LOCALE));
    }

    /**
     * Error scenario: passing null to toMap should throw NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullArgument() {
        LocaleConversions.toMap(null, null);
    }

    /**
     * Error scenario: passing a non‑Locale object should throw ClassCastException.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapWrongType() {
        Object notALocale = Integer.valueOf(42);
        LocaleConversions.toMap(notALocale, null);
    }

    /**
     * Verify that the map returned by toMap is mutable (it is a LinkedHashMap)
     * and that modifications do not affect the conversion logic.
     */
    @Test
    public void testToMapMutability() {
        Locale locale = Locale.JAPAN; // ja-JP
        Map<?, ?> map = LocaleConversions.toMap(locale, null);
        // Cast to a mutable type to modify it
        @SuppressWarnings("unchecked")
        Map<String, Object> mutableMap = (Map<String, Object>) map;
        mutableMap.put("extraKey", "extraValue");
        assertEquals(2, mutableMap.size());
        assertEquals("extraValue", mutableMap.get("extraKey"));
        // The original LOCALE entry must still be correct
        assertEquals("ja-JP", mutableMap.get(LOCALE));
    }
}
