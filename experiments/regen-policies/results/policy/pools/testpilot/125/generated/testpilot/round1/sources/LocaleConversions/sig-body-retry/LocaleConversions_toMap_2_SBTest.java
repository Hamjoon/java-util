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

    // Keys used by {@link LocaleConversions#toMap}.  They are defined as string literals
    // because the original constants (LANGUAGE, COUNTRY, SCRIPT, VARIANT) are not
    // present in the current version of {@code LocaleConversions}.
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_COUNTRY  = "country";
    private static final String KEY_SCRIPT   = "script";
    private static final String KEY_VARIANT  = "variant";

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
        assertEquals("en",   fullMap.get(KEY_LANGUAGE));
        assertEquals("US",   fullMap.get(KEY_COUNTRY));
        assertEquals("Latn", fullMap.get(KEY_SCRIPT));
        assertEquals("POSIX",fullMap.get(KEY_VARIANT));

        // Locale with only language (no country, script or variant)
        Locale languageOnly = new Locale("fr");
        Map<?, ?> langMap = LocaleConversions.toMap(languageOnly, mockConverter);
        assertNotNull(langMap);
        assertEquals(1, langMap.size());
        assertEquals("fr", langMap.get(KEY_LANGUAGE));
        assertFalse(langMap.containsKey(KEY_COUNTRY));
        assertFalse(langMap.containsKey(KEY_SCRIPT));
        assertFalse(langMap.containsKey(KEY_VARIANT));

        // Locale with language and country only
        Locale langCountry = new Locale("de", "DE");
        Map<?, ?> lcMap = LocaleConversions.toMap(langCountry, mockConverter);
        assertNotNull(lcMap);
        assertEquals(2, lcMap.size());
        assertEquals("de", lcMap.get(KEY_LANGUAGE));
        assertEquals("DE", lcMap.get(KEY_COUNTRY));
        assertFalse(lcMap.containsKey(KEY_SCRIPT));
        assertFalse(lcMap.containsKey(KEY_VARIANT));
    }
}
