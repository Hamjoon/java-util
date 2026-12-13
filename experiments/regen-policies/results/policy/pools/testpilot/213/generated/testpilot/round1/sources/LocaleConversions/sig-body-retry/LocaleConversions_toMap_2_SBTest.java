package com.cedarsoftware.util.convert;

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

        // Assert: result map should contain exactly one entry with the expected value.
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Resulting map should contain exactly one entry", 1, result.size());

        // Retrieve the sole key from the map (the exact constant name is not part of the public API).
        Object key = result.keySet().iterator().next();
        assertTrue("The map key should be a String", key instanceof String);
        assertEquals("Value associated with the map key should be the string returned by the mock converter",
                     "mocked-locale-string", result.get(key));
    }
}
