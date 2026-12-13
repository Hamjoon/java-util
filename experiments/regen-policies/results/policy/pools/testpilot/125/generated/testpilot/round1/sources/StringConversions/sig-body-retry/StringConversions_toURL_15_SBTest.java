package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

public class StringConversions_toURL_15_SBTest {

    @Test
    public void testToURL() {
        // Converter is not used by the implementation, so we can pass null.
        Converter converter = null;

        // 1. Null input should return null.
        assertNull("Null input should produce null URL", StringConversions.toURL(null, converter));

        // 2. Empty string should return null.
        assertNull("Empty string should produce null URL", StringConversions.toURL("", converter));
        assertNull("String with only whitespace should produce null URL", StringConversions.toURL("   ", converter));

        // 3. Valid URL string should be converted correctly.
        String valid = "http://example.com/path?query=1#frag";
        URL url = StringConversions.toURL(valid, converter);
        assertNotNull("Valid URL string should not return null", url);
        assertThat(url.toString(), Matchers.equalTo(valid));

        // 4. Malformed URL string should throw IllegalArgumentException.
        String bad = "not a valid url";
        try {
            StringConversions.toURL(bad, converter);
            fail("Expected IllegalArgumentException for malformed URL string");
        } catch (IllegalArgumentException e) {
            // Verify the message contains the original string.
            assertThat(e.getMessage(), Matchers.containsString(bad));
        }
    }
}
