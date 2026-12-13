package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#comparator()}.
 */
public class ConcurrentNavigableMapNullSafe_comparator_3_SBTest {

    @Test
    public void testComparator() {
        // ---- Scenario 1: underlying map has a custom comparator ----
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMap<String, Integer> originalWithComparator = new ConcurrentSkipListMap<>(reverse);
        // Explicitly specify the generic arguments to avoid diamond inference issues
        ConcurrentNavigableMapNullSafe<String, Integer> wrapperWithComparator =
                new ConcurrentNavigableMapNullSafe<String, Integer>(originalWithComparator);

        // The wrapper should expose the same comparator instance as the original map.
        assertSame("Comparator should be the same instance as the original map's comparator",
                reverse, wrapperWithComparator.comparator());

        // ---- Scenario 2: underlying map uses natural ordering (no comparator) ----
        ConcurrentNavigableMap<String, Integer> originalNatural = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<String, Integer> wrapperNatural =
                new ConcurrentNavigableMapNullSafe<String, Integer>(originalNatural);

        // When the original map has no comparator, the wrapper should return null.
        assertNull("Comparator should be null when the underlying map has natural ordering",
                wrapperNatural.comparator());
    }
}
