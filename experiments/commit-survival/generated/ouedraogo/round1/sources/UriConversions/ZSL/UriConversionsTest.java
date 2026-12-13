package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class UriConversionsTest {

    /** Helper method to create a harmless Converter instance – the Converter is not used by the
     *  methods under test, but the signature requires it. */
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapProducesCorrectEntry() throws Exception {
        URI uri = new URI("http://example.com/path?query=123");
        Map<String, Object> result = UriConversions.toMap(uri, dummyConverter());

        // Verify the map implementation is a CompactLinkedMap (optional, but useful)
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // The map must contain exactly one entry: the URI string under the proper key
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the URI_KEY", result.containsKey(MapConversions.URI_KEY));
        assertEquals("Stored URI string should match the original URI",
                uri.toString(),
                result.get(MapConversions.URI_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullThrowsNPE() {
        // Casting null to URI yields null; subsequent call to toString() triggers NPE
        UriConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidTypeThrowsClassCastException() {
        // Pass an object that is not a URI – the cast inside toMap should fail
        UriConversions.toMap("not a uri", dummyConverter());
    }

    @Test
    public void testToURLValidConversion() throws Exception {
        URI uri = new URI("https://www.example.org/index.html");
        URL url = UriConversions.toURL(uri, dummyConverter());

        assertNotNull("Resulting URL should not be null", url);
        assertEquals("URL string should match the original URI", uri.toURL(), url);
    }

    @Test
    public void testToURLInvalidUriThrowsIllegalArgumentException() throws Exception {
        // A URI with a scheme that cannot be converted to a hierarchical URL (e.g., mailto)
        URI uri = new URI("mailto:someone@example.com");
        try {
            UriConversions.toURL(uri, dummyConverter());
            fail("Expected IllegalArgumentException to be thrown for non‑hierarchical URI");
        } catch (IllegalArgumentException e) {
            // Verify the cause is a MalformedURLException (or any Exception from URI.toURL)
            assertNotNull("Cause should be present", e.getCause());
            assertTrue("Cause should be an instance of Exception",
                    e.getCause() instanceof Exception);
        }
    }

    @Test
    public void testToURLNullThrowsIllegalArgumentException() {
        try {
            UriConversions.toURL(null, dummyConverter());
            fail("Expected IllegalArgumentException when converting null URI");
        } catch (IllegalArgumentException e) {
            // The underlying cause should be a NullPointerException
            assertNotNull("Cause should be present", e.getCause());
            assertTrue(e.getCause() instanceof NullPointerException);
        }
    }
}
