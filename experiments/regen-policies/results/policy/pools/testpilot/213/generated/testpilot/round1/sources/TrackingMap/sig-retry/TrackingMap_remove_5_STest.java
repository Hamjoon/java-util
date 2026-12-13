package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TrackingMap_remove_5_STest {

    @Test
    public void testRemove() {
        // Create a TrackingMap and populate it with some entries
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Initial size should be 3", 3, map.size());

        // Remove an existing key and verify the returned value and map state
        Integer removedValue = map.remove("two");
        assertEquals("Removed value should be the previous mapping for 'two'", Integer.valueOf(2), removedValue);
        assertFalse("Map should no longer contain key 'two' after removal", map.containsKey("two"));
        assertEquals("Size should decrease by one after successful removal", 2, map.size());

        // Attempt to remove a non‑existent key and verify that null is returned and map is unchanged
        Integer missingRemoval = map.remove("four");
        assertNull("Removing a non‑existent key should return null", missingRemoval);
        assertEquals("Size should remain unchanged after attempting to remove a missing key", 2, map.size());

        // Verify the remaining entries are still present and correct
        assertThat("Remaining keys should be 'one' and 'three'", map.keySet(),
                Matchers.containsInAnyOrder("one", "three"));
        assertEquals("Value for key 'one' should remain unchanged", Integer.valueOf(1), map.get("one"));
        assertEquals("Value for key 'three' should remain unchanged", Integer.valueOf(3), map.get("three"));
    }
}
