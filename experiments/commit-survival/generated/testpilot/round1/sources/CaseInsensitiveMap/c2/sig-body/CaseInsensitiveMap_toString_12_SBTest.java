package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveMap_toString_12_SBTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        assertEquals("{}", map.toString());

        // Populate the map with mixed‑case keys
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");

        // The toString implementation delegates to the internal map,
        // which stores keys in lower case. Verify that the string
        // representation contains the expected lower‑cased keys and values.
        String result = map.toString();

        // Verify format
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Verify both entries are present with lower‑cased keys
        assertThat(result, Matchers.allOf(
                Matchers.containsString("keyone=value1"),
                Matchers.containsString("keytwo=value2")
        ));
    }
}
