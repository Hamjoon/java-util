package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toLocale_32_SBTest {

    @Test
    public void testToLocale() {
        // Arrange: create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: valid language tag should produce a Locale with expected language and country
        Locale locale = StringConversions.toLocale("en-US", mockConverter);
        assertNotNull("Locale should not be null for a valid language tag", locale);
        assertEquals("Language should be 'en'", "en", locale.getLanguage());
        assertEquals("Country should be 'US'", "US", locale.getCountry());

        // Act & Assert: empty string should result in null
        assertNull("Empty string should return null", StringConversions.toLocale("", mockConverter));

        // Act & Assert: null input should also result in null (StringUtilities.isEmpty treats null as empty)
        assertNull("Null input should return null", StringConversions.toLocale(null, mockConverter));
    }
}
