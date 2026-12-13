package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_addAll_12_SBDTest {

    @Test
    public void testAddAll() {
        // -----------------------------------------------------------------
        // 1. Normal addition – mixed new and duplicate (case‑insensitive) values
        // -----------------------------------------------------------------
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));               // first element, should be added

        List<String> mixed = Arrays.asList("world", "HELLO", "test");
        boolean changed = set.addAll(mixed);

        // The call must report that the set changed (new elements were added)
        assertTrue("addAll should return true when new elements are added", changed);
        // Expected elements: "Hello", "world", "test" (case‑insensitive duplicate ignored)
        assertEquals("Set should contain exactly three distinct elements", 3, set.size());
        assertTrue(set.contains("hello")); // original element, case‑insensitive check
        assertTrue(set.contains("WORLD"));
        assertTrue(set.contains("Test"));

        // -----------------------------------------------------------------
        // 2. Adding only duplicates – should not modify the set
        // -----------------------------------------------------------------
        List<String> duplicatesOnly = Arrays.asList("hello", "WORLD");
        boolean notChanged = set.addAll(duplicatesOnly);
        assertFalse("addAll should return false when only duplicates are added", notChanged);
        assertEquals("Set size must remain unchanged after adding only duplicates", 3, set.size());

        // -----------------------------------------------------------------
        // 3. Null collection argument – must throw NullPointerException
        // -----------------------------------------------------------------
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }

        // -----------------------------------------------------------------
        // 4. Collection containing a null element – nulls are ignored,
        //    new non‑null elements are added and the method returns true.
        // -----------------------------------------------------------------
        Collection<String> containsNull = new ArrayList<>();
        containsNull.add("newElement");
        containsNull.add(null); // illegal element – should be ignored by addAll

        boolean changedWithNull = set.addAll(containsNull);
        assertTrue("addAll should return true when a new non‑null element is added", changedWithNull);
        assertTrue(set.contains("newElement"));
        assertEquals("Set size should increase by one (null is ignored)", 4, set.size());
    }
}
