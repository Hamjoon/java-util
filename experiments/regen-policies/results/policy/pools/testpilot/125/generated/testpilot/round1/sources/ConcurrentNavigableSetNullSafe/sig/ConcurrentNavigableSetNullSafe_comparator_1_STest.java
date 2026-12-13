package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#comparator()}.
 */
public class ConcurrentNavigableSetNullSafe_comparator_1_STest {

    @Test
    public void testComparator() {
        // 1. When a custom comparator is supplied, the same instance must be returned.
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> setWithComparator = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertSame("The comparator returned should be the same instance that was supplied",
                reverse, setWithComparator.comparator());

        // 2. When no comparator is supplied (natural ordering), the method must return null.
        ConcurrentNavigableSetNullSafe<Integer> setNatural = new ConcurrentNavigableSetNullSafe<>();
        assertNull("The comparator should be null for a set using natural ordering",
                setNatural.comparator());
    }
}
