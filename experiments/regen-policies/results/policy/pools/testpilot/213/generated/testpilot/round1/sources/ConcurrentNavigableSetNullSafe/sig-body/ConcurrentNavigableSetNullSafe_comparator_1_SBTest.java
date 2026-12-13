package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.Comparator;
import java.util.NavigableSet;
import java.util.TreeSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_comparator_1_SBTest {

    @Test
    public void testComparator() {
        // ----- Scenario 1: underlying set has a custom comparator (descending order) -----
        Comparator<Integer> descending = (a, b) -> b.compareTo(a);
        NavigableSet<Integer> originalDesc = new TreeSet<>(descending);
        originalDesc.add(1);
        originalDesc.add(2);
        originalDesc.add(3);

        ConcurrentNavigableSetNullSafe<Integer> wrapperDesc = new ConcurrentNavigableSetNullSafe<>(originalDesc);

        Comparator<? super Integer> wrapperDescComp = wrapperDesc.comparator();
        assertNotNull("Comparator should not be null when the wrapped set supplies one", wrapperDescComp);
        // Verify that the comparator behaves like the original descending comparator
        assertTrue("Comparator should order 1 after 2 (descending)", wrapperDescComp.compare(1, 2) > 0);
        assertTrue("Comparator should order 3 before 2 (descending)", wrapperDescComp.compare(3, 2) < 0);
        assertEquals("Comparator should consider equal elements as equal", 0, wrapperDescComp.compare(5, 5));

        // ----- Scenario 2: underlying set uses natural ordering (no comparator) -----
        NavigableSet<Integer> originalNat = new TreeSet<>(); // natural ordering, comparator == null
        originalNat.add(10);
        originalNat.add(20);

        ConcurrentNavigableSetNullSafe<Integer> wrapperNat = new ConcurrentNavigableSetNullSafe<>(originalNat);

        Comparator<? super Integer> wrapperNatComp = wrapperNat.comparator();
        assertNull("Comparator should be null when the wrapped set uses natural ordering", wrapperNatComp);
    }
}
