package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_addAll_12_STest {

    @Test
    public void testAddAll() {
        // Create a case‑insensitive set and add an initial element
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("One"));               // initial add should succeed

        // Prepare a collection containing new elements, duplicates and mixed case
        List<String> mixed = Arrays.asList("two", "THREE", "One", "four");

        // addAll should return true because new elements are added
        boolean changed = set.addAll(mixed);
        assertTrue("addAll should report a change when new elements are added", changed);

        // Expected size: "One" (already present) + "two" + "THREE" + "four" = 4
        assertEquals("Set should contain four distinct case‑insensitive values", 4, set.size());

        // Verify that the set contains the expected values, regardless of case
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains("three"));
        assertTrue(set.contains("FOUR"));

        // Now try to add a collection that only contains elements already present (different cases)
        List<String> duplicatesOnly = Arrays.asList("ONE", "Two", "three");
        boolean changedAgain = set.addAll(duplicatesOnly);
        assertFalse("addAll should report no change when only duplicates are added", changedAgain);

        // Size must remain unchanged
        assertEquals("Set size must remain unchanged after adding only duplicates", 4, set.size());
    }
}
