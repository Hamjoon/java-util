package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;

public class SealableNavigableSet_comparator_8_STest {

    @Test
    public void testComparator() {
        // Case 1: natural ordering – comparator should be null
        SealableNavigableSet<Integer> naturalSet = new SealableNavigableSet<Integer>();
        assertNull("Comparator should be null when the set uses natural ordering", naturalSet.comparator());

        // Case 2: custom comparator – comparator should be the same instance supplied
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        SealableNavigableSet<Integer> customSet = new SealableNavigableSet<Integer>(reverse);
        assertSame("Comparator should be the same instance that was provided to the constructor",
                reverse, customSet.comparator());

        // Additional sanity check: the set respects the supplied comparator
        customSet.add(1);
        customSet.add(3);
        customSet.add(2);
        // With reverse order, first (lowest) element should be the greatest value
        assertEquals("First element should be the greatest value according to reverse comparator",
                Integer.valueOf(3), customSet.first());
        // And last element should be the smallest value
        assertEquals("Last element should be the smallest value according to reverse comparator",
                Integer.valueOf(1), customSet.last());
    }
}
