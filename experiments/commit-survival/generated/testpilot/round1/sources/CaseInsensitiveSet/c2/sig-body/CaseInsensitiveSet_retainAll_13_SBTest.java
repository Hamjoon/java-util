package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link CaseInsensitiveSet#retainAll(Collection)}.
 */
public class CaseInsensitiveSet_retainAll_13_SBTest {

    @Test
    public void testRetainAll() {
        // Initialise a case‑insensitive set with a mixture of cases.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");
        set.add("date");

        // Collection to retain – uses different capitalisation.
        Collection<String> retain = Arrays.asList("banana", "DATE");

        // retainAll should keep only the matching elements (case‑insensitively) and report a change.
        boolean changed = set.retainAll(retain);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'Banana' (original case)", set.contains("Banana"));
        assertTrue("Set should still contain 'date' (original case)", set.contains("date"));
        assertFalse("Set should no longer contain 'Apple'", set.contains("Apple"));
        assertFalse("Set should no longer contain 'Cherry'", set.contains("Cherry"));

        // Calling retainAll again with the same collection must not modify the set.
        boolean changedAgain = set.retainAll(retain);
        assertFalse("retainAll should report no change when the set already matches the collection", changedAgain);
        assertEquals("Set size must remain unchanged", 2, set.size());

        // Retain with a collection that has no matching elements – the set should become empty.
        Collection<String> emptyRetain = Collections.singletonList("fig");
        boolean changedToEmpty = set.retainAll(emptyRetain);
        assertTrue("retainAll should report a change when all elements are removed", changedToEmpty);
        assertTrue("Set should be empty after retaining a non‑matching collection", set.isEmpty());
    }
}
