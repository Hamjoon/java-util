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

        // 2. Custom comparator – the wrapper must return the same comparator instance
        //    that was supplied to the underlying set.
        Comparator<String> reverseOrder = Collections.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> customSet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<String>(reverseOrder));
        assertSame("Comparator should be the same instance that was supplied to the underlying set",
                reverseOrder, customSet.comparator());
    }
}
