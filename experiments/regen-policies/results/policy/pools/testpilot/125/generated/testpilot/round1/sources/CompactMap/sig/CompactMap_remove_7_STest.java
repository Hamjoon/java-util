package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Arrange: create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals(3, map.size());

        // Act: remove an existing key
        Integer removedValue = map.remove("two");

        // Assert: the returned value is correct and the map is updated
        assertEquals(Integer.valueOf(2), removedValue);
        assertEquals(2, map.size());
        assertNull(map.get("two"));
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("three"));

        // Act: attempt to remove a non‑existent key
        Integer missingRemoval = map.remove("four");

        // Assert: removal of a missing key returns null and does not change size
        assertNull(missingRemoval);
        assertEquals(2, map.size());

        // Act: remove a null key (CompactMap permits null keys)
        map.put(null, 99);
        assertEquals(Integer.valueOf(99), map.get(null));
        Integer nullRemoved = map.remove(null);

        // Assert: null key removal works as expected
        assertEquals(Integer.valueOf(99), nullRemoved);
        assertNull(map.get(null));
        assertEquals(2, map.size()); // size unchanged from previous count (still "one" and "three")
    }
}
