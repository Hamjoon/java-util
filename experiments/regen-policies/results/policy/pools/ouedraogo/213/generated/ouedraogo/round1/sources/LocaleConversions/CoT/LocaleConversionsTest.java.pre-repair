package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocaleConversionsTest {

    // ----------------------------------------------------------------------
    // 1. List of public methods in LocaleConversions
    // ----------------------------------------------------------------------
    // LocaleConversions does not expose any public methods.
    // It only provides two package‑private static helpers:
    //   static String toString(Object from, Converter converter)
    //   static Map<?,?> toMap(Object from, Converter converter)
    // Both are exercised below.

    // ----------------------------------------------------------------------
    // 2. Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testToStringReturnsLanguageTag() {
        Locale locale = Locale.forLanguageTag("en-US");
        // the Converter argument is not used by the implementation, null is acceptable
        String result = LocaleConversions.toString(locale, null);
        assertEquals("en-US", result);
    }

    @Test
    public void testToStringWithComplexLocale() {
        // language + script + region + variant
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Latn")
                .setRegion("RS")
                .setVariant("rozaj")
                .build();

        String result = LocaleConversions.toString(locale, null);
        // Expected BCP‑47 tag: sr-Latn-RS-rozaj
        assertEquals("sr-Latn-RS-rozaj", result);
    }

    @Test
    public void testToMapCreatesCorrectMap() {
        Locale locale = Locale.forLanguageTag("fr-CA");
        Map<?,?> map = LocaleConversions.toMap(locale, null);

        // The map must contain a single entry with key MapConversions.LOCALE
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.LOCALE));
        assertEquals("fr-CA", map.get(MapConversions.LOCALE));
    }

    // ----------------------------------------------------------------------
    // 3. Edge‑case and exception tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullLocaleThrowsNPE() {
        LocaleConversions.toString(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWithWrongTypeThrowsClassCastException() {
        // Passing a non‑Locale object forces a cast failure inside the method
        LocaleConversions.toString("not a locale", null);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullLocaleThrowsNPE() {
        LocaleConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithWrongTypeThrowsClassCastException() {
        LocaleConversions.toMap(12345, null);
    }

    // ----------------------------------------------------------------------
    // 4. Additional sanity checks using a real Converter instance
    // ----------------------------------------------------------------------
    @Test
    public void testMethodsAcceptRealConverterInstance() {
        // Construct a minimal Converter – the internal logic does not depend on it
        ConverterOptions options = new ConverterOptions(); // assumes a public no‑arg ctor
        Converter converter = new Converter(options);

        Locale locale = Locale.forLanguageTag("de-DE");
        String tag = LocaleConversions.toString(locale, converter);
        assertEquals("de-DE", tag);

        Map<?,?> map = LocaleConversions.toMap(locale, converter);
        assertThat(map, hasEntry(MapConversions.LOCALE, "de-DE"));
    }
}
