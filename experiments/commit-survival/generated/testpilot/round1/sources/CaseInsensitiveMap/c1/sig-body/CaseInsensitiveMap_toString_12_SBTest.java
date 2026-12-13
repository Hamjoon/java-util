package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveMap#toString()} implementation.
 */
public class CaseInsensitiveMap_toString_12_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a case‑insensitive map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("FirstKey", 10);
        map.put("secondkey", 20);
        map.put("THIRDKEY", 30);

        // Act: obtain the string representation
        String result = map.toString();

        // Assert: the string should contain each entry exactly once, preserving the original key casing
        assertNotNull("toString() must not return null", result);
        assertThat("Result should contain the first entry with original case",
                result, Matchers.containsString("FirstKey=10"));
        assertThat("Result should contain the second entry with original case",
                result, Matchers.containsString("secondkey=20"));
        assertThat("Result should contain the third entry with original case",
                result, Matchers.containsString("THIRDKEY=30"));

        // Additionally, ensure that the map treats keys case‑insensitively for look‑up
        assertEquals("Lookup should be case‑insensitive for 'firstkey'", Integer.valueOf(10), map.get("firstkey"));
        assertEquals("Lookup should be case‑insensitive for 'SECONDKEY'", Integer.valueOf(20), map.get("SECONDKEY"));
        assertEquals("Lookup should be case‑insensitive for 'thirdkey'", Integer.valueOf(30), map.get("thirdkey"));
    }
}
