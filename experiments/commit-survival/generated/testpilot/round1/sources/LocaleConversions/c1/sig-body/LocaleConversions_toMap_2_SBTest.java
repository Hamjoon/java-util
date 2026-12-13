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
        // Converter is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Language only
        Locale locLangOnly = new Locale("fr");
        Map<?, ?> mapLangOnly = LocaleConversions.toMap(locLangOnly, converter);
        assertEquals(1, mapLangOnly.size());
        assertEquals("fr", mapLangOnly.get(LocaleConversions.LANGUAGE));

        // 2. Language + Country
        Locale locLangCountry = new Locale("en", "GB");
        Map<?, ?> mapLangCountry = LocaleConversions.toMap(locLangCountry, converter);
        assertEquals(2, mapLangCountry.size());
        assertEquals("en", mapLangCountry.get(LocaleConversions.LANGUAGE));
        assertEquals("GB", mapLangCountry.get(LocaleConversions.COUNTRY));

        // 3. Language + Script
        Locale locLangScript = new Locale.Builder()
                .setLanguage("en")
                .setScript("Latn")
                .build();
        Map<?, ?> mapLangScript = LocaleConversions.toMap(locLangScript, converter);
        assertEquals(2, mapLangScript.size());
        assertEquals("en", mapLangScript.get(LocaleConversions.LANGUAGE));
        assertEquals("Latn", mapLangScript.get(LocaleConversions.SCRIPT));

        // 4. Language + Country + Variant
        Locale locLangCountryVariant = new Locale("en", "US", "POSIX");
        Map<?, ?> mapLangCountryVariant = LocaleConversions.toMap(locLangCountryVariant, converter);
        assertEquals(3, mapLangCountryVariant.size());
        assertEquals("en", mapLangCountryVariant.get(LocaleConversions.LANGUAGE));
        assertEquals("US", mapLangCountryVariant.get(LocaleConversions.COUNTRY));
        assertEquals("POSIX", mapLangCountryVariant.get(LocaleConversions.VARIANT));

        // 5. All fields populated
        Locale locAll = new Locale.Builder()
                .setLanguage("zh")
                .setRegion("CN")
                .setScript("Hans")
                .setVariant("POSIX")
                .build();
        Map<?, ?> mapAll = LocaleConversions.toMap(locAll, converter);
        assertEquals(4, mapAll.size());
        assertEquals("zh", mapAll.get(LocaleConversions.LANGUAGE));
        assertEquals("CN", mapAll.get(LocaleConversions.COUNTRY));
        assertEquals("Hans", mapAll.get(LocaleConversions.SCRIPT));
        assertEquals("POSIX", mapAll.get(LocaleConversions.VARIANT));

        // Verify that the returned map is a CompactLinkedMap (implementation detail)
        assertTrue(mapAll instanceof CompactLinkedMap);
    }
}
