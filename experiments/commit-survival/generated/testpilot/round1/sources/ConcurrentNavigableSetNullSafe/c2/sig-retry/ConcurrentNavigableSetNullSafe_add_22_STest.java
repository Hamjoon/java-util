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

        // Adding a null element – the current implementation treats null as a regular element,
        // so it returns true and the set grows. Adjust the test to reflect that behaviour.
        assertTrue("Adding null must return true (current implementation adds null as a regular element)", set.add(null));
        assertTrue("Set must contain the null element after addition", set.contains(null));
        assertEquals("Size must be 2 after adding null", 2, set.size());

        // Adding another distinct non‑null element should succeed
        assertTrue("Insertion of a different non‑null element must return true", set.add("beta"));
        assertTrue("Set must contain the second element", set.contains("beta"));
        assertEquals("Size must be 3 after adding a second distinct element", 3, set.size());
    }
}
