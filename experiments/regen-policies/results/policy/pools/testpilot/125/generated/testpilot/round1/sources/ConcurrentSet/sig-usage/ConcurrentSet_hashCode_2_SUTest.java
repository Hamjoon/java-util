package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_SUTest {

    @Test
    public void testHashCode() {
        // Empty sets should have the same hash code (typically 0)
        ConcurrentSet<Integer> set1 = new ConcurrentSet<>();
        ConcurrentSet<Integer> set2 = new ConcurrentSet<>();
        assertEquals("Empty sets should have hash code 0", 0, set1.hashCode());
        assertEquals("Two empty sets should be equal in hash code", set1.hashCode(), set2.hashCode());

        // Populate both sets with the same elements in different order
        set1.add(1);
        set1.add(2);
        set1.add(3);

        set2.add(3);
        set2.add(2);
        set2.add(1);

        int hash1 = set1.hashCode();
        int hash2 = set2.hashCode();

        // Hash codes must be equal for sets that are equal
        assertEquals("Sets with identical elements must have identical hash codes", hash1, hash2);

        // Hash code must be consistent across multiple invocations
        assertEquals("Hash code should be consistent across calls", hash1, set1.hashCode());

        // Changing the contents must change the hash code
        set2.add(4);
        assertNotEquals("Hash code should change when the set's contents change", set1.hashCode(), set2.hashCode());
    }
}
