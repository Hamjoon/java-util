package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;

public class LocaleConversions_toMap_2_SBTest {

    @Test
    public void testToMap() {
        // -------------------------------------------------
        // 1. Locale with only language (no country, script, variant)
        // -------------------------------------------------
        Locale languageOnly = new Locale("fr"); // French, no country
        Converter mockConverter = Mockito.mock(Converter.class);

        @SuppressWarnings("unchecked")
        Map<String, Object> map1 = (Map<String, Object>) LocaleConversions.toMap(languageOnly, mockConverter);

        // language must always be present
        assertEquals("fr", map1.get(LocaleConversions.LANGUAGE));
        // other keys must be absent because they are empty strings
        assertFalse(map1.containsKey(LocaleConversions.COUNTRY));
        assertFalse(map1.containsKey(LocaleConversions.SCRIPT));
        assertFalse(map1.containsKey(LocaleConversions.VARIANT));

        // -------------------------------------------------
        // 2. Locale with language, country, script and variant
        // -------------------------------------------------
        Locale fullLocale = new Locale.Builder()
                .setLanguage("en")
                .setRegion("GB")
                .setScript("Latn")
                .setVariant("POSIX")
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map2 = (Map<String, Object>) LocaleConversions.toMap(fullLocale, mockConverter);

        // All fields should be present and correctly populated
        assertEquals("en", map2.get(LocaleConversions.LANGUAGE));
        assertEquals("GB", map2.get(LocaleConversions.COUNTRY));
        assertEquals("Latn", map2.get(LocaleConversions.SCRIPT));
        assertEquals("POSIX", map2.get(LocaleConversions.VARIANT));

        // Verify the map implementation is the expected CompactLinkedMap
        assertTrue(map2 instanceof CompactLinkedMap);
    }
}
