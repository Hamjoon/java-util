package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Comparator;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_comparator_3_SBTest {

    @Test
    public void testComparator() {
        // Case 1: original map has a custom comparator
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentSkipListMap<Integer, String> originalWithComparator =
                new ConcurrentSkipListMap<>(reverse);
        ConcurrentNavigableMapNullSafe<Integer, String> wrapperWithComparator =
                new ConcurrentNavigableMapNullSafe<Integer, String>(originalWithComparator);

        // The wrapper should return the same comparator instance it received.
        assertSame("Comparator should be the original reverse order comparator",
                reverse, wrapperWithComparator.comparator());

        // Case 2: original map uses natural ordering (no explicit comparator)
        ConcurrentSkipListMap<Integer, String> originalNatural =
                new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> wrapperNatural =
                new ConcurrentNavigableMapNullSafe<Integer, String>(originalNatural);

        // The wrapper should return null when the underlying map has no comparator.
        assertNull("Comparator should be null when the underlying map uses natural ordering",
                wrapperNatural.comparator());
    }
}
