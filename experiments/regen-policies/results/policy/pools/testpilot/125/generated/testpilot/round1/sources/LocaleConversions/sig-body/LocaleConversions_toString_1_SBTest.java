package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Locale;

/**
 * Tests for {@link LocaleConversions#toString(Object, Converter)}.
 */
public class LocaleConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange – a proper Locale instance
        Locale locale = new Locale("en", "US", "POSIX");
        String expectedTag = locale.toLanguageTag();

        // A Converter is required by the signature but not used by the implementation.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Locale to a String
        String actualTag = LocaleConversions.toString(locale, mockConverter);

        // Assert – the result must be the language tag of the Locale
        assertEquals("Locale should be converted to its language tag", expectedTag, actualTag);

        // Additional check – passing a non‑Locale should result in a ClassCastException
        Object notALocale = new Object();
        try {
            LocaleConversions.toString(notALocale, mockConverter);
            fail("Expected ClassCastException when passing a non‑Locale object");
        } catch (ClassCastException e) {
            // Expected path – nothing to do
        }
    }
}
