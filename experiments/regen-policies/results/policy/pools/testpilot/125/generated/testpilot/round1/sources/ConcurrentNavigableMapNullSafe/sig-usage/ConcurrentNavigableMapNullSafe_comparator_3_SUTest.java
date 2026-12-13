package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#comparator()}.
 */
public class ConcurrentNavigableMapNullSafe_comparator_3_SUTest {

    @Test
    public void testComparator() {
        // ---- 1. Map created with a custom comparator (reverse order) ----
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);

        // The comparator() method must return the exact instance we supplied.
        assertSame("Comparator should be the one supplied at construction", reverse, reverseMap.comparator());

        // Verify that the map respects the supplied comparator: firstKey should be the greatest element.
        reverseMap.put("A", 1);
        reverseMap.put("B", 2);
        reverseMap.put("C", 3);
        assertEquals("With reverse comparator, the first key should be the greatest (C)", "C", reverseMap.firstKey());

        // ---- 2. Map created with the default (natural ordering) constructor ----
        ConcurrentNavigableMapNullSafe<String, Integer> naturalMap = new ConcurrentNavigableMapNullSafe<>();

        // For a map that uses natural ordering, comparator() must return null (as per NavigableMap contract).
        assertNull("Comparator should be null when natural ordering is used", naturalMap.comparator());

        // Verify natural ordering works: firstKey should be the smallest element.
        naturalMap.put("A", 1);
        naturalMap.put("B", 2);
        naturalMap.put("C", 3);
        assertEquals("With natural ordering, the first key should be the smallest (A)", "A", naturalMap.firstKey());
    }
}
