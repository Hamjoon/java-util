package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#first()}.
 */
public class ConcurrentNavigableSetNullSafe_first_17_STest {

    @Test
    public void testFirst() {
        // ----- non‑empty set -----
        ConcurrentSkipListSet<Integer> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add(5);
        backingSet.add(2);
        backingSet.add(9);

        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // The smallest element should be returned.
        Integer first = safeSet.first();
        assertEquals("The first element should be the smallest (2).", Integer.valueOf(2), first);

        // ----- empty set -----
        ConcurrentSkipListSet<Integer> emptyBacking = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> emptySafeSet = new ConcurrentNavigableSetNullSafe<>(emptyBacking);

        try {
            emptySafeSet.first();
            fail("Calling first() on an empty set should throw NoSuchElementException.");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}
