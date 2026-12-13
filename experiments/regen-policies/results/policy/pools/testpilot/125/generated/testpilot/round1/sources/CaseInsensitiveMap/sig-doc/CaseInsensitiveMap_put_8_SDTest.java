package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CaseInsensitiveMap#put(Object, Object)}.
 */
public class CaseInsensitiveMap_put_8_SDTest {

    @Test
    public void testPut() {
        // Create a case‑insensitive map with String keys and Integer values.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // 1. First insertion – should return null (no previous value).
        Integer previous = map.put("Key", 1);
        assertNull("First put should return null", previous);
        assertEquals("Value should be retrievable with original case", Integer.valueOf(1), map.get("Key"));
        assertEquals("Value should be retrievable with different case", Integer.valueOf(1), map.get("key"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Insert with a different case – should replace the existing entry.
        previous = map.put("kEy", 2);
        assertEquals("Second put should return the previous value (1)", Integer.valueOf(1), previous);
        assertEquals("Updated value should be retrievable with original case", Integer.valueOf(2), map.get("Key"));
        assertEquals("Updated value should be retrievable with another case", Integer.valueOf(2), map.get("KEY"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());

        // 3. Insert a completely new key – should increase size.
        previous = map.put("AnotherKey", 3);
        assertNull("Putting a new distinct key should return null", previous);
        assertEquals("New key should be stored correctly", Integer.valueOf(3), map.get("anotherkey"));
        assertEquals("Map size should be 2 after adding a new key", 2, map.size());

        // 4. Verify that the internal key set reflects case‑insensitivity.
        assertThat("Key set should contain both logical keys", map.keySet(),
                Matchers.containsInAnyOrder("Key", "AnotherKey"));
    }
}
