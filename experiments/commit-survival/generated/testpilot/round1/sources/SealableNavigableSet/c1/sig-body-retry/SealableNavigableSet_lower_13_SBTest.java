package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableSet_lower_13_SBTest {

    @Test
    public void testLower() {
        // Create a SealableNavigableSet of Integers and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(7);

        // Normal lower() behavior
        assertEquals(Integer.valueOf(5), set.lower(7));   // element just below 7
        assertEquals(Integer.valueOf(3), set.lower(5));   // element just below 5
        assertEquals(Integer.valueOf(1), set.lower(3));   // element just below 3
        assertNull(set.lower(1));                         // no element lower than the smallest
        assertNull(set.lower(0));                         // value smaller than any element

        // lower() should also work for values that are not present in the set
        assertEquals(Integer.valueOf(5), set.lower(6));   // 6 not present, lower is 5
        assertEquals(Integer.valueOf(3), set.lower(4));   // 4 not present, lower is 3

        // After sealing the set, lower() must still return the correct result
        ((Sealable) set).seal(); // make the set immutable via the Sealable interface
        assertEquals(Integer.valueOf(5), set.lower(7));
        assertEquals(Integer.valueOf(3), set.lower(5));
        assertNull(set.lower(1));
    }
}
