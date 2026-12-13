package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableSet_addAll_12_STest {

    @Test
    public void testAddAll() {
        // Create a SealableSet with initial elements
        SealableSet<String> set = new SealableSet<>();
        set.add("alpha");
        set.add("beta");

        // 1. Adding a collection with new elements should return true and modify the set
        List<String> newElements = Arrays.asList("gamma", "delta");
        boolean changed = set.addAll(newElements);
        assertTrue("addAll should report change when new elements are added", changed);
        assertEquals("Set size should reflect added elements", 4, set.size());
        assertTrue(set.containsAll(newElements));

        // 2. Adding a collection that only contains elements already present should return false
        List<String> duplicateElements = Arrays.asList("alpha", "beta");
        changed = set.addAll(duplicateElements);
        assertFalse("addAll should report no change when only duplicates are added", changed);
        assertEquals("Set size must remain unchanged after adding only duplicates", 4, set.size());

        // 3. After sealing the set, any attempt to addAll must throw IllegalStateException
        set.seal(); // make the set immutable
        try {
            set.addAll(Collections.singleton("epsilon"));
            fail("Expected IllegalStateException when calling addAll on a sealed set");
        } catch (IllegalStateException expected) {
            // expected path – test passes
        }
    }
}
