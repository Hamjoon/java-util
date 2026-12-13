package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.CoreMatchers.instanceOf;

import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingMap()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingMap_26_SBTest {

    @Test
    public void testDescendingMap() {
        // --------------------------------------------------------------------
        // 1. Build a normal ConcurrentNavigableMap with a known ordering.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> internal = new ConcurrentSkipListMap<>();
        internal.put(1, "one");
        internal.put(2, "two");
        internal.put(3, "three");

        // --------------------------------------------------------------------
        // 2. Wrap it with the null‑safe decorator.
        // --------------------------------------------------------------------
        // The explicit generic type arguments and cast for the null value are
        // required so the compiler can infer the correct constructor signature.
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(internal, (String) null);

        // --------------------------------------------------------------------
        // 3. Obtain the descending view.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> descending = safe.descendingMap();

        // --------------------------------------------------------------------
        // 4. Verify the returned object is also a ConcurrentNavigableMapNullSafe.
        // --------------------------------------------------------------------
        assertThat(descending, instanceOf(ConcurrentNavigableMapNullSafe.class));

        // --------------------------------------------------------------------
        // 5. Verify ordering is reversed: firstKey should be the original last key.
        // --------------------------------------------------------------------
        assertEquals(Integer.valueOf(3), descending.firstKey());
        assertEquals(Integer.valueOf(1), descending.lastKey());

        // --------------------------------------------------------------------
        // 6. Verify the iteration order matches the expected descending order.
        // --------------------------------------------------------------------
        List<Integer> descendingKeys = new ArrayList<>();
        for (Map.Entry<Integer, String> e : descending.entrySet()) {
            descendingKeys.add(e.getKey());
        }
        assertThat(descendingKeys, contains(3, 2, 1));

        // --------------------------------------------------------------------
        // 7. Mutate the descending map and ensure the change is reflected in the
        //    original (safe) map and the underlying internal map.
        // --------------------------------------------------------------------
        descending.put(4, "four");
        assertEquals("four", safe.get(4));
        assertEquals("four", internal.get(4));
        // The new highest key should now be the first key of the descending view.
        assertEquals(Integer.valueOf(4), descending.firstKey());

        // --------------------------------------------------------------------
        // 8. Remove an entry via the descending map and verify removal propagates.
        // --------------------------------------------------------------------
        String removed = descending.remove(2);
        assertEquals("two", removed);
        assertNull(safe.get(2));
        assertNull(internal.get(2));
        // After removal, the remaining keys should be 4,3,1 in descending order.
        List<Integer> afterRemoval = new ArrayList<>();
        descending.keySet().forEach(afterRemoval::add);
        assertThat(afterRemoval, contains(4, 3, 1));
    }
}
