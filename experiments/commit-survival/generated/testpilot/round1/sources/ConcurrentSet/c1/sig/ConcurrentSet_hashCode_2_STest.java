package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Empty sets should have a hash code of 0 and be equal to each other
        ConcurrentSet<Integer> set1 = new ConcurrentSet<>();
        ConcurrentSet<Integer> set2 = new ConcurrentSet<>();
        assertEquals(0, set1.hashCode());
        assertEquals(set1.hashCode(), set2.hashCode());

        // Adding the same elements in different order must yield the same hash code
        set1.add(1);
        set1.add(2);
        set2.add(2);
        set2.add(1);
        assertEquals(set1.hashCode(), set2.hashCode());

        // The hash code of a Set is defined as the sum of the hash codes of its elements
        int expected = Integer.valueOf(1).hashCode() + Integer.valueOf(2).hashCode();
        assertEquals(expected, set1.hashCode());

        // Changing the contents must change the hash code
        set2.add(3);
        assertNotEquals(set1.hashCode(), set2.hashCode());
    }
}
