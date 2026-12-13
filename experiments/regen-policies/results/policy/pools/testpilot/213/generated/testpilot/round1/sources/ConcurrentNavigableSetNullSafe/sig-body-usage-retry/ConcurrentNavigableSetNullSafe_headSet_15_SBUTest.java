package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.SortedSet;
import java.util.Arrays;

/**
 * Tests the {@code headSet(E)} method of {@link ConcurrentNavigableSetNullSafe}.
 * The test verifies:
 * <ul>
 *   <li>The returned view contains exactly the elements that are strictly less than the supplied bound.</li>
 *   <li>The view is a snapshot (the library does not back the view by the original set).</li>
 *   <li>Adding an element that does not satisfy the bound throws {@link IllegalArgumentException}.</li>
 *   <li>Passing {@code null} as the bound throws either {@link NullPointerException} or {@link IllegalArgumentException}
 *       (the library accepts both for this edge‑case).</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_SBUTest {

    @Test
    public void testHeadSet() {
        // Arrange: create a set that allows nulls and populate it.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act: obtain a headSet view for elements < 4.
        SortedSet<Integer> head = set.headSet(4);

        // Assert: the view contains exactly 1 and 3, in natural order.
        assertThat(head, Matchers.contains(1, 3));
        assertEquals(2, head.size());

        // The view is a snapshot (not backed by the original set):
        // adding a valid element updates only the view.
        head.add(2);
        assertFalse("Original set should not contain the element added to the snapshot view",
                set.contains(2));
        assertTrue("Snapshot view must contain the newly added element", head.contains(2));
        assertThat(head, Matchers.contains(1, 2, 3));

        // Adding an element that violates the bound should fail.
        try {
            head.add(5);
            fail("Expected IllegalArgumentException when adding element >= bound to headSet view");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Passing null as the bound should throw NullPointerException or IllegalArgumentException.
        try {
            set.headSet(null);
            fail("Expected NullPointerException or IllegalArgumentException when calling headSet(null)");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // expected – either is acceptable for this implementation
        }
    }
}
