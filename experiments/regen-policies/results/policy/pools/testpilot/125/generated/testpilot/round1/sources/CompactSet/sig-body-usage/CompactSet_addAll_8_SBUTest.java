package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CompactSet#addAll(java.util.Collection)}.
 */
public class CompactSet_addAll_8_SBUTest {

    @Test
    public void testAddAll() {
        // --------------------------------------------------------------------
        // 1. Basic addAll – mix of new, duplicate and null elements
        // --------------------------------------------------------------------
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");

        List<String> mixed = Arrays.asList("b", "c", null);
        boolean changed = set.addAll(mixed);

        // At least one new element was added (c and null)
        assertTrue("addAll should return true when new elements are added", changed);
        // Expected size: original 2 + 2 new distinct elements (c, null)
        assertEquals("Set size should reflect newly added elements", 4, set.size());
        // Verify all expected elements are present
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c", null)));

        // --------------------------------------------------------------------
        // 2. addAll with only duplicates – should not modify the set
        // --------------------------------------------------------------------
        List<String> duplicatesOnly = Arrays.asList("a", "b");
        boolean changedDup = set.addAll(duplicatesOnly);
        assertFalse("addAll should return false when collection contains only existing elements", changedDup);
        assertEquals("Set size must remain unchanged when only duplicates are added", 4, set.size());

        // --------------------------------------------------------------------
        // 3. addAll with an empty collection – no change, false return
        // --------------------------------------------------------------------
        boolean changedEmpty = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false for an empty collection", changedEmpty);
        assertEquals("Set size must remain unchanged after adding an empty collection", 4, set.size());

        // --------------------------------------------------------------------
        // 4. addAll with null argument – should throw NullPointerException
        // --------------------------------------------------------------------
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected path
        }
    }
}
