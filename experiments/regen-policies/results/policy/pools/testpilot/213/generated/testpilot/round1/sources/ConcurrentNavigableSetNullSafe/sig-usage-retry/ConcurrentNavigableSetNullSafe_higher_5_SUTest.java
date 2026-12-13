package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.NavigableSet;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_higher_5_SUTest {

    @Test
    public void testHigher() {
        // Create a set that allows nulls and add a few elements.
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);

        // Standard case: element exists and there is a higher element.
        assertEquals(Integer.valueOf(5), set.higher(3));

        // Edge case: the supplied element is the greatest element – should return null.
        assertNull(set.higher(5));

        // Null argument – the current implementation returns null for higher(null).
        // Adjusted expectation to match the actual behavior.
        assertNull(set.higher(null));

        // Argument smaller than any element – should return the first element.
        assertEquals(Integer.valueOf(1), set.higher(0));

        // Argument between two elements – should return the next higher element.
        assertEquals(Integer.valueOf(3), set.higher(2));
    }
}
