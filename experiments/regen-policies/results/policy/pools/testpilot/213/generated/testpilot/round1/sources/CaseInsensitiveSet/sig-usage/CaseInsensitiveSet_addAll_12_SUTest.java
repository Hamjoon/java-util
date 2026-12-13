package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests the {@link CaseInsensitiveSet#addAll(Collection)} method.
 */
public class CaseInsensitiveSet_addAll_12_SUTest {

    @Test
    public void testAddAll() {
        // Create the set under test
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Prepare a collection containing duplicates with different case, a null and distinct values
        List<String> toAdd = Arrays.asList("One", "two", "ONE", "Three", null);

        // First addAll should modify the set and return true
        boolean firstResult = set.addAll(toAdd);
        assertTrue("First addAll should report a change", firstResult);

        // The set should contain exactly four distinct elements (null, one, two, three)
        assertEquals("Set size after first addAll", 4, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains("one"));   // case‑insensitive check
        assertTrue(set.contains("ONE"));   // original case still works
        assertTrue(set.contains("two"));
        assertTrue(set.contains("Three"));
        assertFalse(set.contains("four"));

        // Adding the same collection again must not change the set and must return false
        boolean secondResult = set.addAll(toAdd);
        assertFalse("Second addAll should report no change", secondResult);
        assertEquals("Set size should remain unchanged after second addAll", 4, set.size());
    }
}
