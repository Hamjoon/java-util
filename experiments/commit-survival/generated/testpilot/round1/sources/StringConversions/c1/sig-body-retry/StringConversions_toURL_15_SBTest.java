package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toURL(Object, Converter)}.
 */
public class StringConversions_toURL_15_SBTest {

    @Test
    public void testToURL() {
        // -----------------------------------------------------------------
        // 1. Empty or null input should return null
        // -----------------------------------------------------------------
        assertNull("Empty string should convert to null", StringConversions.toURL("", null));
        assertNull("Null input should convert to null", StringConversions.toURL(null, null));

        // -----------------------------------------------------------------
        // 2. Valid URL string should be converted correctly
        // -----------------------------------------------------------------
        String valid = "http://example.com/path?query=1#fragment";
        URL result = StringConversions.toURL(valid, null);
        assertNotNull("Valid URL string must not return null", result);
        assertEquals("Converted URL should match the original string", valid, result.toString());

        // -----------------------------------------------------------------
        // 3. Invalid URL string should throw IllegalArgumentException
        // -----------------------------------------------------------------
        String invalid = "ht!tp://bad url";
        try {
            StringConversions.toURL(invalid, null);
            fail("Expected IllegalArgumentException for malformed URL string");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the original string
            assertThat(e.getMessage(), Matchers.containsString("Cannot convert String '" + invalid + "'"));
        }

        // -----------------------------------------------------------------
        // 4. Ensure the Converter argument is not used (pass a mock)
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        URL fromMock = StringConversions.toURL(valid, mockConverter);
        assertEquals("URL conversion should be independent of the Converter argument", valid, fromMock.toString());
        // No interaction expected with the mock
        Mockito.verifyNoInteractions(mockConverter);
    }
}
