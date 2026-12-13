package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SUTest {

    @Test
    public void testRemove() {
        // Arrange: create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("ThReE", 3);

        // Act & Assert: remove using a different case than the original key
        Integer removedValue = map.remove("one"); // lower‑case version of "One"
        assertEquals("remove should return the previous value associated with the key", Integer.valueOf(1), removedValue);
        assertFalse("map should no longer contain the key after removal (original case)", map.containsKey("One"));
        assertFalse("map should no longer contain the key after removal (different case)", map.containsKey("ONE"));
        assertEquals("map size should decrease by one", 2, map.size());

        // Remove another entry using mixed case
        removedValue = map.remove("two"); // lower‑case version of "TWO"
        assertEquals(Integer.valueOf(2), removedValue);
        assertFalse(map.containsKey("TWO"));
        assertEquals(1, map.size());

        // Attempt to remove a key that does not exist
        removedValue = map.remove("nonexistent");
        assertNull("remove should return null when the key is not present", removedValue);
        assertEquals("size should remain unchanged after attempting to remove a missing key", 1, map.size());

        // Verify the remaining entry is still accessible regardless of case
        assertTrue(map.containsKey("THREE"));
        assertEquals(Integer.valueOf(3), map.get("three"));
    }
}
