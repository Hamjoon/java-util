package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class UriConversionsTest {

    /** Helper to create a minimal Converter instance – the methods under test do not use it. */
    private static Converter createConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapReturnsCompactMapWithUriString() throws Exception {
        // Arrange
        URI uri = new URI("http://example.com/path?query=123");
        Converter converter = createConverter();

        // Act
        Map result = UriConversions.toMap(uri, converter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        // The implementation uses CompactMap.builder().insertionOrder()
        assertTrue("Resulting map should be an instance of CompactMap", result instanceof CompactMap);
        // It must contain exactly one entry
        assertEquals("Map should contain a single entry", 1, result.size());
        // The key must be the constant defined in MapConversions
        assertTrue("Map should contain the URI_KEY",
                result.containsKey(MapConversions.URI_KEY));
        // The stored value must be the exact string representation of the URI
        assertEquals("Stored URI string must match the original URI",
                uri.toString(),
                result.get(MapConversions.URI_KEY));
    }

    @Test
    public void testToMapHandlesEncodedCharacters() throws Exception {
        // URI with spaces (encoded as %20) and other special characters
        URI uri = new URI("http://example.com/a%20b%23c?x=1%262");
        Converter converter = createConverter();

        Map map = UriConversions.toMap(uri, converter);
        assertEquals(uri.toString(), map.get(MapConversions.URI_KEY));
    }

    @Test
    public void testToURLConvertsHierarchicalUriToUrl() throws Exception {
        // Arrange – a hierarchical URI that can be turned into a URL
        URI uri = new URI("https://www.google.com/search?q=cedar");
        Converter converter = createConverter();

        // Act
        URL url = UriConversions.toURL(uri, converter);

        // Assert
        assertNotNull("Converted URL must not be null", url);
        assertEquals("URL string must match the original URI string",
                uri.toURL().toString(),
                url.toString());
    }

    @Test
    public void testToURLThrowsIllegalArgumentExceptionForNonHierarchicalUri() throws Exception {
        // Arrange – a URI that is not hierarchical (e.g., mailto)
        URI uri = new URI("mailto:someone@example.com");
        Converter converter = createConverter();

        try {
            UriConversions.toURL(uri, converter);
            fail("Expected IllegalArgumentException to be thrown for non‑hierarchical URI");
        } catch (IllegalArgumentException ex) {
            // Verify that the message contains the original URI
            assertTrue("Exception message should contain the original URI",
                    ex.getMessage().contains(uri.toString()));
            // Verify the cause is a MalformedURLException (or any exception from URI.toURL())
            assertNotNull("Cause of IllegalArgumentException should not be null", ex.getCause());
        }
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullUriThrowsNullPointerException() {
        // Null is cast to URI, leading to a NPE when uri.toString() is called
        UriConversions.toMap(null, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToURLWithNullUriThrowsNullPointerException() {
        // Null is cast to URI, leading to a NPE when uri.toURL() is called
        UriConversions.toURL(null, createConverter());
    }
}
