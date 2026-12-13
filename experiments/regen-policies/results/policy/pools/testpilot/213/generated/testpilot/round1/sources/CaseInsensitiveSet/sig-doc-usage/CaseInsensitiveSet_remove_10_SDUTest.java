package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SDUTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set of Strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Add a mixed‑case element
        set.add("HeLLo");

        // The set should treat different casings as the same element
        assertTrue("Set should contain the element irrespective of case", set.contains("hello"));
        assertTrue("Set should contain the element irrespective of case", set.contains("HELLO"));

        // Removing using a different case should succeed and return true
        assertTrue("remove should return true when element is present (case‑insensitive)", set.remove("hElLo"));
        // After removal the element must no longer be present
        assertFalse("Set should no longer contain the element after removal", set.contains("hello"));
        assertFalse("remove should return false when element is absent", set.remove("hello"));

        // Adding a non‑String element via a raw set reference should be allowed
        @SuppressWarnings("unchecked")
        CaseInsensitiveSet rawSet = set; // raw reference to bypass generic check
        rawSet.add(42);
        // The set now contains the integer
        assertTrue("Raw set should contain the integer element", rawSet.contains(42));
        // Removing the integer should succeed and be case‑insensitive irrelevant
        assertTrue("remove should return true for non‑String element", rawSet.remove(42));
        assertFalse("Integer element should be gone after removal", rawSet.contains(42));

        // Removing null should simply return false (no NPE)
        assertFalse("remove(null) should return false when null is not present", set.remove(null));
    }
}
