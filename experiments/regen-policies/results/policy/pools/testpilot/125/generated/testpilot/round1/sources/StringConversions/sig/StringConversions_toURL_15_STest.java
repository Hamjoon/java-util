package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.URL;

/**
 * Tests for {@link StringConversions#toURL(Object, Converter)}.
 */
public class StringConversions_toURL_15_STest {

    @Test
    public void testToURL() throws Exception {
        // 1. Null input should return null (no conversion attempted)
        assertNull("Null source should produce null", StringConversions.toURL(null, null));

        // 2. A well‑formed String should be converted to a URL
        URL fromString = StringConversions.toURL("http://example.com", null);
        assertEquals("String should be converted to matching URL",
                new URL("http://example.com"), fromString);

        // 3. An existing URL should be returned unchanged (same instance)
        URL original = new URL("http://example.org");
        URL fromUrl = StringConversions.toURL(original, null);
        assertSame("Existing URL should be returned unchanged", original, fromUrl);

        // 4. An invalid String should cause an IllegalArgumentException
        try {
            StringConversions.toURL("not a valid url", null);
            fail("Expected IllegalArgumentException for malformed URL string");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }

        // 5. When a non‑String, non‑URL object is supplied, the provided Converter must be used
        class Dummy {}
        Dummy dummy = new Dummy();

        Converter mockConverter = Mockito.mock(Converter.class);
        URL expected = new URL("http://converted.com");
        Mockito.when(mockConverter.convert(dummy, URL.class)).thenReturn(expected);

        URL fromConverter = StringConversions.toURL(dummy, mockConverter);
        assertSame("Converter's result should be returned directly", expected, fromConverter);
    }
}
