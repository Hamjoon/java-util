package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URI_KEY;
import static org.junit.Assert.*;

public class UriConversionsTest {

    // Helper to obtain a dummy Converter (the methods under test do not use it)
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * Tests for UriConversions.toMap(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testToMap_BasicFunctionality() {
        URI uri = URI.create("http://example.com/path?query=123");
        Map<String, Object> result = UriConversions.toMap(uri, dummyConverter());

        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should contain the URI_KEY", result.containsKey(URI_KEY));
        assertEquals("Map value should be the string representation of the URI",
                uri.toString(), result.get(URI_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullUriThrowsNPE() {
        // Casting null to URI is allowed, but calling toString() on it will NPE
        UriConversions.toMap(null, dummyConverter());
    }

    @Test
    public void testToMap_DoesNotModifyOriginalUri() {
        URI uri = URI.create("https://cedarsoftware.com");
        Map<String, Object> result = UriConversions.toMap(uri, dummyConverter());

        // Ensure the original URI instance is unchanged
        assertEquals("Original URI should remain unchanged", "https://cedarsoftware.com", uri.toString());
        assertEquals("Map entry must match original URI string", uri.toString(), result.get(URI_KEY));
    }

    /* ----------------------------------------------------------------------
     * Tests for UriConversions.toURL(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testToURL_BasicFunctionality() throws Exception {
        URI uri = URI.create("http://example.com/resource");
        URL url = UriConversions.toURL(uri, dummyConverter());

        assertNotNull("Converted URL should not be null", url);
        assertEquals("URL string should match the original URI string",
                uri.toURL().toString(), url.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_UnsupportedSchemeThrowsIllegalArgumentException() {
        // mailto scheme cannot be converted to a URL and will cause MalformedURLException
        URI uri = URI.create("mailto:someone@example.com");
        UriConversions.toURL(uri, dummyConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_RelativeUriThrowsIllegalArgumentException() {
        // Relative URIs (no scheme) cannot be turned into a URL
        URI uri = URI.create("/relative/path");
        UriConversions.toURL(uri, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToURL_NullUriThrowsNPE() {
        // Null URI leads to NPE when attempting to call toURL()
        UriConversions.toURL(null, dummyConverter());
    }

    @Test
    public void testToURL_ExceptionMessageContainsOriginalUri() {
        URI uri = URI.create("mailto:invalid@example.com");
        try {
            UriConversions.toURL(uri, dummyConverter());
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the original URI",
                    e.getMessage().contains(uri.toString()));
            assertNotNull("Cause should be present", e.getCause());
            assertTrue("Cause should be a MalformedURLException",
                    e.getCause() instanceof java.net.MalformedURLException);
        }
    }
}
