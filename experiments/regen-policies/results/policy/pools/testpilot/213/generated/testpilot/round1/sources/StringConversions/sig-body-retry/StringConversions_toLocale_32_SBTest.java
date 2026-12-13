package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Locale;

public class StringConversions_toLocale_32_SBTest {

    @Test
    public void testToLocale() {
        // 1. Null input should be treated as empty and return null
        assertNull("Null input must return null", StringConversions.toLocale(null, null));

        // 2. Empty string input should return null
        assertNull("Empty string must return null", StringConversions.toLocale("", null));

        // 3. Valid BCP‑47 language tag should be converted to the correct Locale
        Locale usLocale = StringConversions.toLocale("en-US", null);
        assertNotNull("Valid language tag must not return null", usLocale);
        assertEquals("Language part should be 'en'", "en", usLocale.getLanguage());
        assertEquals("Country part should be 'US'", "US", usLocale.getCountry());

        // 4. A malformed tag is still processed by Locale.forLanguageTag;
        //    it will produce a Locale with the whole string as the language.
        Locale malformed = StringConversions.toLocale("???", null);
        assertNotNull("Malformed tag must not return null", malformed);
        assertEquals("Language should be the raw tag when it cannot be parsed", "???", malformed.getLanguage());

        // 5. Passing a non‑String object should result in a ClassCastException
        try {
            StringConversions.toLocale(12345, null);
            fail("Expected ClassCastException when passing a non‑String object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
