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

public class UriConversionsTest {

    /**
     * Helper to create a minimal {@link Converter} instance.
     */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that {@code UriConversions.toMap()} creates a map containing a single entry
     * with the key defined by {@link MapConversions#URI_KEY} and the string representation
     * of the supplied {@link URI}.
     */
    @Test
    public void testToMapProducesCorrectEntry() throws Exception {
        Converter converter = newConverter();
        URI uri = new URI("http://example.com/path?query=hello%20world");

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) UriConversions.toMap(uri, converter);

        // The map must contain exactly one entry.
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key must be the constant from MapConversions.
        assertTrue("Map must contain the expected key",
                result.containsKey(MapConversions.URI_KEY));

        // The value must be the URI's string representation.
        assertEquals("Value must be the URI's toString()", uri.toString(),
                result.get(MapConversions.URI_KEY));
    }

    /**
     * Ensure that the map returned by {@code toMap} is mutable and that modifications
     * do not affect the original {@link URI}.
     */
    @Test
    public void testToMapIsMutableAndIndependent() throws Exception {
        Converter converter = newConverter();
        URI uri = new URI("https://cedarsoft.com/");

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) UriConversions.toMap(uri, converter);

        // Mutate the map.
        map.put("extra", 42);

        // Verify mutation succeeded.
        assertEquals("Map should now contain two entries", 2, map.size());
        assertEquals("Extra entry should be present", 42, map.get("extra"));

        // Original URI must remain unchanged.
        assertEquals("Original URI must stay the same", "https://cedarsoft.com/", uri.toString());
    }

    /**
     * Normal conversion: a hierarchical HTTP URI should be converted to a {@link URL}
     * without throwing an exception.
     */
    @Test
    public void testToURLSuccessfulConversion() throws Exception {
        Converter converter = newConverter();
        URI uri = new URI("http://www.example.org/resource?id=123");

        URL url = UriConversions.toURL(uri, converter);

        assertNotNull("Resulting URL must not be null", url);
        assertEquals("Protocol must be http", "http", url.getProtocol());
        assertEquals("Host must match", "www.example.org", url.getHost());
        assertEquals("Path must match", "/resource", url.getPath());
        assertEquals("Query must match", "id=123", url.getQuery());
    }

    /**
     * Conversion of a non‑hierarchical URI (e.g., mailto) should result in an
     * {@link IllegalArgumentException} wrapping the original {@link java.net.MalformedURLException}.
     */
    @Test
    public void testToURLFailsWithNonHierarchicalUri() throws Exception {
        Converter converter = newConverter();
        URI uri = new URI("mailto:user@example.com");

        try {
            UriConversions.toURL(uri, converter);
            fail("Expected IllegalArgumentException to be thrown for non‑hierarchical URI");
        } catch (IllegalArgumentException e) {
            // Verify that the message contains the expected text and the cause is a MalformedURLException.
            assertTrue("Exception message should mention conversion failure",
                    e.getMessage().contains("Unable to convert URI to URL"));
            assertTrue("Cause should be a MalformedURLException",
                    e.getCause() instanceof java.net.MalformedURLException);
        }
    }

    /**
     * Passing {@code null} as the source object should result in a {@link NullPointerException}
     * because the method casts the argument to {@link URI} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullArgumentThrowsNPE() {
        Converter converter = newConverter();
        UriConversions.toMap(null, converter);
    }

    /**
     * Passing {@code null} to {@code toURL} should also throw a {@link NullPointerException}
     * for the same reason.
     */
    @Test(expected = NullPointerException.class)
    public void testToURLNullArgumentThrowsNPE() {
        Converter converter = newConverter();
        UriConversions.toURL(null, converter);
    }
}
