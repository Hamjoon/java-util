package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toLocale(Object, Converter)}.
 *
 * The current implementation of {@code MapConversions.toLocale(Object, Converter)} expects the
 * supplied {@code Object} to be a {@link Map} containing the keys {@code "language"},
 * {@code "country"} and optionally {@code "variant"}.  Supplying a {@link Locale} or a
 * {@link String} results in a {@code ClassCastException}.  This test therefore verifies the
 * supported Map‑based conversion and also confirms that unsupported types indeed throw the
 * expected exception.
 */
public class MapConversions_toLocale_25_STest {

    @Test
    public void testToLocaleFromMap() {
        // a mock Converter – the implementation of toLocale does not depend on it for the cases we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Passing a Map with language, country and variant keys should be converted
        Map<String, Object> localeMap = new HashMap<>();
        localeMap.put("language", "de");
        localeMap.put("country", "DE");
        localeMap.put("variant", "POSIX");

        Locale expected = new Locale("de", "DE", "POSIX");
        Locale result = MapConversions.toLocale(localeMap, mockConverter);

        assertEquals("Map with language, country, variant should be converted to matching Locale",
                     expected, result);
    }

    @Test
    public void testToLocaleUnsupportedTypesThrowClassCastException() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // 2. Supplying a Locale instance should throw ClassCastException (current implementation)
        Locale locale = Locale.FRANCE;
        try {
            MapConversions.toLocale(locale, mockConverter);
            fail("Expected ClassCastException when passing a Locale instance");
        } catch (ClassCastException e) {
            // expected
        }

        // 3. Supplying a String should also throw ClassCastException
        String localeString = "en_US";
        try {
            MapConversions.toLocale(localeString, mockConverter);
            fail("Expected ClassCastException when passing a String");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
