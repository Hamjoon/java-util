package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_add_22_SUTest {

    @Test
    public void testAdd() {
        // Create an empty set
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // 1. Adding a new non‑null element should succeed and return true
        assertTrue("First add should return true", set.add("first"));
        assertTrue("Set should contain the added element", set.contains("first"));
        assertEquals("Set size should be 1 after first add", 1, set.size());

        // 2. Adding the same element again must not change the set and return false
        assertFalse("Duplicate add should return false", set.add("first"));
        assertEquals("Set size should remain 1 after duplicate add", 1, set.size());

        // 3. Adding a null element is allowed (null‑safe) and should return true
        assertTrue("Adding null should return true", set.add(null));
        assertTrue("Set should contain null after adding it", set.contains(null));
        assertEquals("Set size should be 2 after adding null", 2, set.size());

        // 4. Adding another distinct element should succeed
        assertTrue("Adding a second distinct element should return true", set.add("second"));
        assertTrue("Set should contain the second element", set.contains("second"));
        assertEquals("Set size should be 3 after adding second element", 3, set.size());

        // 5. Verify that the set now contains exactly the expected elements
        assertTrue("Set should contain 'first'", set.contains("first"));
        assertTrue("Set should contain null", set.contains(null));
        assertTrue("Set should contain 'second'", set.contains("second"));
    }
}
