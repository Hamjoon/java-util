package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URI_KEY;
import static org.junit.Assert.*;

public class UriConversionsTest {

    // A reusable Converter instance – the concrete behaviour of Converter is irrelevant for these tests.
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /* -----------------------------------------------------------------------
     *  Tests for UriConversions.toMap(Object, Converter)
     * ----------------------------------------------------------------------- */

    /** Basic conversion – a valid URI should be transformed into a map containing the URI string. */
    @Test
    public void testToMap_BasicConversion() throws Exception {
        URI uri = new URI("http://example.com/path?query=123");
        Map result = UriConversions.toMap(uri, CONVERTER);

        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map must contain the URI_KEY", result.containsKey(URI_KEY));
        assertEquals("Map value for URI_KEY must be the URI string",
                uri.toString(), result.get(URI_KEY));
        // The map returned is built via CompactMap.builder(), verify it implements Map
        assertTrue("Result must be an instance of Map", result instanceof Map);
    }

    /** Passing a null reference should result in a NullPointerException (cast succeeds, but .toString() fails). */
    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        UriConversions.toMap(null, CONVERTER);
    }

    /** Passing an object that is not a URI should cause a ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testToMap_InvalidType() {
        String notAUri = "just a string";
        UriConversions.toMap(notAUri, CONVERTER);
    }

    /* -----------------------------------------------------------------------
     *  Tests for UriConversions.toURL(Object, Converter)
     * ----------------------------------------------------------------------- */

    /** Basic conversion – a well‑formed HTTP URI should be converted to a matching URL. */
    @Test
    public void testToURL_BasicConversion() throws Exception {
        URI uri = new URI("https://www.example.org/resource");
        URL url = UriConversions.toURL(uri, CONVERTER);

        assertNotNull("URL result must not be null", url);
        assertEquals("Converted URL must match URI.toURL()", uri.toURL(), url);
    }

    /** Converting a URI with an unsupported scheme should wrap the underlying exception
     *  in an IllegalArgumentException. */
    @Test
    public void testToURL_UnsupportedScheme() throws Exception {
        URI mailtoUri = new URI("mailto:someone@example.com");

        try {
            UriConversions.toURL(mailtoUri, CONVERTER);
            fail("Expected IllegalArgumentException for unsupported URI scheme");
        } catch (IllegalArgumentException e) {
            assertNotNull("Cause must be present", e.getCause());
            // The cause is typically a java.net.MalformedURLException
            assertTrue("Cause should be a MalformedURLException",
                    e.getCause() instanceof java.net.MalformedURLException);
            assertTrue("Exception message must contain the original URI",
                    e.getMessage().contains(mailtoUri.toString()));
        }
    }

    /** Passing null to toURL should result in a NullPointerException (cast succeeds, but .toURL() fails). */
    @Test(expected = NullPointerException.class)
    public void testToURL_NullInput() {
        UriConversions.toURL(null, CONVERTER);
    }

    /** Passing an object that is not a URI should cause a ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testToURL_InvalidType() {
        Integer notAUri = 42;
        UriConversions.toURL(notAUri, CONVERTER);
    }
}
