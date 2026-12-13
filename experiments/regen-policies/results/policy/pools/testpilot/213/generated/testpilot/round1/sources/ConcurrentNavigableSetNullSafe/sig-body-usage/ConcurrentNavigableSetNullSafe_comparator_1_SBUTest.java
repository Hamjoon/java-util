package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#comparator()}.
 */
public class ConcurrentNavigableSetNullSafe_comparator_1_SBUTest {

    @Test
    public void testComparator() {
        // ----- Scenario 1: custom comparator supplied -----
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> customSet = new ConcurrentNavigableSetNullSafe<>(reverse);

        // The comparator returned by the set should be the exact instance we passed in.
        assertSame("The comparator should be the same instance supplied to the constructor",
                reverse, customSet.comparator());

        // ----- Scenario 2: no comparator supplied (natural ordering) -----
        NavigableSet<String> naturalSet = new ConcurrentNavigableSetNullSafe<>();

        // For a set that relies on natural ordering, comparator() must return null.
        assertNull("When no comparator is supplied, comparator() should return null",
                naturalSet.comparator());
    }
}
