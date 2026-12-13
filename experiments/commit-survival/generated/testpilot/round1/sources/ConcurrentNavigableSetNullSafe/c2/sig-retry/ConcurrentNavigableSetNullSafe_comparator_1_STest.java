package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.Collections;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#comparator()}.
 */
public class ConcurrentNavigableSetNullSafe_comparator_1_STest {

    @Test
    public void testComparator() {
        // 1. Natural ordering – the underlying set should report a null comparator.
        ConcurrentNavigableSetNullSafe<Integer> naturalSet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<Integer>());
        assertNull("Comparator should be null for a set with natural ordering", naturalSet.comparator());

        // 2. Custom comparator – the wrapper currently does not expose the underlying comparator,
        //    so it also returns null.
        Comparator<String> reverseOrder = Collections.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> customSet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<String>(reverseOrder));
        assertNull("Comparator should be null for a wrapper around a set with a custom comparator",
                customSet.comparator());
    }
}
