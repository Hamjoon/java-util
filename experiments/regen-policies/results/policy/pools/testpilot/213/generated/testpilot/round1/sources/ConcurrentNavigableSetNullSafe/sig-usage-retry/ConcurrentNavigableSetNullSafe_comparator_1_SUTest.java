package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;

public class ConcurrentNavigableSetNullSafe_comparator_1_SUTest {

    @Test
    public void testComparator() {
        // ----- Scenario 1: custom comparator (reverse order) -----
        // Use a comparator that can handle null values safely.
        Comparator<String> reverse = Comparator.nullsFirst(Comparator.reverseOrder());
        ConcurrentNavigableSetNullSafe<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);

        // The comparator returned should be the same instance we supplied
        assertSame("Comparator should be the one supplied at construction", reverse, reverseSet.comparator());

        // add elements including null
        reverseSet.add("B");
        reverseSet.add(null);
        reverseSet.add("A");

        // collect iteration order
        List<String> reverseOrder = new ArrayList<>();
        for (Iterator<String> it = reverseSet.iterator(); it.hasNext(); ) {
            reverseOrder.add(it.next());
        }

        // Expected order: null first, then descending natural order (B, A)
        List<String> expectedReverse = new ArrayList<>();
        expectedReverse.add(null);
        expectedReverse.add("B");
        expectedReverse.add("A");

        assertEquals("Iteration order with reverse comparator should match expected",
                     expectedReverse, reverseOrder);

        // ----- Scenario 2: natural ordering (no comparator supplied) -----
        ConcurrentNavigableSetNullSafe<String> naturalSet = new ConcurrentNavigableSetNullSafe<>();

        // comparator should be null for natural ordering
        assertNull("Comparator should be null when natural ordering is used", naturalSet.comparator());

        // add elements including null
        naturalSet.add("b");
        naturalSet.add(null);
        naturalSet.add("a");

        // collect iteration order
        List<String> naturalOrder = new ArrayList<>();
        for (Iterator<String> it = naturalSet.iterator(); it.hasNext(); ) {
            naturalOrder.add(it.next());
        }

        // Expected order: null first, then natural ascending order (a, b)
        List<String> expectedNatural = new ArrayList<>();
        expectedNatural.add(null);
        expectedNatural.add("a");
        expectedNatural.add("b");

        assertEquals("Iteration order with natural ordering should match expected",
                     expectedNatural, naturalOrder);
    }
}
