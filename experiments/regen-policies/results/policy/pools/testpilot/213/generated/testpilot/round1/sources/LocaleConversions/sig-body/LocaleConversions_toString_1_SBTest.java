package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocaleConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Normal Locale conversion – US
        Locale us = Locale.US;
        String usTag = LocaleConversions.toString(us, null);
        assertEquals("en-US", usTag);

        // Normal Locale conversion – French (language only)
        Locale fr = Locale.FRENCH;
        Converter mockConverter = Mockito.mock(Converter.class);
        String frTag = LocaleConversions.toString(fr, mockConverter);
        assertEquals("fr", frTag);

        // Passing a non‑Locale object should result in a ClassCastException
        try {
            LocaleConversions.toString("not a locale", null);
            fail("Expected ClassCastException when passing a non‑Locale object");
        } catch (ClassCastException expected) {
            // expected path – test passes
        }
    }
}
