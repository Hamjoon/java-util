package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_comparator_3_SBTest {

    @Test
    public void testComparator() {
        // Scenario 1: underlying map has a custom comparator
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentSkipListMap<String, Integer> originalWithComp = new ConcurrentSkipListMap<>(reverse);
        ConcurrentNavigableMapNullSafe<String, Integer> safeWithComp = new ConcurrentNavigableMapNullSafe<>(originalWithComp);
        assertSame("Comparator should be the same instance as the original map's comparator", reverse, safeWithComp.comparator());

        // Scenario 2: underlying map uses natural ordering (null comparator)
        ConcurrentSkipListMap<String, Integer> originalNatural = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<String, Integer> safeNatural = new ConcurrentNavigableMapNullSafe<>(originalNatural);
        assertNull("Comparator should be null when the original map uses natural ordering", safeNatural.comparator());
    }
}
