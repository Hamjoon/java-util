package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toLocale_32_SBTest {

    @Test
    public void testToLocale() {
        // Converter is not used by the method, so we can safely pass null
        Converter dummyConverter = null;

        // 1. Null input should return null
        assertNull("Null input should produce null Locale", StringConversions.toLocale(null, dummyConverter));

        // 2. Empty string input should return null
        assertNull("Empty string should produce null Locale", StringConversions.toLocale("", dummyConverter));

        // 3. Valid language tag "en-US" should produce the correct Locale
        Locale enUs = StringConversions.toLocale("en-US", dummyConverter);
        assertNotNull("Locale for 'en-US' should not be null", enUs);
        assertEquals("Locale for 'en-US' should match Locale.forLanguageTag", Locale.forLanguageTag("en-US"), enUs);

        // 4. Valid language tag without region "fr" should produce the correct Locale
        Locale fr = StringConversions.toLocale("fr", dummyConverter);
        assertNotNull("Locale for 'fr' should not be null", fr);
        assertEquals("Locale for 'fr' should match Locale.forLanguageTag", Locale.forLanguageTag("fr"), fr);
    }
}
