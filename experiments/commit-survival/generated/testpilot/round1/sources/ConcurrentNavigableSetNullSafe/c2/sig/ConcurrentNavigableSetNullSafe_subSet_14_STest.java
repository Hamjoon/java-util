package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, Object)}.
 */
public class ConcurrentNavigableSetNullSafe_subSet_14_STest {

    @Test
    public void testSubSet() {
        // Create a backing concurrent navigable set with a natural ordering.
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("a");
        backing.add("b");
        backing.add("c");
        backing.add("d");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> nullSafe = new ConcurrentNavigableSetNullSafe<>(backing);

        // 1. Normal subSet (inclusive lower, exclusive upper) – "b" to "d"
        SortedSet<String> sub = nullSafe.subSet("b", "d");
        assertThat(sub, contains("b", "c"));
        // Verify that the view is live: adding "b2" (which sorts after "b" but before "d") appears in the subset.
        nullSafe.add("b2");
        assertThat(sub, contains("b", "b2", "c"));

        // 2. Null lower bound – should behave like headSet(toElement)
        SortedSet<String> head = nullSafe.subSet(null, "c");
        // Expected elements: "a", "b", "b2" (all < "c")
        assertThat(head, contains("a", "b", "b2"));
        // Adding an element less than "c" should be reflected.
        nullSafe.add("aa");
        assertThat(head, contains("aa", "a", "b", "b2"));

        // 3. Null upper bound – should behave like tailSet(fromElement)
        SortedSet<String> tail = nullSafe.subSet("b", null);
        // Expected elements: "b", "b2", "c", "d", plus any later additions.
        assertThat(tail, contains("b", "b2", "c", "d"));
        // Adding an element greater than or equal to "b" should be reflected.
        nullSafe.add("bb");
        assertThat(tail, contains("b", "b2", "bb", "c", "d"));

        // 4. Both bounds null – should return a view of the whole set.
        SortedSet<String> whole = nullSafe.subSet(null, null);
        assertThat(whole, containsInAnyOrder("a", "aa", "b", "b2", "bb", "c", "d"));
        // Removing via the view should affect the original set.
        whole.remove("aa");
        assertFalse(nullSafe.contains("aa"));
        assertFalse(whole.contains("aa"));
    }
}
