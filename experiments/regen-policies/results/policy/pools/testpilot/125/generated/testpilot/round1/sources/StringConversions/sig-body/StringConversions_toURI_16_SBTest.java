package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URI;

/**
 * Tests for {@link StringConversions#toURI(Object, Converter)}.
 */
public class StringConversions_toURI_16_SBTest {

    @Test
    public void testToURI() {
        // null input should return null
        assertNull("Null input should produce null URI", StringConversions.toURI(null, null));

        // empty string should return null
        assertNull("Empty string should produce null URI", StringConversions.toURI("", null));

        // valid URI string should be converted correctly
        String uriString = "http://example.com/test?param=value";
        URI result = StringConversions.toURI(uriString, null);
        assertNotNull("Valid URI string should not return null", result);
        assertEquals("URI string should be preserved", uriString, result.toString());

        // non‑String input should cause a ClassCastException
        try {
            StringConversions.toURI(12345, null);
            fail("Expected ClassCastException when passing a non‑String object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
