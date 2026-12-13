package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SBUTest {

    @Test
    public void testClear() {
        // Create a case‑insensitive set and add elements with different capitalisation
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        // Adding the same word with different case must not increase the size
        set.add("apple");

        // Verify the set contains exactly two distinct values before clear
        assertEquals("Set should contain 2 unique elements before clear", 2, set.size());
        assertTrue("Set should contain 'Apple' irrespective of case", set.contains("APPLE"));
        assertTrue("Set should contain 'Banana' irrespective of case", set.contains("banana"));

        // Perform the clear operation
        set.clear();

        // After clear the set must be empty
        assertEquals("Set size should be 0 after clear", 0, set.size());
        assertTrue("Set should report empty after clear", set.isEmpty());

        // Adding new elements after a clear must work normally
        set.add("Cherry");
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains("cherry"));
    }
}
