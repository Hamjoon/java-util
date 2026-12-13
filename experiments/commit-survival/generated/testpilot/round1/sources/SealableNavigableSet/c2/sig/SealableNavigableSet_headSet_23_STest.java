package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#headSet(Object, boolean)}.
 */
public class SealableNavigableSet_headSet_23_STest {

    @Test
    public void testHeadSet() {
        // Arrange – create a mutable SealableNavigableSet with known ordering
        NavigableSet<Integer> backing = new TreeSet<>();
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing);
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(4);
        set.add(5);

        // Act – exclusive headSet (toElement = 3, inclusive = false)
        NavigableSet<Integer> exclusive = set.headSet(3, false);
        // Act – inclusive headSet (toElement = 3, inclusive = true)
        NavigableSet<Integer> inclusive = set.headSet(3, true);

        // Assert – exclusive view contains 1 and 2 only
        assertThat(exclusive, Matchers.contains(1, 2));
        assertEquals(2, exclusive.size());

        // Assert – inclusive view contains 1, 2 and 3
        assertThat(inclusive, Matchers.contains(1, 2, 3));
        assertEquals(3, inclusive.size());

        // Verify that the returned sets are live views:
        // Remove an element from the original set and see it disappear from both views.
        set.remove(2);
        assertFalse(exclusive.contains(2));
        assertFalse(inclusive.contains(2));
        assertThat(exclusive, Matchers.contains(1));
        assertThat(inclusive, Matchers.contains(1, 3));

        // Add a new element that belongs to the head range and verify it appears in the view.
        set.add(0);
        assertThat(exclusive, Matchers.containsInAnyOrder(0, 1));
        assertThat(inclusive, Matchers.containsInAnyOrder(0, 1, 3));

        // Finally, seal the original set and ensure the view becomes unmodifiable.
        set.seal();
        try {
            exclusive.add(99);
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            inclusive.remove(1);
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
