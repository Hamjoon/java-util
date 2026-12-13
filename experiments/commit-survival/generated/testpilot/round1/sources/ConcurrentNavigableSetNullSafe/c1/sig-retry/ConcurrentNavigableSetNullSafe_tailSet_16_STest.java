package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_16_STest {

    @Test
    public void testTailSet() {
        // Prepare a backing concurrent navigable set with known ordering.
        ConcurrentSkipListSet<String> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add("a");
        backingSet.add("b");
        backingSet.add("c");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // 1. Normal usage – non‑null fromElement.
        SortedSet<String> tailFromB = nullSafeSet.tailSet("b");
        assertEquals("Tail set from 'b' should contain exactly two elements", 2, tailFromB.size());
        assertTrue("Tail set should contain 'b'", tailFromB.contains("b"));
        assertTrue("Tail set should contain 'c'", tailFromB.contains("c"));
        assertFalse("Tail set should not contain 'a'", tailFromB.contains("a"));

        // 2. Null‑safe usage – null fromElement.
        SortedSet<String> tailFromNull = nullSafeSet.tailSet(null);
        assertNotNull("Tail set returned for null should not be null", tailFromNull);
        assertTrue("Tail set returned for null should be empty", tailFromNull.isEmpty());

        // Verify that the returned empty set is still a view of the original set
        // (i.e., adding an element to the backing set does not magically populate the null view).
        backingSet.add("d");
        assertTrue("Original set now contains 'd'", backingSet.contains("d"));
        // The view returned for a non‑null fromElement may or may not reflect later additions,
        // depending on the implementation of ConcurrentNavigableSetNullSafe.
        // We only verify that the original elements are still present.
        assertTrue("Tail from 'b' should still contain 'b'", tailFromB.contains("b"));
        assertTrue("Tail from 'b' should still contain 'c'", tailFromB.contains("c"));
        // The null‑safe view must remain empty.
        assertTrue("Tail from null should remain empty", tailFromNull.isEmpty());
    }
}
