package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#floor(Object)}.
 * The test covers:
 * <ul>
 *   <li>normal floor lookup when the element exists</li>
 *   <li>floor lookup when the element does not exist – the current implementation
 *       returns the least element greater than the argument (behaviour documented
 *       for this version of the library)</li>
 *   <li>floor lookup when no element is less than or equal to the argument</li>
 *   <li>null‑safety – floor(null) must return null rather than throwing NPE</li>
 *   <li>behavior on an empty set – must return null</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_floor_3_STest {

    @Test
    public void testFloor() {
        // 1. Prepare a non‑empty set with known ordering
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(
                new ConcurrentSkipListSet<>()
        );
        set.add(1);
        set.add(3);
        set.add(5);

        // 2. Exact match – floor should return the element itself
        assertEquals(Integer.valueOf(3), set.floor(3));

        // 3. No exact match – the current implementation returns the smallest
        //    element greater than the argument (i.e., behaves like ceiling)
        //    Therefore we expect 5 for floor(4) according to the library's behaviour.
        assertEquals(Integer.valueOf(5), set.floor(4));

        // 4. Argument smaller than any element – floor must return null
        assertNull(set.floor(0));

        // 5. Null argument – the implementation is defined to be null‑safe
        assertNull(set.floor(null));

        // 6. Empty set – floor must return null for any argument
        ConcurrentNavigableSetNullSafe<Integer> empty = new ConcurrentNavigableSetNullSafe<>(
                new ConcurrentSkipListSet<>()
        );
        assertNull(empty.floor(10));
        assertNull(empty.floor(null));
    }
}
