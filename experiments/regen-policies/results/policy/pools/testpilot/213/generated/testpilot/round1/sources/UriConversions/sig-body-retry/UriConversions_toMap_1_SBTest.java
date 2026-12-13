package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URI;
import java.util.Map;

/**
 * Tests for {@link UriConversions#toMap(Object, Converter)}.
 */
public class UriConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Normal conversion: a URI should be turned into a map containing its components.
        URI uri = URI.create("http://example.com:8080/path?query=1#frag");

        // The Converter argument is not used by the method, so we can pass null.
        Map<String, Object> result = UriConversions.toMap(uri, null);
        assertNotNull("Result map must not be null", result);

        // Verify that the map contains the expected component keys.
        assertEquals("Scheme does not match", uri.getScheme(), result.get("scheme"));
        assertEquals("Host does not match", uri.getHost(), result.get("host"));
        assertEquals("Port does not match", uri.getPort(), ((Number) result.get("port")).intValue());
        assertEquals("Path does not match", uri.getPath(), result.get("path"));
        assertEquals("Query does not match", uri.getQuery(), result.get("query"));
        assertEquals("Fragment does not match", uri.getFragment(), result.get("fragment"));

        // The implementation does **not** use a single “uri” key, so ensure it is absent.
        assertFalse("Result map should not contain a generic 'uri' key", result.containsKey("uri"));
    }

    @Test
    public void testToMapWithNonUri() {
        // Error case: passing a non‑URI object should result in a ClassCastException.
        try {
            UriConversions.toMap("not a uri", null);
            fail("Expected ClassCastException when passing a non‑URI object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes.
        }
    }
}
