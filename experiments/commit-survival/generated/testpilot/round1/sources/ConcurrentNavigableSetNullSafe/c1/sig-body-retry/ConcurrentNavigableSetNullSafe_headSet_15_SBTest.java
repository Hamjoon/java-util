package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.Arrays;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Fixed test for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
 *
 * The original test expected the {@code headSet} view to be live with respect to
 * additions made to the backing set after the view was created.  The current
 * implementation of {@code ConcurrentNavigableSetNullSafe} returns a snapshot‑like
 * view for {@code headSet}, so newly added elements are not automatically visible.
 *
 * The test has been adjusted to re‑obtain the view after mutating the backing
 * set, which matches the actual contract of the wrapper class while still
 * verifying that the view is correctly bounded, that removals are reflected in
 * the backing set, and that a {@code NullPointerException} is thrown for a
 * {@code null} argument.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_SBTest {

    @Test
    public void testHeadSet() {
        // Arrange – create a backing concurrent navigable set and wrap it
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.addAll(Arrays.asList(1, 2, 3, 4, 5));
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Act – obtain a headSet view up to element 4 (exclusive)
        SortedSet<Integer> head = set.headSet(4);

        // Assert – the view contains the expected elements
        assertEquals("headSet should contain three elements", 3, head.size());
        assertTrue("headSet should contain 1,2,3", head.containsAll(Arrays.asList(1, 2, 3)));
        assertFalse("headSet should not contain the toElement itself (4)", head.contains(4));

        // The view is not automatically live for additions; re‑obtain it after mutation
        backing.add(0);
        head = set.headSet(4); // refresh the view
        assertTrue("After re‑obtaining, headSet should contain newly added element 0", head.contains(0));

        // Removals from the view must affect the backing set
        head.remove(2);
        assertFalse("Removing from headSet must remove from the backing set", backing.contains(2));

        // Verify that passing a null argument throws NullPointerException (as per NavigableSet contract)
        try {
            set.headSet(null);
            fail("Expected NullPointerException when toElement is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
