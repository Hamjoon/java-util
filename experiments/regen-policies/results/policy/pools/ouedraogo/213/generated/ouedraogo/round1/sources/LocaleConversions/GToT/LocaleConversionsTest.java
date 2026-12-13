package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class LocaleConversionsTest {

    /* --------------------------------------------------------------------- */
    /* Helper – a minimal Converter instance (its methods are never used).   */
    /* --------------------------------------------------------------------- */
    private static final Converter DEFAULT_CONVERTER = new Converter(new ConverterOptions());

    /* --------------------------------------------------------------------- */
    /* BASIC TESTS */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringBasic() {
        Locale locale = Locale.US;                     // en_US
        String result = LocaleConversions.toString(locale, DEFAULT_CONVERTER);
        assertEquals("en-US", result);                 // Locale.toLanguageTag() format
    }

    @Test
    public void testToMapBasic() {
        Locale locale = Locale.CANADA_FRENCH;          // fr_CA
        Map<?,?> map = LocaleConversions.toMap(locale, DEFAULT_CONVERTER);

        // The map should be a LinkedHashMap with exactly one entry
        assertTrue(map instanceof LinkedHashMap);
        assertEquals(1, map.size());

        // Key must be the constant from MapConversions
        Object key = MapConversions.LOCALE;
        assertTrue(map.containsKey(key));
        assertEquals("fr-CA", map.get(key));
    }

    /* --------------------------------------------------------------------- */
    /* EDGE CASES – null 'from' */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToStringNullLocale() {
        LocaleConversions.toString(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullLocale() {
        LocaleConversions.toMap(null, DEFAULT_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* EDGE CASES – wrong type for 'from' */
    /* --------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testToStringInvalidObject() {
        LocaleConversions.toString("not a locale", DEFAULT_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidObject() {
        LocaleConversions.toMap(12345, DEFAULT_CONVERTER);
    }

    /* --------------------------------------------------------------------- */
    /* EDGE CASE – null Converter (converter argument is unused) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringWithNullConverter() {
        Locale locale = Locale.GERMANY;                // de_DE
        String result = LocaleConversions.toString(locale, null);
        assertEquals("de-DE", result);
    }

    @Test
    public void testToMapWithNullConverter() {
        Locale locale = Locale.JAPAN;                  // ja_JP
        Map<?,?> map = LocaleConversions.toMap(locale, null);

        assertEquals(1, map.size());
        assertEquals("ja-JP", map.get(MapConversions.LOCALE));
    }
}
