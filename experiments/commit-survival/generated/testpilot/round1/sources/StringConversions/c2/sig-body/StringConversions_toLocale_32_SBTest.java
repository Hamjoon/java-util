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
        // null input should yield null
        Locale loc = StringConversions.toLocale(null, null);
        assertNull(loc);

        // empty string should yield null
        loc = StringConversions.toLocale("", null);
        assertNull(loc);

        // valid language‑country tag
        loc = StringConversions.toLocale("en-US", null);
        assertNotNull(loc);
        assertEquals("en", loc.getLanguage());
        assertEquals("US", loc.getCountry());

        // valid language‑only tag, using a mocked Converter (which should be ignored)
        Converter mockConverter = Mockito.mock(Converter.class);
        loc = StringConversions.toLocale("fr", mockConverter);
        assertNotNull(loc);
        assertEquals("fr", loc.getLanguage());
        assertEquals("", loc.getCountry());

        // ensure the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
