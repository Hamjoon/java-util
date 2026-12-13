package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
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
        // Normal conversion: a URI should be turned into a map with a single entry.
        URI uri = URI.create("http://example.com/path?query=1");
        // The Converter argument is not used by the method, so we can pass null.
        Map<String, Object> result = UriConversions.toMap(uri, null);

        // Verify that the map contains exactly one entry.
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key used by UriConversions is defined as URI_KEY; if it is public we can use it,
        // otherwise we fall back to the expected literal "uri".
        String expectedKey;
        try {
            expectedKey = (String) UriConversions.class.getField("URI_KEY").get(null);
        } catch (Exception e) {
            // If the field is not accessible, assume the default key name.
            expectedKey = "uri";
        }

        // Verify the key and value.
        assertTrue("Result map should contain the expected key", result.containsKey(expectedKey));
        assertEquals("Value should be the string representation of the URI",
                uri.toString(), result.get(expectedKey));

        // Error case: passing a non‑URI object should result in a ClassCastException.
        try {
            UriConversions.toMap("not a uri", null);
            fail("Expected ClassCastException when passing a non‑URI object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes.
        }
    }
}
