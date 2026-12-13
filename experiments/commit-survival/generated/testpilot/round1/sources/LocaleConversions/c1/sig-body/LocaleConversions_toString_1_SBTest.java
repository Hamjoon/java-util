package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Locale;

public class LocaleConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        Locale localeUS = Locale.US;                 // en-US
        Locale localeFR = Locale.FRANCE;             // fr-FR
        Locale localeES_MX = new Locale("es", "MX"); // es-MX

        // Act
        String resultUS = LocaleConversions.toString(localeUS, mockConverter);
        String resultFR = LocaleConversions.toString(localeFR, mockConverter);
        String resultES_MX = LocaleConversions.toString(localeES_MX, mockConverter);

        // Assert
        assertEquals("en-US", resultUS);
        assertEquals("fr-FR", resultFR);
        assertEquals("es-MX", resultES_MX);

        // Verify that the converter argument is not used (no interactions)
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional negative test: passing a non‑Locale should throw ClassCastException
        try {
            LocaleConversions.toString("not a locale", mockConverter);
            fail("Expected ClassCastException when passing a non‑Locale object");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Null handling: passing null should throw NullPointerException (as per cast behavior)
        try {
            LocaleConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
