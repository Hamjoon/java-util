package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#retainAll(java.util.Collection)}.
 */
public class CaseInsensitiveSet_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Arrange: create a case‑insensitive set with three distinct values
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act: retain only the elements that appear (case‑insensitively) in the supplied collection
        List<String> retain = Arrays.asList("apple", "Durian");
        boolean changed = set.retainAll(retain);

        // Assert: the set should have been modified, contain only "Apple", and report true for the change
        assertTrue("retainAll should report that the set was modified", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should still contain the original 'Apple' entry (case‑insensitive match)", set.contains("Apple"));

        // Act again with the same collection – no further modification expected
        boolean changedAgain = set.retainAll(retain);

        // Assert: no change this time and the set remains unchanged
        assertFalse("retainAll should report no modification when called with an equivalent collection", changedAgain);
        assertEquals("Set size should remain unchanged after second retainAll", 1, set.size());
        assertTrue("Set should still contain 'Apple' after second retainAll", set.contains("Apple"));
    }
}
