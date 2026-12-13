package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SDTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and add a few string elements
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.add("World"));
        assertEquals(2, set.size());

        // Removing a string with different case should succeed
        assertTrue("Removing \"hello\" (different case) should return true", set.remove("hello"));
        assertFalse("Set should no longer contain \"Hello\" after removal", set.contains("Hello"));
        assertEquals("Set size should be 1 after removing one element", 1, set.size());

        // Removing the remaining element using another case variation
        assertTrue("Removing \"WORLD\" (different case) should return true", set.remove("WORLD"));
        assertFalse("Set should be empty after removing the last element", set.contains("World"));
        assertEquals("Set size should be 0 after all removals", 0, set.size());

        // Attempt to remove an element that is not present
        assertFalse("Removing a non‑existent element should return false", set.remove("nonexistent"));

        // Adding a non‑String element and attempting removal
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        Integer number = 42;
        assertTrue(mixedSet.add(number));
        assertTrue("Removing the Integer element should succeed", mixedSet.remove(number));
        assertFalse("Set should no longer contain the Integer after removal", mixedSet.contains(number));
    }
}
