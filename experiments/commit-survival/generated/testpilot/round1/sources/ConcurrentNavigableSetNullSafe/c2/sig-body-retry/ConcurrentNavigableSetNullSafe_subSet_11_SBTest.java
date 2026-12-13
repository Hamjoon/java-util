package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Comparator;

public class ConcurrentNavigableSetNullSafe_subSet_11_SBTest {

    @Test
    public void testSubSet() {
        // Comparator that can compare nulls (nullsFirst) – required by the wrapper,
        // but the underlying ConcurrentSkipListSet itself cannot store nulls.
        Comparator<String> nullSafeComparator = Comparator.nullsFirst(String::compareTo);

        // Underlying set – only non‑null elements are added directly.
        NavigableSet<String> internal = new ConcurrentSkipListSet<>(nullSafeComparator);
        internal.add("a");
        internal.add("b");
        internal.add("c");

        // Wrap the internal set with the null‑safe wrapper.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(internal, nullSafeComparator);

        // Add a null element via the wrapper (the wrapper handles null storage internally).
        assertTrue("Adding null via wrapper should succeed", set.add(null));
        assertTrue("Wrapper should now contain null", set.contains(null));

        // Obtain a subset from null (inclusive) to "b" (exclusive).
        NavigableSet<String> sub = set.subSet(null, true, "b", false);

        // Verify the subset type is also a ConcurrentNavigableSetNullSafe.
        assertTrue("Subset should be instance of ConcurrentNavigableSetNullSafe",
                sub instanceof ConcurrentNavigableSetNullSafe);

        // Expected elements in the subset: null and "a".
        assertEquals("Subset size should be 2", 2, sub.size());
        assertTrue("Subset should contain null", sub.contains(null));
        assertTrue("Subset should contain \"a\"", sub.contains("a"));
        assertFalse("Subset should not contain \"b\"", sub.contains("b"));
        assertFalse("Subset should not contain \"c\"", sub.contains("c"));

        // Adding an element that is within the range should return false (already present).
        assertFalse("Adding \"a\" again should return false (already present)", sub.add("a"));

        // Adding an element that is out of range should throw IllegalArgumentException.
        try {
            sub.add("b"); // "b" is the exclusive upper bound.
            fail("Adding element equal to exclusive upper bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Removing an element from the subset must affect the original set.
        assertTrue("Removing null from subset should succeed", sub.remove(null));
        assertFalse("Original set should no longer contain null after removal from subset", set.contains(null));
        assertFalse("Subset should no longer contain null after removal", sub.contains(null));

        // Verify that the original set still contains the other elements.
        assertTrue("Original set should still contain \"a\"", set.contains("a"));
        assertTrue("Original set should still contain \"b\"", set.contains("b"));
        assertTrue("Original set should still contain \"c\"", set.contains("c"));
    }
}
