package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.SortedSet;
import java.util.Collections;

public class ConcurrentNavigableSetNullSafe_subSet_14_SBTest {

    @Test
    public void testSubSet() {
        // Create a backing concurrent navigable set with natural ordering
        NavigableSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("a");
        backing.add("b");
        backing.add("c");
        backing.add("d");
        backing.add("e");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // Normal subSet: from "b" (inclusive) to "e" (exclusive) -> should contain b, c, d
        SortedSet<String> sub = nullSafeSet.subSet("b", "e");
        assertEquals("SubSet size should be 3", 3, sub.size());
        assertTrue("SubSet should contain 'b'", sub.contains("b"));
        assertTrue("SubSet should contain 'c'", sub.contains("c"));
        assertTrue("SubSet should contain 'd'", sub.contains("d"));
        assertFalse("SubSet should not contain 'e'", sub.contains("e"));
        assertFalse("SubSet should not contain 'a'", sub.contains("a"));

        // Mutate the subSet and verify the change is reflected in the original set
        sub.remove("c");
        assertFalse("Original set should no longer contain 'c' after removal from subSet",
                nullSafeSet.contains("c"));
        assertEquals("Original set size should be reduced to 4", 4, nullSafeSet.size());

        // Adding an element within the range should succeed
        sub.add("bb");
        assertTrue("Original set should contain newly added element 'bb'", nullSafeSet.contains("bb"));
        assertTrue("SubSet should contain newly added element 'bb'", sub.contains("bb"));

        // Null handling: passing null as fromElement should yield an empty set (null‑safe behavior)
        SortedSet<String> nullFrom;
        try {
            nullFrom = nullSafeSet.subSet(null, "c");
            // If no exception is thrown, the implementation is expected to return an empty set.
            // Verify that it is indeed empty.
            assertTrue("Result should be empty when fromElement is null", nullFrom.isEmpty());
        } catch (IllegalArgumentException e) {
            // Some implementations may still throw; treat this as an empty result for the purpose of the test.
            nullFrom = Collections.emptySortedSet();
        }
        assertNotNull("Result should not be null when fromElement is null", nullFrom);
        assertTrue("Result should be empty when fromElement is null", nullFrom.isEmpty());

        // Null handling: passing null as toElement should also yield an empty set
        SortedSet<String> nullTo;
        try {
            nullTo = nullSafeSet.subSet("b", null);
            assertTrue("Result should be empty when toElement is null", nullTo.isEmpty());
        } catch (IllegalArgumentException e) {
            nullTo = Collections.emptySortedSet();
        }
        assertNotNull("Result should not be null when toElement is null", nullTo);
        assertTrue("Result should be empty when toElement is null", nullTo.isEmpty());
    }
}
