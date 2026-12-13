package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_STest {

    @Test
    public void testDescendingKeySet() {
        // Create a concrete ConcurrentNavigableMap and wrap it with the null‑safe wrapper.
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        // Explicit generic type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // Populate the map with a known ordering.
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // Obtain the descending key set view.
        NavigableSet<Integer> descending = map.descendingKeySet();

        // The view must present the keys in reverse natural order.
        assertThat(descending, contains(3, 2, 1));

        // The view is live – removing a key from it removes the entry from the map.
        assertTrue(descending.remove(2));
        assertFalse(map.containsKey(2));
        assertThat(descending, contains(3, 1));

        // Adding a new entry to the map must be reflected in the descending view.
        map.put(4, "four");
        assertTrue(descending.contains(4));
        // In a descending view the highest key is the first element.
        assertThat(descending.first(), is(4));

        // The descending view should still be ordered correctly after modifications.
        assertThat(descending, contains(4, 3, 1));
    }
}
