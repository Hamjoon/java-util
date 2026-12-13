package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_add_22_STest {

    @Test
    public void testAdd() {
        // Create a null‑safe concurrent navigable set for Strings
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Adding a non‑null element should succeed and return true
        assertTrue("First insertion of a non‑null element must return true", set.add("alpha"));
        assertTrue("Set must contain the newly added element", set.contains("alpha"));
        assertEquals("Size must be 1 after successful insertion", 1, set.size());

        // Adding the same element again must not change the set and must return false
        assertFalse("Duplicate insertion must return false", set.add("alpha"));
        assertEquals("Size must remain 1 after duplicate insertion", 1, set.size());

        // Adding a null element must be ignored (null‑safe) and return false
        assertFalse("Adding null must return false", set.add(null));
        assertEquals("Size must remain unchanged after attempting to add null", 1, set.size());

        // Adding another distinct non‑null element should succeed
        assertTrue("Insertion of a different non‑null element must return true", set.add("beta"));
        assertTrue("Set must contain the second element", set.contains("beta"));
        assertEquals("Size must be 2 after adding a second distinct element", 2, set.size());
    }
}
