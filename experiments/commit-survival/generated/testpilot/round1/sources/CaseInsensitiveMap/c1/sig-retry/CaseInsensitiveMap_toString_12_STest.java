package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_toString_12_STest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertEquals("{}", map.toString());

        // Add a couple of entries with distinct keys
        map.put("One", 1);
        map.put("Two", 2);
        String s = map.toString();

        // Basic format checks
        assertThat(s, Matchers.startsWith("{"));
        assertThat(s, Matchers.endsWith("}"));
        // Both entries must be present
        assertThat(s, Matchers.containsString("One=1"));
        assertThat(s, Matchers.containsString("Two=2"));
        // No stray nulls
        assertThat(s, Matchers.not(Matchers.containsString("null")));

        // Insert a key that differs only by case – it should replace the existing entry
        map.put("ONE", 10);
        assertEquals(2, map.size()); // still only two distinct keys

        String s2 = map.toString();
        // The old value (1) must be gone and the new value (10) must appear
        assertThat(s2, Matchers.not(Matchers.containsString("One=1")));
        assertThat(s2, Matchers.containsString("One=10"));
        // The other entry must remain unchanged
        assertThat(s2, Matchers.containsString("Two=2"));
    }
}
