package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Locale;
import java.util.Map;

/**
 * Tests for {@link LocaleConversions#toMap(Object, Converter)}.
 */
public class LocaleConversions_toMap_2_SBTest {

    @Test
    public void testToMap() {
        // Mock a Converter – the implementation does not use it, but the signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Locale with all fields populated (language, country, script, variant)
        Locale fullLocale = new Locale.Builder()
                .setLanguage("en")
                .setRegion("US")
                .setScript("Latn")
                .setVariant("POSIX")
                .build();

        Map<?, ?> fullMap = LocaleConversions.toMap(fullLocale, mockConverter);
        assertNotNull(fullMap);
        assertEquals(4, fullMap.size());
        assertEquals("en", fullMap.get(LocaleConversions.LANGUAGE));
        assertEquals("US", fullMap.get(LocaleConversions.COUNTRY));
        assertEquals("Latn", fullMap.get(LocaleConversions.SCRIPT));
        assertEquals("POSIX", fullMap.get(LocaleConversions.VARIANT));

        // Locale with only language (no country, script or variant)
        Locale languageOnly = new Locale("fr");
        Map<?, ?> langMap = LocaleConversions.toMap(languageOnly, mockConverter);
        assertNotNull(langMap);
        assertEquals(1, langMap.size());
        assertEquals("fr", langMap.get(LocaleConversions.LANGUAGE));
        assertFalse(langMap.containsKey(LocaleConversions.COUNTRY));
        assertFalse(langMap.containsKey(LocaleConversions.SCRIPT));
        assertFalse(langMap.containsKey(LocaleConversions.VARIANT));

        // Locale with language and country only
        Locale langCountry = new Locale("de", "DE");
        Map<?, ?> lcMap = LocaleConversions.toMap(langCountry, mockConverter);
        assertNotNull(lcMap);
        assertEquals(2, lcMap.size());
        assertEquals("de", lcMap.get(LocaleConversions.LANGUAGE));
        assertEquals("DE", lcMap.get(LocaleConversions.COUNTRY));
        assertFalse(lcMap.containsKey(LocaleConversions.SCRIPT));
        assertFalse(lcMap.containsKey(LocaleConversions.VARIANT));
    }
}
