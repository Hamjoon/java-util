package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_STest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and populate it with a few values.
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // 1. Remove an existing element using a different case.
        boolean removed = set.remove("apple");
        assertTrue("Removing an existing element with different case should return true", removed);
        assertFalse("Set should no longer contain 'Apple' after removal", set.contains("Apple"));
        assertEquals("Set size should decrease after successful removal", 2, set.size());

        // 2. Attempt to remove a value that is not present.
        boolean notRemoved = set.remove("Durian");
        assertFalse("Removing a non‑existing element should return false", notRemoved);
        assertEquals("Set size should remain unchanged after failed removal", 2, set.size());

        // 3. Remove an existing element using a different case again.
        assertTrue("Removing 'BANANA' (different case) should succeed", set.remove("BANANA"));
        assertFalse("Set should no longer contain 'banana' after removal", set.contains("banana"));
        assertEquals("Set size should be 1 after second successful removal", 1, set.size());

        // 4. Removing null should safely return false and not affect the set.
        assertFalse("Removing null should return false", set.remove(null));
        assertEquals("Set size should remain unchanged after attempting to remove null", 1, set.size());
    }
}
