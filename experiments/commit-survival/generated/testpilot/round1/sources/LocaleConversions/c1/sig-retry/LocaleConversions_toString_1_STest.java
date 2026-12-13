package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Locale;

public class LocaleConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Locale with language, country, and variant
        Locale localeFull = new Locale("en", "US", "POSIX");
        String resultFull = LocaleConversions.toString(localeFull, Mockito.mock(Converter.class));
        // LocaleConversions uses hyphens (language‑country‑variant) as per RFC‑5646
        assertEquals("en-US-POSIX", resultFull);

        // Locale with language and country only
        Locale localeCountry = new Locale("de", "DE");
        String resultCountry = LocaleConversions.toString(localeCountry, Mockito.mock(Converter.class));
        assertEquals("de-DE", resultCountry);

        // Locale with language only
        Locale localeLang = new Locale("fr");
        String resultLang = LocaleConversions.toString(localeLang, Mockito.mock(Converter.class));
        assertEquals("fr", resultLang);

        // Non‑Locale object should be delegated to the provided Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(123, String.class)).thenReturn("converted");
        String resultOther = LocaleConversions.toString(123, mockConverter);
        assertEquals("converted", resultOther);
        Mockito.verify(mockConverter).convert(123, String.class);
    }
}
