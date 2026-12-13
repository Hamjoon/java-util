package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_higher_5_SBUTest {

    @Test
    public void testHigher() {
        // Arrange: create a null‑safe navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);

        // Act & Assert: verify the behaviour of higher(E)

        // Standard case – element present in the set
        assertEquals(Integer.valueOf(5), set.higher(3));

        // Element not present but between existing values
        assertEquals(Integer.valueOf(3), set.higher(2));

        // Null argument – the null‑safe implementation returns null because
        // there is no defined ordering for a null key.
        assertNull(set.higher(null));

        // No higher element – should return null
        assertNull(set.higher(5));
    }
}
