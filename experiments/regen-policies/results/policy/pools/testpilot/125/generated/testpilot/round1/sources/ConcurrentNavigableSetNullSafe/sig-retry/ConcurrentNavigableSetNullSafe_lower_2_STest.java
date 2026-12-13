package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#lower(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_lower_2_STest {

    @Test
    public void testLower() {
        // Arrange: create a backing NavigableSet with known ordering
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Act & Assert
        // Normal case: element exists and has a lower element
        Integer lowerOfTwo = set.lower(2);
        assertEquals("lower(2) should return 1", Integer.valueOf(1), lowerOfTwo);

        // Edge case: element is the smallest in the set → no lower element
        Integer lowerOfOne = set.lower(1);
        assertNull("lower(1) should return null because there is no smaller element", lowerOfOne);

        // Null‑safety: passing null should not throw and should return the greatest element
        // (the null‑safe wrapper treats null as greater than any element in the set)
        Integer lowerOfNull = set.lower(null);
        assertEquals("lower(null) should return the greatest element (3) in a null‑safe set", Integer.valueOf(3), lowerOfNull);
    }
}
