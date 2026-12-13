package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UriConversionsTest {

    // ----------------------------------------------------------------------
    // List of methods (package‑private static) in UriConversions
    // ----------------------------------------------------------------------
    // 1. static Map toMap(Object from, Converter converter)
    // 2. static URL toURL(Object from, Converter converter)

    private Converter dummyConverter() {
        // The Converter is not used by UriConversions, but a non‑null instance is required.
        return new Converter(new ConverterOptions());
    }

    // ----------------------------------------------------------------------
    // Basic functional tests
    // ----------------------------------------------------------------------

    @Test
    public void testToMap_WithValidUri_ReturnsMapContainingUriString() throws Exception {
        URI uri = new URI("http://example.com/path?query=1");
        Map result = UriConversions.toMap(uri, dummyConverter());

        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be a Map", result instanceof Map);
        assertThat(result, hasKey(MapConversions.URI_KEY));
        assertEquals(uri.toString(), result.get(MapConversions.URI_KEY));
    }

    @Test
    public void testToURL_WithValidHttpUri_ReturnsCorrectURL() throws Exception {
        URI uri = new URI("http://example.com:8080/test");
        URL url = UriConversions.toURL(uri, dummyConverter());

        assertNotNull("URL must not be null", url);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());
        assertEquals(8080, url.getPort());
        assertEquals("/test", url.getPath());
    }

    // ----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput_ThrowsNullPointerException() {
        UriConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_NonUriInput_ThrowsClassCastException() {
        UriConversions.toMap("not a uri", dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToURL_NullInput_ThrowsNullPointerException() {
        UriConversions.toURL(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToURL_NonUriInput_ThrowsClassCastException() {
        UriConversions.toURL(12345, dummyConverter());
    }

    @Test
    public void testToURL_UriWithoutURLScheme_ThrowsIllegalArgumentException() throws Exception {
        // mailto scheme cannot be converted to a java.net.URL
        URI uri = new URI("mailto:user@example.com");
        try {
            UriConversions.toURL(uri, dummyConverter());
            fail("Expected IllegalArgumentException because the URI scheme cannot be converted to URL");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to convert URI to URL"));
            assertThat(e.getMessage(), containsString(uri.toString()));
            assertNotNull("Cause should be present", e.getCause());
            // The underlying cause is typically a MalformedURLException
            assertThat(e.getCause().getClass().getSimpleName(), anyOf(equalTo("MalformedURLException"), equalTo("IllegalArgumentException")));
        }
    }

    @Test
    public void testToURL_UriWithSpaces_ThrowsIllegalArgumentException() throws Exception {
        // Spaces are illegal in a URI and will cause toURL() to fail
        URI uri = new URI("http://example.com/space here");
        try {
            UriConversions.toURL(uri, dummyConverter());
            fail("Expected IllegalArgumentException because the URI contains illegal characters");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString(uri.toString()));
            assertNotNull(e.getCause());
        }
    }
}
