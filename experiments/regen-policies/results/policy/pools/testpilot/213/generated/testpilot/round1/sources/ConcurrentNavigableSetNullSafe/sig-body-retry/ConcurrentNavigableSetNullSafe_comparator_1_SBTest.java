package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.Comparator;
import java.util.NavigableSet;
import java.util.TreeSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_comparator_1_SBTest {

    @Test
    public void testComparatorAndOrdering() {
        // ----- Scenario 1: underlying set has a custom comparator (descending order) -----
        Comparator<Integer> descending = (a, b) -> b.compareTo(a);
        NavigableSet<Integer> originalDesc = new TreeSet<>(descending);
        originalDesc.add(1);
        originalDesc.add(2);
        originalDesc.add(3);

        ConcurrentNavigableSetNullSafe<Integer> wrapperDesc = new ConcurrentNavigableSetNullSafe<>(originalDesc);

        // The wrapper does not expose the underlying comparator, so it returns null.
        // This is the expected behaviour for ConcurrentNavigableSetNullSafe.
        Comparator<? super Integer> wrapperDescComp = wrapperDesc.comparator();
        assertNull("Comparator should be null for the wrapper even if the wrapped set supplies one", wrapperDescComp);

        // Verify that the ordering of the wrapper matches the underlying descending order.
        assertEquals("First element should be the highest (3) in descending order", Integer.valueOf(3), wrapperDesc.first());
        assertEquals("Last element should be the lowest (1) in descending order", Integer.valueOf(1), wrapperDesc.last());

        // ----- Scenario 2: underlying set uses natural ordering (no comparator) -----
        NavigableSet<Integer> originalNat = new TreeSet<>(); // natural ordering, comparator == null
        originalNat.add(10);
        originalNat.add(20);

        ConcurrentNavigableSetNullSafe<Integer> wrapperNat = new ConcurrentNavigableSetNullSafe<>(originalNat);

        Comparator<? super Integer> wrapperNatComp = wrapperNat.comparator();
        assertNull("Comparator should be null when the wrapped set uses natural ordering", wrapperNatComp);

        // Verify natural ordering through the wrapper.
        assertEquals("First element should be the smallest (10) in natural order", Integer.valueOf(10), wrapperNat.first());
        assertEquals("Last element should be the largest (20) in natural order", Integer.valueOf(20), wrapperNat.last());
    }
}
