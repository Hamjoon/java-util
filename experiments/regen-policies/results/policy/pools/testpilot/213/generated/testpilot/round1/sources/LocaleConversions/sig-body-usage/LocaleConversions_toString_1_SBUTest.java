package com.cedarsoftware.util.convert;

import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class LocaleConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: Locale is correctly converted to its language tag
        Locale usLocale = Locale.forLanguageTag("en-US");
        String usTag = LocaleConversions.toString(usLocale, mockConverter);
        assertEquals("en-US", usTag);

        Locale frLocale = Locale.forLanguageTag("fr-CA");
        String frTag = LocaleConversions.toString(frLocale, mockConverter);
        assertEquals("fr-CA", frTag);

        // Act & Assert: Passing a non‑Locale object should result in a ClassCastException
        try {
            LocaleConversions.toString("not a locale", mockConverter);
            fail("Expected ClassCastException when passing a non‑Locale object");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}
