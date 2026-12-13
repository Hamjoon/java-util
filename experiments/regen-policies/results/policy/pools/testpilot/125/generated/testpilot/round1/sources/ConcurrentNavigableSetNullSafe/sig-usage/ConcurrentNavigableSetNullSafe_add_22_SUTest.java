package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_add_22_SUTest {

    @Test
    public void testAdd() {
        // Create an empty null‑safe concurrent navigable set
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // 1. Adding a new non‑null element should succeed and return true
        assertTrue("First add of a non‑null element should return true", set.add("hello"));

        // 2. Adding the same element again must not change the set and must return false
        assertFalse("Duplicate add of the same element should return false", set.add("hello"));

        // 3. Adding null is allowed; the first addition should succeed
        assertTrue("First add of null should return true", set.add(null));

        // 4. Adding null a second time must be a no‑op and return false
        assertFalse("Duplicate add of null should return false", set.add(null));

        // 5. Verify that the set contains exactly the expected elements
        assertTrue("Set should contain the previously added non‑null element", set.contains("hello"));
        assertTrue("Set should contain null after it has been added", set.contains(null));

        // 6. The size should reflect the two distinct entries (null and "hello")
        assertEquals("Set size should be 2 after adding a non‑null element and null", 2, set.size());
    }
}
