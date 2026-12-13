package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingMap()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingMap_26_STest {

    @Test
    public void testDescendingMap() {
        // Prepare a backing map with a known order
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Obtain the descending view
        ConcurrentNavigableMap<Integer, String> descending = safeMap.descendingMap();

        // The view must not be null
        assertNotNull("descendingMap() returned null", descending);

        // Verify the key order is the reverse of the natural order
        List<Integer> actualOrder = new ArrayList<>(descending.keySet());
        List<Integer> expectedOrder = Arrays.asList(3, 2, 1);
        assertEquals("Keys are not in descending order", expectedOrder, actualOrder);

        // Mutations on the descending view must affect the backing map
        descending.put(4, "d");
        assertEquals("Mutation via descendingMap() did not affect backing map",
                "d", backing.get(4));
        assertEquals("Mutation via descendingMap() not visible through the view",
                "d", descending.get(4));

        // Ensure the descending view reflects the new entry in the correct position
        List<Integer> updatedOrder = new ArrayList<>(descending.keySet());
        List<Integer> expectedUpdatedOrder = Arrays.asList(4, 3, 2, 1);
        assertEquals("Descending view order after insertion is incorrect",
                expectedUpdatedOrder, updatedOrder);
    }
}
