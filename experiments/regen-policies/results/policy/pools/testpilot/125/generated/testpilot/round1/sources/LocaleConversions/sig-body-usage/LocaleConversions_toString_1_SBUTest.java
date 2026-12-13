package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Locale;
import org.mockito.Mockito;

/**
 * Tests for {@link LocaleConversions#toString(Object, Converter)}.
 */
public class LocaleConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a normal Locale instance
        Locale locale = new Locale("en", "US", "POSIX");
        // The Converter argument is not used by the implementation, but we provide a mock to ensure
        // that passing a non‑null converter does not affect the result.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        String result = LocaleConversions.toString(locale, mockConverter);

        // Assert: the result must be the language tag of the locale
        assertEquals("en-US-POSIX", result);

        // Also verify that the mock converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }

    @Test
    public void testToStringWithNullConverter() {
        // Arrange: a simple Locale with only language
        Locale locale = Locale.FRENCH; // language = "fr"

        // Act
        String result = LocaleConversions.toString(locale, null);

        // Assert
        assertEquals("fr", result);
    }

    @Test
    public void testToStringWithNullLocale() {
        // Act & Assert: passing null as the object should return null (the implementation follows
        // the contract of most converters in the library).
        assertNull(LocaleConversions.toString(null, null));
    }

    @Test
    public void testToStringWithInvalidType() {
        // Arrange: an object that is not a Locale
        Object notALocale = "I am not a locale";

        // Act & Assert: the method should throw a ClassCastException
        try {
            LocaleConversions.toString(notALocale, null);
            fail("Expected ClassCastException when passing a non‑Locale object");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
