package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

public class StringConversions_toURL_15_SBTest {

    @Test
    public void testToURL() {
        // 1. Empty or null‑ish string should yield null
        assertNull("Empty string must return null", StringConversions.toURL("", null));
        assertNull("String with only whitespace must return null", StringConversions.toURL("   ", null));

        // 2. Valid URL string should be converted correctly
        String valid = "http://example.com/path?query=123#frag";
        URL result = StringConversions.toURL(valid, null);
        assertNotNull("Valid URL string must not return null", result);
        assertEquals("Converted URL must match the original string", valid, result.toString());

        // 3. Invalid URL string must cause IllegalArgumentException
        String invalid = "not a valid url";
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> StringConversions.toURL(invalid, null));
        assertThat("Exception message should mention conversion failure",
                thrown.getMessage(), Matchers.containsString("Cannot convert String"));
    }
}
