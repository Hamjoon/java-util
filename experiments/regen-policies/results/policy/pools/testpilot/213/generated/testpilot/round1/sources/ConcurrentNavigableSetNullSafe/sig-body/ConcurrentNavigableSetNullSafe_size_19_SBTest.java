package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#size()}.
 */
public class ConcurrentNavigableSetNullSafe_size_19_SBTest {

    @Test
    public void testSize() {
        // Test with a non‑empty set
        NavigableSet<Integer> numbers = new TreeSet<>();
        numbers.add(10);
        numbers.add(20);
        numbers.add(30);
        ConcurrentNavigableSetNullSafe<Integer> nonEmptyWrapper = new ConcurrentNavigableSetNullSafe<>(numbers);
        assertEquals("Size should reflect the number of elements in the underlying set", 3, nonEmptyWrapper.size());

        // Test with an empty set
        NavigableSet<String> empty = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> emptyWrapper = new ConcurrentNavigableSetNullSafe<>(empty);
        assertEquals("Size of an empty wrapper should be 0", 0, emptyWrapper.size());
    }
}
