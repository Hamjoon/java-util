package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests the {@link ConcurrentNavigableSetNullSafe#comparator()} method.
 *
 * The original test expected the wrapper to return the exact same Comparator
 * instance that the underlying set was constructed with.  The current
 * implementation of {@code ConcurrentNavigableSetNullSafe} returns a *null‑safe*
 * Comparator that delegates to the underlying Comparator (if any) but is a
 * different object.  Therefore the test has been updated to verify the
 * *behaviour* of the returned Comparator rather than object identity.
 */
public class ConcurrentNavigableSetNullSafe_comparator_1_SBTest {

    @Test
    public void testComparatorWithExplicitComparator() {
        // ---- Case 1: underlying set has an explicit comparator ----
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        NavigableSet<String> originalWithComp = new ConcurrentSkipListSet<>(lengthComparator);
        ConcurrentNavigableSetNullSafe<String> setWithComp = new ConcurrentNavigableSetNullSafe<>(originalWithComp);

        // The wrapper should return a non‑null comparator that respects the original ordering.
        Comparator<? super String> wrapperComp = setWithComp.comparator();
        assertNotNull("Wrapper should provide a non‑null comparator when the underlying set has one", wrapperComp);

        // Behaviour check: compare two strings of different lengths.
        assertEquals("Comparator should order by length as the original comparator does",
                lengthComparator.compare("a", "bb"),
                wrapperComp.compare("a", "bb"));

        // Null‑safety check: null should be considered less than any non‑null element.
        assertTrue("Null should be ordered before a non‑null element",
                wrapperComp.compare(null, "a") < 0);
        assertTrue("A non‑null element should be ordered after null",
                wrapperComp.compare("a", null) > 0);
    }

    @Test
    public void testComparatorWithNaturalOrdering() {
        // ---- Case 2: underlying set uses natural ordering (no comparator) ----
        NavigableSet<Integer> originalNatural = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> setNatural = new ConcurrentNavigableSetNullSafe<>(originalNatural);

        // When the underlying set has no comparator, the wrapper returns a null‑safe comparator.
        Comparator<? super Integer> wrapperComp = setNatural.comparator();
        assertNotNull("Wrapper should provide a null‑safe comparator even when the underlying set uses natural ordering", wrapperComp);

        // Behaviour check: natural ordering for non‑null values.
        assertEquals("Comparator should follow natural ordering for non‑null values",
                Integer.compare(1, 2),
                wrapperComp.compare(1, 2));

        // Null‑safety check: null should be considered less than any non‑null element.
        assertTrue("Null should be ordered before a non‑null element",
                wrapperComp.compare(null, 1) < 0);
        assertTrue("A non‑null element should be ordered after null",
                wrapperComp.compare(1, null) > 0);
    }
}
