package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class UriConversionsTest {

    // -----------------------------------------------------------------------
    // Helper – a dummy Converter (the methods under test do not use it)
    // -----------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // -----------------------------------------------------------------------
    // toMap – happy path
    // -----------------------------------------------------------------------
    @Test
    public void testToMap_HappyPath() throws Exception {
        URI uri = new URI("http://example.com/path?query=1#frag");
        Map<String, Object> result = UriConversions.toMap(uri, DUMMY_CONVERTER);

        assertNotNull("Result map must not be null", result);
        assertTrue("Result map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the URI_KEY",
                result.containsKey(MapConversions.URI_KEY));
        assertEquals("Stored value must be the URI string",
                uri.toString(),
                result.get(MapConversions.URI_KEY));
    }

    // -----------------------------------------------------------------------
    // toMap – null input
    // -----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        UriConversions.toMap(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // toMap – wrong type (ClassCastException)
    // -----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        UriConversions.toMap("not a URI", DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // toMap – URI with spaces (escaped automatically by URI)
    // -----------------------------------------------------------------------
    @Test
    public void testToMap_UriWithSpaces() throws Exception {
        // The URI constructor encodes spaces as %20
        URI uri = new URI("http://host/path with space");
        Map<String, Object> map = UriConversions.toMap(uri, DUMMY_CONVERTER);
        assertEquals(uri.toString(), map.get(MapConversions.URI_KEY));
    }

    // -----------------------------------------------------------------------
    // toURL – happy path
    // -----------------------------------------------------------------------
    @Test
    public void testToURL_HappyPath() throws Exception {
        URI uri = new URI("https://example.org:8080/dir/file.txt?param=val#section");
        URL url = UriConversions.toURL(uri, DUMMY_CONVERTER);
        assertEquals(uri.toURL(), url);
    }

    // -----------------------------------------------------------------------
    // toURL – null input
    // -----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToURL_NullInput() {
        UriConversions.toURL(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // toURL – wrong type (ClassCastException)
    // -----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToURL_WrongType() {
        UriConversions.toURL(12345, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // toURL – opaque URI that cannot be turned into a URL (should be wrapped)
    // -----------------------------------------------------------------------
    @Test
    public void testToURL_OpaqueUriThrowsIllegalArgumentException() throws Exception {
        URI opaque = new URI("mailto:john.doe@example.com");
        try {
            UriConversions.toURL(opaque, DUMMY_CONVERTER);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException ex) {
            // Verify that the cause is present (original exception from URI.toURL)
            assertNotNull("Cause must be present", ex.getCause());
        }
    }

    // -----------------------------------------------------------------------
    // toURL – hierarchical URI with query and fragment (ensures they survive)
    // -----------------------------------------------------------------------
    @Test
    public void testToURL_WithQueryAndFragment() throws Exception {
        URI uri = new URI("http://host:80/path?x=1&y=2#anchor");
        URL url = UriConversions.toURL(uri, DUMMY_CONVERTER);
        assertEquals("http", url.getProtocol());
        assertEquals("host", url.getHost());
        assertEquals(80, url.getPort());
        assertEquals("/path", url.getPath());
        assertEquals("x=1&y=2", url.getQuery());
        assertEquals("anchor", url.getRef());
    }
}
