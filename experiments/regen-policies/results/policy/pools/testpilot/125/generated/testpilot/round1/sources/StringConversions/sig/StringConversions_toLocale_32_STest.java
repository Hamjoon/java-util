package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Locale;

/**
 * Tests for {@link StringConversions#toLocale(Object, Converter)}.
 */
public class StringConversions_toLocale_32_STest {

    @Test
    public void testToLocale() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a well‑formed locale string.
        Object stringInput = "en_US";
        Locale localeFromString = StringConversions.toLocale(stringInput, mockConverter);
        assertNotNull("Locale should not be null for a valid string", localeFromString);
        assertEquals("Language part should be 'en'", "en", localeFromString.getLanguage());
        assertEquals("Country part should be 'US'", "US", localeFromString.getCountry());

        // 2. Pass an existing Locale – the same instance should be returned.
        Locale existing = Locale.FRANCE;
        Locale localeFromLocale = StringConversions.toLocale(existing, mockConverter);
        assertSame("When a Locale is supplied it should be returned unchanged", existing, localeFromLocale);

        // 3. Pass null – the result should be null.
        Locale localeFromNull = StringConversions.toLocale(null, mockConverter);
        assertNull("Null input should produce a null result", localeFromNull);

        // Verify that the Converter was never invoked – toLocale should handle the
        // conversion itself for the supported input types.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
