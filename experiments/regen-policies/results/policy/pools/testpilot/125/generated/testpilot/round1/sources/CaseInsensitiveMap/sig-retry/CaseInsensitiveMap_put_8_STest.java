package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CaseInsensitiveMap#put(Object, Object)}.
 */
public class CaseInsensitiveMap_put_8_STest {

    @Test
    public void testPut() {
        // Create a case‑insensitive map with String keys/values.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // First insertion with mixed case – should return null (no previous value).
        String previous = map.put("Key", "value1");
        assertNull("First put should return null because the key was not present", previous);
        assertEquals("Map should contain the inserted value", "value1", map.get("Key"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // Second insertion with a different case – should replace the previous entry.
        previous = map.put("key", "value2");
        assertEquals("Second put should return the previous value associated with the case‑insensitive key",
                     "value1", previous);
        assertEquals("Value should be updated to the new one", "value2", map.get("key"));
        assertEquals("Value should be retrievable with any case variation",
                     "value2", map.get("KEY"));
        assertEquals("Map size should remain 1 after overwriting the same logical key",
                     1, map.size());

        // Verify that containsKey works case‑insensitively.
        assertTrue("containsKey should be true for a different case", map.containsKey("kEy"));
        assertFalse("containsKey should be false for a completely different key", map.containsKey("other"));

        // Verify that the map's entry set reflects the single entry.
        assertThat("Entry set should contain exactly one entry",
                   map.entrySet(), Matchers.hasSize(1));
        // The map preserves the original key's case ("Key") after the first insertion,
        // even though subsequent puts may use a different case.
        assertThat("Entry set should contain the expected key (original case is retained)",
                   map.keySet(), Matchers.containsInAnyOrder("Key"));
    }
}
