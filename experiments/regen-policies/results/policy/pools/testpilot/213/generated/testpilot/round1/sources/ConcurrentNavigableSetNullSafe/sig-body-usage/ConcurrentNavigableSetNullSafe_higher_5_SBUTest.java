package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#higher(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_higher_5_SBUTest {

    @Test
    public void testHigher() {
        // Arrange: create a set that contains null and several integers
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        set.add(1);
        set.add(3);
        set.add(5);

        // Act & Assert: normal higher lookup for an existing element
        assertEquals(Integer.valueOf(5), set.higher(3));

        // Act & Assert: higher for a value that is not present – should return the next greater element
        assertEquals(Integer.valueOf(3), set.higher(2));

        // Act & Assert: higher for null – null is masked internally, so the next element should be the smallest non‑null
        assertEquals(Integer.valueOf(1), set.higher(null));

        // Act & Assert: when there is no higher element the method must return null
        assertNull(set.higher(5));

        // Additional sanity check using Hamcrest matcher
        assertThat(set.higher(0), Matchers.equalTo(1));
    }
}
