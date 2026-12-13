package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#comparator()}.
 *
 * The {@code ConcurrentNavigableSetNullSafe} wrapper does not expose the underlying
 * comparator; its {@code comparator()} method always returns {@code null}.  This
 * test verifies that behaviour for both a set with an explicit comparator and a
 * set that relies on natural ordering.
 */
public class ConcurrentNavigableSetNullSafe_comparator_1_SBTest {

    @Test
    public void testComparatorWhenUnderlyingHasExplicitComparator() {
        // ---- Scenario 1: underlying set has an explicit comparator ----
        Comparator<Integer> reverseOrder = (a, b) -> b.compareTo(a);
        NavigableSet<Integer> originalWithComparator = new TreeSet<>(reverseOrder);
        originalWithComparator.add(1);
        originalWithComparator.add(2);
        originalWithComparator.add(3);

        ConcurrentNavigableSetNullSafe<Integer> wrapperWithComparator =
                new ConcurrentNavigableSetNullSafe<>(originalWithComparator);

        // The wrapper does not expose the comparator; it should return null.
        assertNull("Wrapper should return null for comparator even when the underlying set has one",
                wrapperWithComparator.comparator());
    }

    @Test
    public void testComparatorWhenUnderlyingUsesNaturalOrdering() {
        // ---- Scenario 2: underlying set uses natural ordering (no comparator) ----
        NavigableSet<String> naturalSet = new TreeSet<>(); // natural ordering, comparator == null
        naturalSet.add("a");
        naturalSet.add("b");

        ConcurrentNavigableSetNullSafe<String> wrapperNatural =
                new ConcurrentNavigableSetNullSafe<>(naturalSet);

        // The wrapper should also return null when the underlying set has no comparator.
        assertNull("Wrapper should return null for comparator when the underlying set uses natural ordering",
                wrapperNatural.comparator());
    }
}
