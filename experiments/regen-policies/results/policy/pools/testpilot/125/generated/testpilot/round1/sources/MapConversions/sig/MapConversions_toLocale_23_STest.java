package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toLocale_23_STest {

    @Test
    public void testToLocale() {
        // -----------------------------------------------------------------
        // Prepare a mock Converter that simply returns the String representation
        // of any supplied value. This mimics the default conversion behaviour
        // used by MapConversions when a real Converter is supplied.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> String.valueOf(invocation.getArgument(0)));

        // -----------------------------------------------------------------
        // 1. Convert a simple String representation of a locale.
        //    Expected format: language_COUNTRY (underscore) or language-COUNTRY.
        // -----------------------------------------------------------------
        Locale fromString = MapConversions.toLocale("de_DE", mockConverter);
        assertEquals(new Locale("de", "DE"), fromString);

        // -----------------------------------------------------------------
        // 2. Convert a Map that already contains String values for language
        //    and country. No variant is supplied – the resulting Locale should
        //    contain only language and country.
        // -----------------------------------------------------------------
        Map<String, Object> stringMap = new CompactMap<>();
        stringMap.put("language", "es");
        stringMap.put("country", "MX");
        Locale fromStringMap = MapConversions.toLocale(stringMap, mockConverter);
        assertEquals(new Locale("es", "MX"), fromStringMap);

        // -----------------------------------------------------------------
        // 3. Convert a Map whose values are NOT Strings. The mock Converter
        //    will be invoked to turn each value into a String before the
        //    Locale is constructed. Verify that the Locale reflects the
        //    converted values and that the Converter was called for each key.
        // -----------------------------------------------------------------
        Map<String, Object> mixedMap = new CompactMap<>();
        mixedMap.put("language", 1);      // should become "it"
        mixedMap.put("country", false);  // should become "IT"
        mixedMap.put("variant", 5);      // should become "WIN"

        // Stub specific conversions for clarity (the generic stub above would also work)
        Mockito.when(mockConverter.convert(1, String.class)).thenReturn("it");
        Mockito.when(mockConverter.convert(false, String.class)).thenReturn("IT");
        Mockito.when(mockConverter.convert(5, String.class)).thenReturn("WIN");

        Locale fromMixedMap = MapConversions.toLocale(mixedMap, mockConverter);
        assertEquals(new Locale("it", "IT", "WIN"), fromMixedMap);

        // Verify that the converter was invoked exactly once for each map entry
        Mockito.verify(mockConverter).convert(1, String.class);
        Mockito.verify(mockConverter).convert(false, String.class);
        Mockito.verify(mockConverter).convert(5, String.class);
    }
}
