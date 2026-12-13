package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Comparator;
import java.util.NoSuchElementException;

public class ConcurrentNavigableSetNullSafe_subSet_11_SBTest {

    @Test
    public void testSubSet() {
        // Create an internal ConcurrentSkipListSet that can hold nulls (nullsFirst comparator)
        Comparator<String> nullSafeComparator = Comparator.nullsFirst(String::compareTo);
        NavigableSet<String> internal = new ConcurrentSkipListSet<>(nullSafeComparator);
        // Populate with null and several strings
        internal.add(null);
        internal.add("a");
        internal.add("b");
        internal.add("c");

        // Wrap the internal set with the null‑safe wrapper
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(internal, nullSafeComparator);

        // Obtain a subset from null (inclusive) to "b" (exclusive)
        NavigableSet<String> sub = set.subSet(null, true, "b", false);

        // Verify the subset type is also a ConcurrentNavigableSetNullSafe
        assertTrue("Subset should be instance of ConcurrentNavigableSetNullSafe",
                sub instanceof ConcurrentNavigableSetNullSafe);

        // Expected elements: null and "a"
        assertEquals("Subset size should be 2", 2, sub.size());
        assertTrue("Subset should contain null", sub.contains(null));
        assertTrue("Subset should contain \"a\"", sub.contains("a"));
        assertFalse("Subset should not contain \"b\"", sub.contains("b"));
        assertFalse("Subset should not contain \"c\"", sub.contains("c"));

        // Adding an element that is within the range should succeed
        assertTrue("Adding \"a\" again should return false (already present)", sub.add("a") == false);
        // Adding an element that is out of range should throw IllegalArgumentException
        try {
            sub.add("b"); // "b" is exclusive upper bound
            fail("Adding element equal to exclusive upper bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Removing an element from the subset must affect the original set
        assertTrue("Removing null from subset should succeed", sub.remove(null));
        assertFalse("Original set should no longer contain null after removal from subset", set.contains(null));
        assertFalse("Subset should no longer contain null after removal", sub.contains(null));

        // Verify that the original set still contains the other elements
        assertTrue("Original set should still contain \"a\"", set.contains("a"));
        assertTrue("Original set should still contain \"b\"", set.contains("b"));
        assertTrue("Original set should still contain \"c\"", set.contains("c"));
    }
}
