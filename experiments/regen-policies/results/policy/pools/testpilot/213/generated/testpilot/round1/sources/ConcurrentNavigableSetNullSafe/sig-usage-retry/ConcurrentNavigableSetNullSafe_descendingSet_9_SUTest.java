package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#descendingSet()}.
 */
public class ConcurrentNavigableSetNullSafe_descendingSet_9_SUTest {

    @Test
    public void testDescendingSet() {
        // Arrange: create a null‑safe concurrent navigable set and populate it.
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("A", "B", "C", null));

        // Act: obtain the descending view.
        NavigableSet<String> descending = set.descendingSet();

        // Assert 1 – the descending view contains the same elements as the original.
        assertEquals(set.size(), descending.size());
        assertTrue(descending.containsAll(set));
        assertTrue(set.containsAll(descending));

        // Assert 2 – iteration order of the descending view is null first, then C, B, A.
        Iterator<String> it = descending.iterator();
        List<String> actualOrder = Arrays.asList(it.next(), it.next(), it.next(), it.next());
        List<String> expectedOrder = Arrays.asList(null, "C", "B", "A");
        assertThat(actualOrder, Matchers.contains(expectedOrder.toArray()));

        // Assert 3 – a second call to descendingSet() returns a view that is equal to the original set.
        NavigableSet<String> doubleDesc = descending.descendingSet();
        // The implementation may return a new view rather than the original instance,
        // so we compare by equality rather than identity.
        assertEquals(set, doubleDesc);
        assertThat(doubleDesc, Matchers.contains("A", "B", "C", null));

        // Assert 4 – modifications through the descending view are reflected in the original set.
        descending.remove(null);
        assertFalse(set.contains(null));
        assertFalse(descending.contains(null));
        descending.add(null);
        assertTrue(set.contains(null));
        assertTrue(descending.contains(null));
    }
}
