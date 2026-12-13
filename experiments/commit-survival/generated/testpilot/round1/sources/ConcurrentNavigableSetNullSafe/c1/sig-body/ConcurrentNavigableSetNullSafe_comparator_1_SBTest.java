package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#comparator()}.
 */
public class ConcurrentNavigableSetNullSafe_comparator_1_SBTest {

    @Test
    public void testComparator() {
        // ---- Scenario 1: underlying set has an explicit comparator ----
        Comparator<Integer> reverseOrder = (a, b) -> b.compareTo(a);
        NavigableSet<Integer> originalWithComparator = new TreeSet<>(reverseOrder);
        originalWithComparator.add(1);
        originalWithComparator.add(2);
        originalWithComparator.add(3);

        ConcurrentNavigableSetNullSafe<Integer> wrapperWithComparator =
                new ConcurrentNavigableSetNullSafe<>(originalWithComparator);

        // The wrapper should expose the same comparator instance as the original set.
        assertSame("Comparator should be the same instance as the original set's comparator",
                originalWithComparator.comparator(),
                wrapperWithComparator.comparator());

        // ---- Scenario 2: underlying set uses natural ordering (no comparator) ----
        NavigableSet<String> naturalSet = new TreeSet<>(); // natural ordering, comparator == null
        naturalSet.add("a");
        naturalSet.add("b");

        ConcurrentNavigableSetNullSafe<String> wrapperNatural =
                new ConcurrentNavigableSetNullSafe<>(naturalSet);

        // The wrapper should return null when the underlying set has no comparator.
        assertNull("Comparator should be null when the underlying set uses natural ordering",
                wrapperNatural.comparator());
    }
}
