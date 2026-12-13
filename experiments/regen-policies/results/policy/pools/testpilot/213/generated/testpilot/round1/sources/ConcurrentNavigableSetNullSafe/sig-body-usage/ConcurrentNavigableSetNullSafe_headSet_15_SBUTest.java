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
 *   <li>The view is backed by the original set (mutations are reflected both ways).</li>
 *   <li>Adding an element that does not satisfy the bound throws {@link IllegalArgumentException}.</li>
 *   <li>Passing {@code null} as the bound throws {@link NullPointerException} (consistent with {@link java.util.NavigableSet}).</li>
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

        // The view must be backed by the original set: adding a valid element updates both.
        head.add(2);
        assertTrue(set.contains(2));
        assertTrue(head.contains(2));
        assertThat(head, Matchers.contains(1, 2, 3));

        // Adding an element that violates the bound should fail.
        try {
            head.add(5);
            fail("Expected IllegalArgumentException when adding element >= bound to headSet view");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Passing null as the bound should throw NullPointerException (as per NavigableSet contract).
        try {
            set.headSet(null);
            fail("Expected NullPointerException when calling headSet(null)");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
