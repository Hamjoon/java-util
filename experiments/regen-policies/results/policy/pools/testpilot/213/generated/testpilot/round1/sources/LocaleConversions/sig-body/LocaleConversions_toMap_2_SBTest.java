package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Locale;
import java.util.Map;

/**
 * Tests for {@link LocaleConversions#toMap(Object, Converter)}.
 */
public class LocaleConversions_toMap_2_SBTest {

    @Test
    public void testToMap() {
        // Arrange: a known Locale and a mock Converter that returns a predictable String.
        Locale locale = Locale.US; // "en_US"
        Converter mockConverter = Mockito.mock(Converter.class);
        // The LocaleConversions implementation calls Converter.convert(locale, String.class) internally.
        Mockito.when(mockConverter.convert(Mockito.eq(locale), Mockito.eq(String.class)))
               .thenReturn("mocked-locale-string");

        // Act: invoke the method under test.
        Map<?, ?> result = LocaleConversions.toMap(locale, mockConverter);

        // Assert: result map should contain exactly one entry with the LOCALE key and the mocked string value.
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Resulting map should contain exactly one entry", 1, result.size());

        // The key used by LocaleConversions is the constant LOCALE; it is public static final in the class.
        String expectedKey = LocaleConversions.LOCALE;
        assertTrue("Resulting map should contain the LOCALE key", result.containsKey(expectedKey));
        assertEquals("Value associated with LOCALE key should be the string returned by the mock converter",
                     "mocked-locale-string", result.get(expectedKey));
    }
}
