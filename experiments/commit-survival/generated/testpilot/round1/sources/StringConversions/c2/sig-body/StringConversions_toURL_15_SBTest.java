package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.net.URL;

public class StringConversions_toURL_15_SBTest {

    @Test
    public void testToURL() {
        // Arrange – a mock Converter (the implementation is irrelevant for this static method)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Empty or null string should return null
        assertNull("Empty string should convert to null URL", StringConversions.toURL("", converter));
        assertNull("Null string should convert to null URL", StringConversions.toURL(null, converter));

        // 2. Valid URL string should be converted correctly
        String validUrl = "http://www.example.com/test?param=1";
        URL result = StringConversions.toURL(validUrl, converter);
        assertNotNull("Valid URL string should not return null", result);
        assertEquals("Converted URL should match the original string", validUrl, result.toString());

        // 3. Invalid URL string should throw IllegalArgumentException
        String invalidUrl = "not a url";
        try {
            StringConversions.toURL(invalidUrl, converter);
            fail("Expected IllegalArgumentException for an invalid URL string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot convert String"));
        }
    }
}
