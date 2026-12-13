package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CompactSet#retainAll(Collection)}.
 */
public class CompactSet_retainAll_9_STest {

    @Test
    public void testRetainAll() {
        // -----------------------------------------------------------------
        // 1. Basic retainAll – some elements are kept, some are removed.
        // -----------------------------------------------------------------
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        List<String> retainSome = Arrays.asList("b", "c", "d"); // "d" not present in set
        boolean changed = set.retainAll(retainSome);

        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'b'", set.contains("b"));
        assertTrue("Set should still contain 'c'", set.contains("c"));
        assertFalse("Set should no longer contain 'a'", set.contains("a"));

        // -----------------------------------------------------------------
        // 2. retainAll with a collection that contains all current elements – no change.
        // -----------------------------------------------------------------
        List<String> retainAll = Arrays.asList("b", "c");
        changed = set.retainAll(retainAll);

        assertFalse("retainAll should report no change when all elements are retained", changed);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // -----------------------------------------------------------------
        // 3. retainAll with an empty collection – set becomes empty.
        // -----------------------------------------------------------------
        Collection<String> empty = Collections.emptyList();
        changed = set.retainAll(empty);

        assertTrue("retainAll should report a change when the set is cleared", changed);
        assertTrue("Set should be empty after retaining an empty collection", set.isEmpty());

        // -----------------------------------------------------------------
        // 4. retainAll with a null argument – should throw NullPointerException.
        // -----------------------------------------------------------------
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when retainAll is called with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
