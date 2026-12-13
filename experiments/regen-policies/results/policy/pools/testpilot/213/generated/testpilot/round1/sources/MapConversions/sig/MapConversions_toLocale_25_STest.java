package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toLocale(Object, Converter)}.
 */
public class MapConversions_toLocale_25_STest {

    @Test
    public void testToLocale() {
        // a mock Converter – the implementation of toLocale does not depend on it for the cases we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Passing a Locale instance should return the same instance (or an equal one)
        Locale original = Locale.FRANCE;
        Locale resultFromLocale = MapConversions.toLocale(original, mockConverter);
        assertEquals("Locale instance should be returned unchanged", original, resultFromLocale);

        // 2. Passing a String like \"en_US\" should be parsed into a Locale
        String localeString = "en_US";
        Locale expectedFromString = new Locale("en", "US");
        Locale resultFromString = MapConversions.toLocale(localeString, mockConverter);
        assertEquals("String 'en_US' should be converted to Locale(en,US)", expectedFromString, resultFromString);

        // 3. Passing a Map with language, country and variant keys should be converted
        Map<String, Object> localeMap = new HashMap<>();
        localeMap.put("language", "de");
        localeMap.put("country", "DE");
        localeMap.put("variant", "POSIX");
        Locale expectedFromMap = new Locale("de", "DE", "POSIX");
        Locale resultFromMap = MapConversions.toLocale(localeMap, mockConverter);
        assertEquals("Map with language, country, variant should be converted to matching Locale",
                     expectedFromMap, resultFromMap);
    }
}
