package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_addAll_12_STest {

    @Test
    public void testAddAll() {
        // Create an empty case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // First add a collection containing duplicate values differing only by case
        List<String> first = Arrays.asList("Apple", "banana", "APPLE");
        boolean changed1 = set.addAll(first);
        // The set should have changed and contain only two distinct elements
        assertTrue("addAll should report change when new elements are added", changed1);
        assertEquals("Set should contain 2 distinct elements after first addAll", 2, set.size());
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("BANANA"));

        // Add a collection that introduces a new element and a duplicate (case‑insensitive)
        List<String> second = Arrays.asList("Banana", "Cherry");
        boolean changed2 = set.addAll(second);
        assertTrue("addAll should report change when at least one new element is added", changed2);
        assertEquals("Set should contain 3 distinct elements after second addAll", 3, set.size());
        assertTrue(set.contains("cherry"));

        // Add a collection that only contains elements already present (different cases)
        List<String> third = Arrays.asList("CHERRY", "APPLE");
        boolean changed3 = set.addAll(third);
        assertFalse("addAll should report no change when all elements already exist", changed3);
        assertEquals("Set size must remain unchanged after adding only duplicates", 3, set.size());

        // Verify that passing a null collection throws NullPointerException
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
