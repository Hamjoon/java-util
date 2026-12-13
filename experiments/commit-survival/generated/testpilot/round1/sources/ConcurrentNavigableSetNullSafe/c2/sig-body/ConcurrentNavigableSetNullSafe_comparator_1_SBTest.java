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
        // ---- Case 1: underlying set has an explicit comparator ----
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        NavigableSet<String> originalWithComp = new ConcurrentSkipListSet<>(lengthComparator);
        ConcurrentNavigableSetNullSafe<String> setWithComp = new ConcurrentNavigableSetNullSafe<>(originalWithComp);

        // The wrapper should return the same comparator instance it received from the original set.
        assertSame(
                "Comparator should be the same instance as the original set's comparator",
                lengthComparator,
                setWithComp.comparator()
        );

        // ---- Case 2: underlying set uses natural ordering (no comparator) ----
        NavigableSet<Integer> originalNatural = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> setNatural = new ConcurrentNavigableSetNullSafe<>(originalNatural);

        // When the underlying set has no comparator, the wrapper should also return null.
        assertNull(
                "Comparator should be null when the underlying set uses natural ordering",
                setNatural.comparator()
        );
    }
}
