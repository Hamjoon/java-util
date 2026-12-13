package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toLocale_25_SBTest {

    @Test
    public void testToLocale() {
        // -------------------------------------------------
        // Arrange – a mock Converter that simply returns the
        // supplied value unchanged (identity conversion).
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // -------------------------------------------------
        // 1. Convert from a simple String like "en_US"
        // -------------------------------------------------
        String stringForm = "en_US";
        Locale fromString = MapConversions.toLocale(stringForm, converter);
        assertEquals("Language should be 'en'", "en", fromString.getLanguage());
        assertEquals("Country should be 'US'", "US", fromString.getCountry());
        assertEquals("Variant should be empty", "", fromString.getVariant());

        // -------------------------------------------------
        // 2. Convert from a Map containing language & country
        // -------------------------------------------------
        Map<String, Object> mapForm = new HashMap<>();
        mapForm.put("language", "fr");
        mapForm.put("country", "CA");
        Locale fromMap = MapConversions.toLocale(mapForm, converter);
        assertEquals("Language should be 'fr'", "fr", fromMap.getLanguage());
        assertEquals("Country should be 'CA'", "CA", fromMap.getCountry());
        assertEquals("Variant should be empty", "", fromMap.getVariant());

        // -------------------------------------------------
        // 3. Convert from a Map that also includes a variant
        // -------------------------------------------------
        Map<String, Object> mapWithVariant = new HashMap<>();
        mapWithVariant.put("language", "de");
        mapWithVariant.put("country", "DE");
        mapWithVariant.put("variant", "POSIX");
        Locale fromMapVariant = MapConversions.toLocale(mapWithVariant, converter);
        assertEquals("Language should be 'de'", "de", fromMapVariant.getLanguage());
        assertEquals("Country should be 'DE'", "DE", fromMapVariant.getCountry());
        assertEquals("Variant should be 'POSIX'", "POSIX", fromMapVariant.getVariant());

        // -------------------------------------------------
        // 4. Passing an already‑constructed Locale should return it unchanged
        // -------------------------------------------------
        Locale original = Locale.JAPAN;
        Locale fromLocale = MapConversions.toLocale(original, converter);
        assertSame("Should return the same Locale instance when given a Locale", original, fromLocale);
    }
}
