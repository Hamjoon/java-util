package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_comparator_1_SBTest {

    @Test
    public void testComparator() {
        // ---- Test with an explicit comparator (reverse order) ----
        Comparator<String> reverseComparator = Comparator.<String>reverseOrder();
        // Use a concurrent set that preserves the comparator (ConcurrentSkipListSet)
        NavigableSet<String> originalWithComparator = new ConcurrentSkipListSet<>(reverseComparator);
        originalWithComparator.add("a");
        originalWithComparator.add("b");

        ConcurrentNavigableSetNullSafe<String> wrapperWithComparator =
                new ConcurrentNavigableSetNullSafe<>(originalWithComparator);

        // The wrapper should return the same comparator instance it was given.
        assertSame("Comparator should be the same instance as the original set's comparator",
                reverseComparator, wrapperWithComparator.comparator());

        // ---- Test with a set that uses natural ordering (no explicit comparator) ----
        NavigableSet<Integer> naturalSet = new ConcurrentSkipListSet<>();
        naturalSet.add(1);
        naturalSet.add(2);

        ConcurrentNavigableSetNullSafe<Integer> wrapperNatural =
                new ConcurrentNavigableSetNullSafe<>(naturalSet);

        // For natural ordering the comparator is null.
        assertNull("Comparator should be null when the underlying set uses natural ordering",
                wrapperNatural.comparator());
    }
}
