package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingMap()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingMap_26_STest {

    @Test
    public void testDescendingMap() {
        // Set up a backing ConcurrentSkipListMap with a known ordering.
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");

        // Wrap it with the null‑safe decorator.
        // Explicit generic type arguments are required for Java 7 compatibility.
        ConcurrentNavigableMapNullSafe<Integer, String> safe = new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Obtain the descending view.
        ConcurrentNavigableMap<Integer, String> descending = safe.descendingMap();
        assertNotNull("descendingMap() must not return null", descending);

        // Verify that the keys are presented in reverse order.
        List<Integer> keyOrder = new ArrayList<>(descending.keySet());
        assertThat("Keys should be in descending order", keyOrder, Matchers.contains(3, 2, 1));

        // Verify that modifications through the descending view affect the original map.
        descending.put(0, "z");
        assertEquals("Modification via descending map must be reflected in the backing map",
                     "z", backing.get(0));
        assertEquals("Modification via descending map must be reflected in the safe wrapper",
                     "z", safe.get(0));

        // Verify that the descending view also reflects the new entry in the correct order.
        List<Integer> updatedKeyOrder = new ArrayList<>(descending.keySet());
        assertThat("After insertion, keys should still be in descending order",
                     updatedKeyOrder, Matchers.contains(3, 2, 1, 0));
    }
}
