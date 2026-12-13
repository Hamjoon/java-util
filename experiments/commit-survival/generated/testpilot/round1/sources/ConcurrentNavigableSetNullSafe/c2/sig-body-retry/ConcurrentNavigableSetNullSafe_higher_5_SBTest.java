package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#higher(Object)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>When the argument is {@code null}, the method returns {@code null}
 *       (the current implementation treats {@code null} as an invalid argument).</li>
 *   <li>When the argument is a present element, the method returns the next higher element.</li>
 *   <li>When there is no higher element, the method returns {@code null}.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_higher_5_SBTest {

    @Test
    public void testHigher() {
        // Create a backing NavigableSet with a natural ordering.
        NavigableSet<Integer> backingSet = new TreeSet<>();
        // Populate the set with a known sequence.
        backingSet.add(1);
        backingSet.add(2);
        backingSet.add(3);

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // 1. higher(null) should return null (the implementation does not treat null as “first()”).
        Integer higherThanNull = nullSafeSet.higher(null);
        assertNull("higher(null) should return null for a null argument", higherThanNull);

        // 2. higher(1) should return 2.
        Integer higherThanOne = nullSafeSet.higher(1);
        assertEquals("higher(1) should return 2", Integer.valueOf(2), higherThanOne);

        // 3. higher(2) should return 3.
        Integer higherThanTwo = nullSafeSet.higher(2);
        assertEquals("higher(2) should return 3", Integer.valueOf(3), higherThanTwo);

        // 4. higher(3) should return null because 3 is the greatest element.
        Integer higherThanThree = nullSafeSet.higher(3);
        assertNull("higher(3) should return null when no greater element exists", higherThanThree);
    }
}
