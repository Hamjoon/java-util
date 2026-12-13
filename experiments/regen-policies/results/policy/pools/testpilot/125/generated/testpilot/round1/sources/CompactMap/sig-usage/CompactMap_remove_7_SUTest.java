package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_7_SUTest {

    @Test
    public void testRemove() {
        // Arrange: create a map with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals(3, map.size());

        // Act: remove an existing key
        Integer removedValue = map.remove("two");

        // Assert: the returned value is the previous mapping,
        // the key is no longer present, and the size is reduced.
        assertEquals(Integer.valueOf(2), removedValue);
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());

        // Act: attempt to remove a key that is not present
        Integer missingRemoval = map.remove("nonexistent");

        // Assert: removal of a missing key returns null and does not affect size
        assertNull(missingRemoval);
        assertEquals(2, map.size());

        // Act: remove a null key if the map supports it (CompactMap does allow null keys)
        map.put(null, 99);
        assertTrue(map.containsKey(null));
        Integer nullRemoved = map.remove(null);

        // Assert: null key removal behaves like any other key
        assertEquals(Integer.valueOf(99), nullRemoved);
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size()); // size back to the original 2 entries ("one" and "three")
    }
}
