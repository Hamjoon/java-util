package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a map with mixed‑case keys and known values
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("THREE", 3);

        // Act & Assert: remove using a different case for the key and the correct value
        boolean removed = map.remove("one", 1);          // key case differs, value matches
        assertTrue("remove should return true when key (case‑insensitive) and value match", removed);
        assertFalse("Key 'One' should no longer be present", map.containsKey("One"));
        assertEquals("Map size should decrease after successful removal", 2, map.size());

        // Act & Assert: attempt to remove with correct key case but wrong value
        boolean notRemoved = map.remove("Two", 99);
        assertFalse("remove should return false when value does not match", notRemoved);
        assertTrue("Key 'Two' should still be present after failed removal", map.containsKey("Two"));
        assertEquals("Map size should remain unchanged after failed removal", 2, map.size());

        // Act & Assert: remove using a different case for the key and correct value again
        boolean removedThird = map.remove("three", 3);
        assertTrue("remove should succeed with case‑insensitive key and matching value", removedThird);
        assertFalse("Key 'THREE' should no longer be present", map.containsKey("THREE"));
        assertEquals("Map should contain only the remaining entry", 1, map.size());

        // Verify the remaining entry is the one we expect
        assertTrue("Remaining key should be 'Two'", map.containsKey("Two"));
        assertEquals("Remaining value should be 2", Integer.valueOf(2), map.get("Two"));
    }
}
