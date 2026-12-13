package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@code addAll(Collection<? extends E>)} method of {@link ConcurrentList}.
 */
public class ConcurrentList_addAll_15_STest {

    @Test
    public void testAddAll() {
        // Create a ConcurrentList with some initial elements.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);

        // Verify initial state.
        assertThat(list, contains(1, 2));
        assertEquals(2, list.size());

        // Add a non‑empty collection.
        List<Integer> toAdd = Arrays.asList(3, 4, 5);
        boolean changed = list.addAll(toAdd);

        // The method should report that the list changed.
        assertTrue("addAll should return true when elements are added", changed);
        // The list should now contain the original elements followed by the new ones.
        assertThat(list, contains(1, 2, 3, 4, 5));
        assertEquals(5, list.size());

        // Add an empty collection.
        boolean unchanged = list.addAll(Collections.emptyList());

        // The method should report no change.
        assertFalse("addAll should return false when the collection is empty", unchanged);
        // The list must remain unchanged.
        assertThat(list, contains(1, 2, 3, 4, 5));
        assertEquals(5, list.size());
    }
}
