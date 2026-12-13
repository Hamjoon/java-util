package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toLocale(Object, Converter)}.
 */
public class StringConversions_toLocale_32_STest {

    @Test
    public void testToLocale() {
        // Arrange – a mock Converter (the implementation does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull(StringConversions.toLocale(null, mockConverter));

        // 2. Empty string should return null
        assertNull(StringConversions.toLocale("", mockConverter));
        assertNull(StringConversions.toLocale("   ", mockConverter));

        // 3. Passing a Locale string should return an equal Locale instance
        Locale original = Locale.CANADA_FRENCH;               // "fr_CA"
        Locale resultLocale = StringConversions.toLocale(original.toString(), mockConverter);
        assertEquals("Locale parsed from its string representation should be equal to the original",
                     original, resultLocale);

        // 4. Simple language code
        Locale en = StringConversions.toLocale("en", mockConverter);
        assertThat(en.getLanguage(), is("en"));
        assertThat(en.getCountry(), is(""));
        assertThat(en.getVariant(), is(""));

        // 5. Language + country with underscore
        Locale enUs = StringConversions.toLocale("en_US", mockConverter);
        assertThat(enUs.getLanguage(), is("en"));
        assertThat(enUs.getCountry(), is("US"));
        assertThat(enUs.getVariant(), is(""));

        // 6. Language + country with hyphen (should be treated the same as underscore)
        Locale enGb = StringConversions.toLocale("en-GB", mockConverter);
        assertThat(enGb.getLanguage(), is("en"));
        assertThat(enGb.getCountry(), is("GB"));
        assertThat(enGb.getVariant(), is(""));

        // 7. Language + country + variant
        Locale enUsPosix = StringConversions.toLocale("en_US_POSIX", mockConverter);
        assertThat(enUsPosix.getLanguage(), is("en"));
        assertThat(enUsPosix.getCountry(), is("US"));
        assertThat(enUsPosix.getVariant(), is("POSIX"));

        // 8. Language + country + variant with hyphens
        Locale deDeEuro = StringConversions.toLocale("de-DE-euro", mockConverter);
        assertThat(deDeEuro.getLanguage(), is("de"));
        assertThat(deDeEuro.getCountry(), is("DE"));
        assertThat(deDeEuro.getVariant(), is("euro"));
    }
}
