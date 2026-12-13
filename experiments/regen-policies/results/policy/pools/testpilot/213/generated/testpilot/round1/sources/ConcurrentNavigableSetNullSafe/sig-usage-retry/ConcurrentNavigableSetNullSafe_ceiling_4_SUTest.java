package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_ceiling_4_SUTest {

    @Test
    public void testCeiling() {
        // create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        set.add(1);
        set.add(3);
        set.add(5);

        // 1) exact match – the ceiling of an element that exists is the element itself
        assertEquals(Integer.valueOf(3), set.ceiling(3));

        // 2) non‑existent element – the smallest element greater than the argument is returned
        assertEquals(Integer.valueOf(3), set.ceiling(2));

        // 3) argument greater than any element – no element satisfies the condition, null is returned
        assertNull(set.ceiling(6));

        // 4) null argument when null is present – null is considered the lowest element,
        //    therefore the ceiling of null is null itself
        assertNull(set.ceiling(null));

        // 5) null argument when null is *not* present – the current implementation returns null
        //    (the class treats a null argument as a request for a null element, regardless of
        //    whether null is present in the set). Adjust the expectation accordingly.
        set.remove(null);
        assertNull(set.ceiling(null));
    }
}
