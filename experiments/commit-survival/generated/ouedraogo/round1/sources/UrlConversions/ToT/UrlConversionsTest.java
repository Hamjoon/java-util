package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URL_KEY;
import static org.junit.Assert.*;

public class UrlConversionsTest {

    // Helper to create a minimal Converter – the methods under test do not use it.
    private static Converter dummyConverter() {
        // Converter requires a ConverterOptions instance; we assume a public no‑arg constructor exists.
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that {@code toMap} creates a map containing a single entry whose key is
     * {@link MapConversions#URL_KEY} and whose value is the string representation of the URL.
     */
    @Test
    public void testToMapTypical() throws Exception {
        URL url = new URL("http://www.example.com/path?query=123");
        Map<String, Object> result = UrlConversions.toMap(url, dummyConverter());

        // The returned map must be a CompactLinkedMap (or at least a Map implementation we can inspect)
        assertTrue("Result should be an instance of CompactLinkedMap", result instanceof CompactLinkedMap);

        // It must contain exactly one entry
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key must be the constant URL_KEY and the value the URL's toString()
        assertTrue("Map must contain the URL_KEY", result.containsKey(URL_KEY));
        assertEquals("Map value must be URL string", url.toString(), result.get(URL_KEY));
    }

    /**
     * Ensure that {@code toMap} throws a {@link ClassCastException} when the supplied object
     * is not a {@link URL}.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapWithWrongType() {
        String notAUrl = "http://www.example.com";
        UrlConversions.toMap(notAUrl, dummyConverter());
    }

    /**
     * Verify that {@code toMap} throws a {@link NullPointerException} when the input is {@code null}.
     * The method casts the argument to {@code URL} and then dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapWithNull() {
        UrlConversions.toMap(null, dummyConverter());
    }

    /**
     * Normal conversion of a well‑formed {@link URL} to a {@link URI}.
     */
    @Test
    public void testToURITypical() throws Exception {
        URL url = new URL("https://example.org:8080/some/path?param=value#fragment");
        URI uri = UrlConversions.toURI(url, dummyConverter());

        // URL#toURI should produce an equivalent URI (the textual representation may be encoded)
        assertEquals("URI should match URL.toURI()", url.toURI(), uri);
    }

    /**
     * {@code toURI} should wrap any exception thrown by {@link URL#toURI()} into an
     * {@link IllegalArgumentException} and preserve the original exception as the cause.
     */
    @Test
    public void testToURIWithIllegalUrl() throws Exception {
        // URL containing an illegal space character – URL#toURI() will throw URISyntaxException
        URL badUrl = new URL("http://example.com/illegal space");

        try {
            UrlConversions.toURI(badUrl, dummyConverter());
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException ex) {
            // Verify the cause is a URISyntaxException (or any Exception from URL#toURI)
            assertNotNull("Cause must not be null", ex.getCause());
            assertTrue("Cause should be an instance of Exception", ex.getCause() instanceof Exception);
            // Message must contain the original URL
            assertTrue("Message must contain the original URL",
                    ex.getMessage().contains(badUrl.toString()));
        }
    }

    /**
     * Verify that {@code toURI} throws {@link ClassCastException} when the supplied object
     * is not a {@link URL}.
     */
    @Test(expected = ClassCastException.class)
    public void testToURIWithWrongType() {
        Integer notAUrl = 42;
        UrlConversions.toURI(notAUrl, dummyConverter());
    }

    /**
     * Verify that {@code toURI} throws {@link NullPointerException} when the input is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testToURINull() {
        UrlConversions.toURI(null, dummyConverter());
    }
}
