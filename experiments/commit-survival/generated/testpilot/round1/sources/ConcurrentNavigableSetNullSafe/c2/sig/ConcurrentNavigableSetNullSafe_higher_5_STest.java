package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;

public class ConcurrentNavigableSetNullSafe_higher_5_STest {

    @Test
    public void testHigher() {
        // Prepare a NavigableSet with a few distinct values
        NavigableSet<Integer> backingSet = new TreeSet<>();
        backingSet.add(1);
        backingSet.add(3);
        backingSet.add(5);
        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // 1. Element present in the set – should return the next higher element
        assertEquals(Integer.valueOf(5), set.higher(3));

        // 2. Element not present – should return the smallest element greater than the argument
        assertEquals(Integer.valueOf(5), set.higher(4));

        // 3. Argument equal to the greatest element – should return null
        assertNull(set.higher(5));

        // 4. Argument greater than any element – should return null
        assertNull(set.higher(10));

        // 5. Null argument – null‑safe contract dictates a null result rather than NPE
        assertNull(set.higher(null));
    }
}
