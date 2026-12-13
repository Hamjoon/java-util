package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SBUTest {

    @Test
    public void testRemove() {
        // Create a map with mixed key types
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KeyTwo", 2);
        map.put(3, 3); // non‑String key

        // 1. Remove using a different case for the String key – should succeed
        boolean removedCaseInsensitive = map.remove("keyone", 1);
        assertTrue("Removal should succeed for case‑insensitive key with matching value", removedCaseInsensitive);
        assertFalse("KeyOne should no longer be present", map.containsKey("KeyOne"));
        assertEquals("Map size should be 2 after removal", 2, map.size());

        // 2. Attempt to remove with correct key but wrong value – should fail
        boolean notRemovedWrongValue = map.remove("KeyTwo", 99);
        assertFalse("Removal should fail when value does not match", notRemovedWrongValue);
        assertTrue("KeyTwo must still be present", map.containsKey("KeyTwo"));
        // Verify that we can still retrieve the value case‑insensitively
        assertEquals(Integer.valueOf(2), map.get("keytwo"));

        // 3. Remove a non‑String key – should delegate to the underlying map
        boolean removedNonString = map.remove(3, 3);
        assertTrue("Removal should succeed for non‑String key with matching value", removedNonString);
        assertFalse("Integer key 3 should no longer be present", map.containsKey(3));
        assertEquals("Map size should be 1 after second removal", 1, map.size());

        // 4. Attempt to remove a non‑String key with wrong value – should fail
        map.put(4, 4);
        boolean notRemovedNonStringWrongValue = map.remove(4, 99);
        assertFalse("Removal should fail for non‑String key when value does not match", notRemovedNonStringWrongValue);
        assertTrue("Integer key 4 must still be present", map.containsKey(4));
        assertEquals(Integer.valueOf(4), map.get(4));
    }
}
