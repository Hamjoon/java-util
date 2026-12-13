package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class SealableList_removeAll_21_STest {

    @Test
    public void testRemoveAll() {
        // --- Normal removal -------------------------------------------------
        SealableList<String> list = new SealableList<String>();
        list.add("a");
        list.add("b");
        list.add("c");

        // remove a present element and a non‑present element
        Collection<String> toRemove = Arrays.asList("b", "x");
        boolean changed = list.removeAll(toRemove);
        assertTrue("removeAll should report a change when an element is removed", changed);
        assertEquals("List should now contain 2 elements", 2, list.size());
        assertFalse("Element 'b' should have been removed", list.contains("b"));
        assertTrue("Elements 'a' and 'c' should remain", list.containsAll(Arrays.asList("a", "c")));

        // attempt to remove elements that are not present
        Collection<String> notPresent = Collections.singleton("y");
        boolean unchanged = list.removeAll(notPresent);
        assertFalse("removeAll should report no change when nothing is removed", unchanged);
        assertEquals("List size should stay the same", 2, list.size());

        // --- Removal after sealing (should fail) ----------------------------
        // Seal the list – the seal() method is defined in the Sealable interface,
        // so we cast to that interface to invoke it.
        ((Sealable) list).seal();

        try {
            list.removeAll(Collections.singleton("a"));
            fail("Expected IllegalStateException when calling removeAll on a sealed list");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }
    }
}
