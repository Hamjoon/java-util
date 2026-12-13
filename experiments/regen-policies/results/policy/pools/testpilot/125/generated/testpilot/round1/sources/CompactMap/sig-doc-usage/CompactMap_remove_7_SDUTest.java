package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_7_SDUTest {

    @Test
    public void testRemove() {
        // Arrange: create a map with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Pre‑condition: map should contain three entries", 3, map.size());

        // Act & Assert: remove an existing key
        Integer removedValue = map.remove("two");
        assertEquals("remove should return the previous value associated with the key", Integer.valueOf(2), removedValue);
        assertFalse("Key \"two\" should no longer be present after removal", map.containsKey("two"));
        assertEquals("Map size should decrease by one after successful removal", 2, map.size());

        // Act & Assert: attempt to remove the same key again (not present)
        Integer secondRemoval = map.remove("two");
        assertNull("Removing a non‑existent key should return null", secondRemoval);
        assertEquals("Map size should remain unchanged when removing a missing key", 2, map.size());

        // Act & Assert: remove another existing key
        Integer removedThree = map.remove("three");
        assertEquals("remove should return the correct previous value", Integer.valueOf(3), removedThree);
        assertFalse("Key \"three\" should be absent after removal", map.containsKey("three"));
        assertEquals("Map size should now be one", 1, map.size());

        // Final verification: the remaining entry is intact
        assertTrue("Key \"one\" should still be present", map.containsKey("one"));
        assertEquals("Value for key \"one\" should be unchanged", Integer.valueOf(1), map.get("one"));
    }
}
