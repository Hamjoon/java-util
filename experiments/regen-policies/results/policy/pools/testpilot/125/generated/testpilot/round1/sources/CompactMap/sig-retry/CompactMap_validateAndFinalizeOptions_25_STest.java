package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#validateAndFinalizeOptions(java.util.Map)}.
 */
public class CompactMap_validateAndFinalizeOptions_25_STest {

    @Test
    public void testValidateAndFinalizeOptions() {
        // ----- 1. Valid option should be accepted and retained -----
        Map<String, Object> validOptions = new HashMap<>();
        // The known option name is taken from CompactMap's documentation / source.
        // If the library changes, adjust the key accordingly.
        validOptions.put("caseInsensitiveKeys", Boolean.TRUE);

        // The method is expected not to throw. It may add default options, so we only
        // assert that the original entry is still present and unchanged.
        CompactMap.validateAndFinalizeOptions(validOptions);

        // The map may have been populated with additional default options, therefore
        // we only require that it contains at least the entry we supplied.
        assertThat("Valid options map should retain at least the supplied entry",
                validOptions.size(), Matchers.greaterThanOrEqualTo(1));
        assertTrue("Map should still contain the key 'caseInsensitiveKeys'",
                validOptions.containsKey("caseInsensitiveKeys"));
        assertEquals("Value for 'caseInsensitiveKeys' should remain unchanged",
                Boolean.TRUE, validOptions.get("caseInsensitiveKeys"));

        // ----- 2. Unknown option should cause an IllegalArgumentException -----
        Map<String, Object> invalidOptions = new HashMap<>();
        invalidOptions.put("unknownOption", "someValue");

        try {
            CompactMap.validateAndFinalizeOptions(invalidOptions);
            fail("Expected IllegalArgumentException for an unknown option key");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the offending key.
            assertThat(e.getMessage(), Matchers.containsString("unknownOption"));
        }
    }
}
