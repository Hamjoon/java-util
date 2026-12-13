package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

public class SealableNavigableSet_higher_16_SBTest {

    @Test
    public void testHigher() {
        // Create a SealableNavigableSet with natural ordering
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());

        // Populate the set
        set.add(1);
        set.add(3);
        set.add(5);

        // Basic higher() behavior
        assertEquals(Integer.valueOf(3), set.higher(1));
        assertEquals(Integer.valueOf(5), set.higher(3));
        assertNull(set.higher(5));          // no element greater than 5
        assertNull(set.higher(6));          // element outside the range

        // higher() after sealing – should still return correct values
        set.seal();
        assertEquals(Integer.valueOf(3), set.higher(1));
        assertEquals(Integer.valueOf(5), set.higher(3));
        assertNull(set.higher(5));

        // higher(null) should behave like TreeSet – NPE for natural ordering
        try {
            set.higher(null);
            fail("Expected NullPointerException when calling higher(null)");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
