package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_add_22_SBUTest {

    @Test
    public void testAdd() {
        // Create a new instance of the set under test
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Adding a non‑null element for the first time should succeed and return true
        assertTrue("First addition of 'hello' should return true", set.add("hello"));
        // The element should now be present
        assertTrue("Set should contain 'hello' after addition", set.contains("hello"));

        // Adding the same element again must not change the set and must return false
        assertFalse("Duplicate addition of 'hello' should return false", set.add("hello"));
        // Still only one occurrence
        assertEquals("Set size should be 1 after duplicate add", 1, set.size());

        // Adding a null element should be allowed (null‑safe) and return true
        assertTrue("First addition of null should return true", set.add(null));
        // Null should be reported as present
        assertTrue("Set should contain null after addition", set.contains(null));

        // Adding null again must behave like a duplicate
        assertFalse("Duplicate addition of null should return false", set.add(null));
        // Size should now be 2 (one non‑null, one null)
        assertEquals("Set size should be 2 after adding null once", 2, set.size());

        // Verify that removal works for both null and non‑null values
        assertTrue("Removing 'hello' should succeed", set.remove("hello"));
        assertFalse("Set should no longer contain 'hello'", set.contains("hello"));
        assertTrue("Removing null should succeed", set.remove(null));
        assertFalse("Set should no longer contain null", set.contains(null));
        // After removals the set should be empty
        assertTrue("Set should be empty after removals", set.isEmpty());
    }
}
