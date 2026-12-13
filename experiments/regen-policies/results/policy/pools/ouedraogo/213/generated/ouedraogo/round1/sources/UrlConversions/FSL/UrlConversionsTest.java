package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URL_KEY;
import static org.junit.Assert.*;

public class UrlConversionsTest {

    /** Helper method to create a simple {@link Converter} instance required by the API. */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapReturnsCorrectKeyAndValue() throws MalformedURLException {
        Converter converter = createConverter();
        URL url = new URL("http://example.com/path?query=1");
        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // The map must contain exactly one entry.
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key must be the constant defined in MapConversions.
        assertTrue("Map must contain URL_KEY", result.containsKey(URL_KEY));

        // The stored value must be the URL's string representation.
        assertEquals("Stored value must match URL.toString()", url.toString(), result.get(URL_KEY));
    }

    @Test
    public void testToMapProducesIndependentInstances() throws MalformedURLException {
        Converter converter = createConverter();
        URL url1 = new URL("http://example.com/one");
        URL url2 = new URL("http://example.com/two");

        Map<String, Object> map1 = UrlConversions.toMap(url1, converter);
        Map<String, Object> map2 = UrlConversions.toMap(url2, converter);

        // Ensure the two maps are independent objects.
        assertNotSame("Each call should return a new map instance", map1, map2);
        assertEquals("First map should contain first URL", url1.toString(), map1.get(URL_KEY));
        assertEquals("Second map should contain second URL", url2.toString(), map2.get(URL_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullThrowsNPE() {
        Converter converter = createConverter();
        // The implementation casts the argument to URL without a null‑check,
        // so a NullPointerException is expected.
        UrlConversions.toMap(null, converter);
    }

    @Test
    public void testToURISuccessfulConversion() throws Exception {
        Converter converter = createConverter();
        URL url = new URL("https://example.org:8080/some/path?param=value#section");
        URI uri = UrlConversions.toURI(url, converter);

        // The resulting URI must be equal to URL.toURI().
        assertEquals("URI should be equal to URL.toURI()", url.toURI(), uri);
    }

    @Test
    public void testToURIWrapsURISyntaxExceptionInIllegalArgumentException() throws Exception {
        Converter converter = createConverter();

        // Create a URL subclass that deliberately throws URISyntaxException from toURI().
        class BadURL extends URL {
            BadURL() throws MalformedURLException {
                super("http://example.com");
            }

            @Override
            public URI toURI() throws URISyntaxException {
                throw new URISyntaxException("bad", "forced failure");
            }
        }

        URL badUrl = new BadURL();

        try {
            UrlConversions.toURI(badUrl, converter);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is the original URISyntaxException.
            assertTrue("Cause should be URISyntaxException", e.getCause() instanceof URISyntaxException);
            assertEquals("Exception message should contain the original URL string",
                    "Unable to convert URL to URI, input URL: " + badUrl,
                    e.getMessage());
        }
    }

    @Test(expected = NullPointerException.class)
    public void testToURIWithNullThrowsNPE() {
        Converter converter = createConverter();
        // The implementation casts the argument to URL; a null argument leads to NPE.
        UrlConversions.toURI(null, converter);
    }
}
