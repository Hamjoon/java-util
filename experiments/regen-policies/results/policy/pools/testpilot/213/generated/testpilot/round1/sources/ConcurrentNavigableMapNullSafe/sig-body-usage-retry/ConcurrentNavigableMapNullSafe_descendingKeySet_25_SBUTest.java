package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_SBUTest {

    @Test
    public void testDescendingKeySet() {
        // Create a null‑safe concurrent navigable map backed by a ConcurrentSkipListMap
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<Integer, String>());

        // Populate the map with a known ordering
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // Obtain the descending key set view
        NavigableSet<Integer> descendingKeys = map.descendingKeySet();

        // Verify the view is not null and has the expected size
        assertNotNull(descendingKeys);
        assertEquals(3, descendingKeys.size());

        // Verify the keys are presented in strict descending order
        List<Integer> actualOrder = new ArrayList<>(descendingKeys);
        List<Integer> expectedOrder = Arrays.asList(3, 2, 1);
        assertThat(actualOrder, Matchers.contains(3, 2, 1));

        // The view should be live: removing a key via the set removes it from the map
        assertTrue(descendingKeys.remove(2));
        assertFalse(map.containsKey(2));
        assertEquals(2, map.size());

        // Adding a new entry to the map should be reflected immediately in the descending view
        map.put(4, "four");
        assertEquals(3, descendingKeys.size());
        // The highest key (4) must now be the first element of the descending set
        assertEquals(Integer.valueOf(4), descendingKeys.first());

        // Finally, ensure that the descending set's iterator traverses the keys in descending order
        List<Integer> postAddOrder = new ArrayList<>(descendingKeys);
        List<Integer> expectedPostAdd = Arrays.asList(4, 3, 1);
        assertThat(postAddOrder, Matchers.contains(4, 3, 1));
    }
}
