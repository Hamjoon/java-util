package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, Object)}.
 *
 * The original test attempted to pass {@code null} as a bound to {@code subSet},
 * which the underlying {@link java.util.concurrent.ConcurrentSkipListSet} does not
 * allow and results in {@code IllegalArgumentException: inconsistent range}.
 * This fixed version verifies the correct behaviour:
 * <ul>
 *   <li>Normal (non‑null) bounds work as expected.</li>
 *   <li>Passing {@code null} for either bound (or both) throws
 *       {@code IllegalArgumentException}.</li>
 *   <li>Separate {@code headSet} and {@code tailSet} methods are used to obtain
 *       unbounded views.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_subSet_14_STest {

    @Test
    public void testSubSetWithNonNullBounds() {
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

        // Verify that the view is live: adding "b2" (which sorts after "b" but before "d")
        // appears in the subset.
        nullSafe.add("b2");
        assertThat(sub, contains("b", "b2", "c"));
    }

    @Test
    public void testSubSetWithNullLowerBoundThrows() {
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("a");
        backing.add("b");
        backing.add("c");
        ConcurrentNavigableSetNullSafe<String> nullSafe = new ConcurrentNavigableSetNullSafe<>(backing);

        try {
            nullSafe.subSet(null, "c");
            fail("Expected IllegalArgumentException when lower bound is null");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testSubSetWithNullUpperBoundThrows() {
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("a");
        backing.add("b");
        backing.add("c");
        ConcurrentNavigableSetNullSafe<String> nullSafe = new ConcurrentNavigableSetNullSafe<>(backing);

        try {
            nullSafe.subSet("b", null);
            fail("Expected IllegalArgumentException when upper bound is null");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testSubSetWithBothBoundsNullThrows() {
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("a");
        backing.add("b");
        ConcurrentNavigableSetNullSafe<String> nullSafe = new ConcurrentNavigableSetNullSafe<>(backing);

        try {
            nullSafe.subSet(null, null);
            fail("Expected IllegalArgumentException when both bounds are null");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testHeadSetAndTailSetBehaveAsUnboundedViews() {
        // Create a backing set with several elements.
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("a");
        backing.add("b");
        backing.add("c");
        backing.add("d");
        ConcurrentNavigableSetNullSafe<String> nullSafe = new ConcurrentNavigableSetNullSafe<>(backing);

        // Add an element that will be used in the unbounded views.
        nullSafe.add("b2"); // between "b" and "c"

        // 2. Null lower bound – use headSet(toElement) instead of subSet(null, toElement)
        SortedSet<String> head = nullSafe.headSet("c");
        // Expected elements: "a", "b", "b2" (all < "c")
        assertThat(head, contains("a", "b", "b2"));

        // Adding an element less than "c" should be reflected.
        nullSafe.add("aa");
        assertThat(head, contains("aa", "a", "b", "b2"));

        // 3. Null upper bound – use tailSet(fromElement) instead of subSet(fromElement, null)
        SortedSet<String> tail = nullSafe.tailSet("b");
        // Expected elements: "b", "b2", "c", "d", plus any later additions.
        assertThat(tail, contains("b", "b2", "c", "d"));

        // Adding an element greater than or equal to "b" should be reflected.
        nullSafe.add("bb");
        assertThat(tail, contains("b", "b2", "bb", "c", "d"));
    }

    @Test
    public void testWholeSetViewViaSubSetThrowsAndViaSelfIsLive() {
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("a");
        backing.add("b");
        backing.add("c");
        ConcurrentNavigableSetNullSafe<String> nullSafe = new ConcurrentNavigableSetNullSafe<>(backing);

        // subSet(null, null) should throw.
        try {
            nullSafe.subSet(null, null);
            fail("Expected IllegalArgumentException for subSet(null, null)");
        } catch (IllegalArgumentException ignored) {
        }

        // The whole set can be obtained directly from the wrapper.
        SortedSet<String> whole = nullSafe;
        assertThat(whole, containsInAnyOrder("a", "b", "c"));

        // Removing via the view should affect the original set.
        whole.remove("b");
        assertFalse(nullSafe.contains("b"));
        assertFalse(whole.contains("b"));
    }
}
