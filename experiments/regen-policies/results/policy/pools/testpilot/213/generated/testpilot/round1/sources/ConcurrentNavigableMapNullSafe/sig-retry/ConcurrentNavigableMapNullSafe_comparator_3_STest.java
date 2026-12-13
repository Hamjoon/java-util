package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.NavigableMap;
import java.util.TreeMap;

public class ConcurrentNavigableMapNullSafe_comparator_3_STest {

    @Test
    public void testComparator() {
        // Scenario 1: underlying map uses a custom comparator (reverse order)
        Comparator<String> reverseComparator = Comparator.reverseOrder();
        NavigableMap<String, Integer> reverseMap = new TreeMap<>(reverseComparator);
        // Explicitly specify the generic types for the wrapper constructor
        ConcurrentNavigableMapNullSafe<String, Integer> reverseWrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(reverseMap);
        // The wrapper should expose the same comparator instance
        assertSame("Comparator should be the same as the underlying map's comparator",
                reverseComparator, reverseWrapper.comparator());

        // Scenario 2: underlying map uses natural ordering (no explicit comparator)
        NavigableMap<Integer, String> naturalMap = new TreeMap<>();
        // Explicitly specify the generic types for the wrapper constructor
        ConcurrentNavigableMapNullSafe<Integer, String> naturalWrapper =
                new ConcurrentNavigableMapNullSafe<Integer, String>(naturalMap);
        // For natural ordering the comparator method should return null
        assertNull("Comparator should be null for natural ordering", naturalWrapper.comparator());
    }
}
