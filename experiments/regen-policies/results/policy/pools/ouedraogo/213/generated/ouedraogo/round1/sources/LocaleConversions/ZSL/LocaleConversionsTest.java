package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;

public class LocaleConversionsTest {

    /** Helper to create a simple Converter instance – the methods under test do not use it. */
    private static Converter createConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToStringSimpleLocale() {
        Locale locale = Locale.US; // en-US
        String result = LocaleConversions.toString(locale, createConverter());
        assertEquals("en-US", result);
    }

    @Test
    public void testToStringRootLocale() {
        Locale locale = Locale.ROOT; // empty language tag
        String result = LocaleConversions.toString(locale, createConverter());
        assertEquals("", result);
    }

    @Test
    public void testToStringLocaleWithVariant() {
        // Locale with language, country and variant
        Locale locale = new Locale("en", "GB", "POSIX");
        String result = LocaleConversions.toString(locale, createConverter());
        // According to Locale.toLanguageTag(), variant is lower‑cased and appended.
        assertEquals("en-GB-posix", result);
    }

    @Test
    public void testToStringLocaleWithScript() {
        // Locale with language, script, and region
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Cyrl")
                .setRegion("RS")
                .build(); // Expected tag: sr-Cyrl-RS
        String result = LocaleConversions.toString(locale, createConverter());
        assertEquals("sr-Cyrl-RS", result);
    }

    @Test
    public void testToStringLocaleWithLanguageOnly() {
        Locale locale = new Locale("fr"); // French, no country
        String result = LocaleConversions.toString(locale, createConverter());
        assertEquals("fr", result);
    }

    @Test
    public void testToMapSimpleLocale() {
        Locale locale = Locale.CANADA_FRENCH; // fr-CA
        Map<?, ?> map = LocaleConversions.toMap(locale, createConverter());

        assertNotNull("Map should not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // The key is defined in MapConversions.LOCALE
        Object key = MapConversions.LOCALE;
        assertTrue("Map should contain the LOCALE key", map.containsKey(key));

        Object value = map.get(key);
        assertEquals("Value should be the language tag of the locale", "fr-CA", value);
    }

    @Test
    public void testToMapLocaleWithAllComponents() {
        Locale locale = new Locale.Builder()
                .setLanguage("zh")
                .setScript("Hans")
                .setRegion("CN")
                .setVariant("POSIX")
                .build(); // Expected tag: zh-Hans-CN-posix

        Map<?, ?> map = LocaleConversions.toMap(locale, createConverter());

        assertNotNull(map);
        assertEquals(1, map.size());

        assertTrue(map.containsKey(MapConversions.LOCALE));
        assertEquals("zh-Hans-CN-posix", map.get(MapConversions.LOCALE));
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWithInvalidObject() {
        // Passing an object that is not a Locale should cause a ClassCastException
        Object notALocale = "I am not a locale";
        LocaleConversions.toString(notALocale, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidObject() {
        // Passing an object that is not a Locale should cause a ClassCastException
        Object notALocale = Integer.valueOf(42);
        LocaleConversions.toMap(notALocale, createConverter());
    }

    @Test
    public void testToStringIgnoresConverterArgument() {
        Locale locale = Locale.JAPAN; // ja-JP
        // Create a converter that would throw if used (by overriding behavior via a subclass is not allowed,
        // so we simply verify that the result is correct regardless of the converter instance).
        Converter converter = createConverter();
        String result = LocaleConversions.toString(locale, converter);
        assertEquals("ja-JP", result);
    }

    @Test
    public void testToMapIgnoresConverterArgument() {
        Locale locale = Locale.ITALY; // it-IT
        Converter converter = createConverter();
        Map<?, ?> map = LocaleConversions.toMap(locale, converter);
        assertEquals("it-IT", map.get(MapConversions.LOCALE));
    }
}
