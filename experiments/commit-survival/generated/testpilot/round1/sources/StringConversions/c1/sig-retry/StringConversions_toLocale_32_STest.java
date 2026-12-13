package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Locale;

import static org.junit.Assert.*;

public class StringConversions_toLocale_32_STest {

    @Test
    public void testToLocale() {
        // Create a mock Converter that simply returns the object's toString() when asked for a String.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? null : arg.toString();
               });

        // 1. Null input should return null.
        assertNull(StringConversions.toLocale(null, mockConverter));

        // 2. Passing a Locale should return an equal Locale instance (the method creates a new Locale from the string).
        Locale original = Locale.CANADA_FRENCH;
        Locale fromLocale = StringConversions.toLocale(original, mockConverter);
        assertEquals(original, fromLocale);   // use equals, not same instance

        // 3. Simple language code.
        Locale langOnly = StringConversions.toLocale("en", mockConverter);
        assertEquals(new Locale("en"), langOnly);

        // 4. Language and country separated by underscore.
        Locale langCountryUnderscore = StringConversions.toLocale("en_US", mockConverter);
        assertEquals(new Locale("en", "US"), langCountryUnderscore);

        // 5. Language and country separated by hyphen.
        Locale langCountryHyphen = StringConversions.toLocale("en-GB", mockConverter);
        assertEquals(new Locale("en", "GB"), langCountryHyphen);

        // 6. Language, country, and variant.
        Locale fullLocale = StringConversions.toLocale("en_US_POSIX", mockConverter);
        assertEquals(new Locale("en", "US", "POSIX"), fullLocale);

        // 7. Non‑String input: the mock Converter will turn the Integer 123 into the String "en".
        Mockito.when(mockConverter.convert(123, String.class)).thenReturn("en");
        Locale fromInt = StringConversions.toLocale(123, mockConverter);
        assertEquals(new Locale("en"), fromInt);
    }
}
