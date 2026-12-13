package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.net.URLStreamHandler;
import java.util.Map;

import static org.junit.Assert.*;

public class UrlConversionsTest {

    /**
     * Verify that {@code toMap} returns a map that contains exactly one entry:
     * the {@code URL_KEY} mapped to the URL's {@code toString()} value.
     * The map should be an instance of {@link CompactMap} and preserve insertion order.
     */
    @Test
    public void testToMapProducesCorrectEntry() throws Exception {
        URL url = new URL("https://www.example.com/path?query=123#fragment");

        // The converter argument is not used by the implementation, so we can safely pass null.
        Map<String, Object> result = UrlConversions.toMap(url, null);

        // Verify the concrete type
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);

        // Verify size and content
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the URL_KEY", result.containsKey(MapConversions.URL_KEY));
        assertEquals("Stored URL string should match URL.toString()", url.toString(),
                result.get(MapConversions.URL_KEY));
    }

    /**
     * Normal conversion: a well‑formed {@link URL} should be converted to an equivalent {@link URI}.
     */
    @Test
    public void testToURINormalConversion() throws Exception {
        URL url = new URL("http://example.org:8080/some/path?param=value#section");

        URI uri = UrlConversions.toURI(url, null);

        // The URI produced by URL.toURI() must be equal to the one we get directly from the URL.
        assertEquals("URI should be equal to URL.toURI()", url.toURI(), uri);
    }

    /**
     * Force an exception inside {@code URL.toURI()} and verify that {@code toURI}
     * wraps it in an {@link IllegalArgumentException} with the expected message.
     */
    @Test
    public void testToURIExceptionWrapping() throws Exception {
        // Create a URL subclass that deliberately throws an exception from toURI()
        class ExplodingURL extends URL {
            ExplodingURL() throws Exception {
                super("http", "example.com", -1, "/path", new URLStreamHandler() {
                    // No special handling needed for this test
                });
            }

            @Override
            public URI toURI() {
                throw new RuntimeException("forced failure");
            }
        }

        URL explodingUrl = new ExplodingURL();

        try {
            UrlConversions.toURI(explodingUrl, null);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is the original RuntimeException
            assertNotNull("Cause should not be null", e.getCause());
            assertEquals("Cause message should match", "forced failure", e.getCause().getMessage());

            // Verify that the message mentions the input URL
            assertTrue("Exception message should contain the URL string",
                    e.getMessage().contains(explodingUrl.toString()));
        }
    }

    /**
     * Verify that passing {@code null} as the source object results in a
     * {@link NullPointerException} (the implementation casts without a check).
     */
    @Test(expected = NullPointerException.class)
    public void testToMapWithNullInput() {
        UrlConversions.toMap(null, null);
    }

    /**
     * Verify that passing {@code null} to {@code toURI} also results in a
     * {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToURIWithNullInput() {
        UrlConversions.toURI(null, null);
    }
}
