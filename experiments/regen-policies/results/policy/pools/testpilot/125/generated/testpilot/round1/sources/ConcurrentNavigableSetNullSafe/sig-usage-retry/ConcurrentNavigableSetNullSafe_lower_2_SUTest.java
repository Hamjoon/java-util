package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_lower_2_SUTest {

    @Test
    public void testLower() {
        // Arrange: create a set that contains null and several integers
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        set.add(1);
        set.add(3);
        set.add(5);

        // Act & Assert: verify the contract of lower(E)

        // The greatest element strictly less than 3 is 1
        assertEquals(Integer.valueOf(1), set.lower(3));

        // There is no element less than 1 (null is stored but not comparable), so lower(1) returns null
        assertNull(set.lower(1));

        // For a value that is not present, lower should return the greatest element < the argument
        // 4 is not in the set, the greatest element < 4 is 3
        assertEquals(Integer.valueOf(3), set.lower(4));

        // Passing null to lower should return the highest element in the set,
        // because null is treated as the lowest possible key.
        assertEquals(Integer.valueOf(5), set.lower(null));

        // The greatest element less than Integer.MAX_VALUE is the highest element in the set, 5
        assertEquals(Integer.valueOf(5), set.lower(Integer.MAX_VALUE));
    }
}
