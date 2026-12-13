package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_8_STest {

    @Test
    public void testRemove() {
        // Create a CompactMap and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify initial state
        assertEquals(3, map.size());
        assertTrue(map.containsKey("two"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Remove an existing key and verify the returned value and map state
        Integer removed = map.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        assertEquals(2, map.size());
        assertFalse(map.containsKey("two"));
        assertNull(map.get("two"));

        // Ensure other entries are untouched
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("three"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Attempt to remove a key that is not present
        Integer notPresent = map.remove("four");
        assertNull(notPresent);
        // Size must remain unchanged
        assertEquals(2, map.size());

        // Removing a null key should behave like a normal Map (return null, no change)
        Integer nullKeyResult = map.remove(null);
        assertNull(nullKeyResult);
        assertEquals(2, map.size());
    }
}
