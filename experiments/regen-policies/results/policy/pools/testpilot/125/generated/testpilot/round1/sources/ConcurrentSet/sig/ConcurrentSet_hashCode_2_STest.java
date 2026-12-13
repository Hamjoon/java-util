package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConcurrentSet#hashCode()}.
 */
public class ConcurrentSet_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Empty set should have hash code 0 (as defined by java.util.Set)
        ConcurrentSet<Integer> empty = new ConcurrentSet<>();
        assertEquals(0, empty.hashCode());

        // Populate a set and compare its hash code with a standard HashSet
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        Set<Integer> reference = new HashSet<>();
        reference.add(1);
        reference.add(2);
        reference.add(3);

        assertEquals("Hash code should match that of a regular Set with the same elements",
                reference.hashCode(), set.hashCode());

        // Order of insertion must not affect the hash code
        ConcurrentSet<Integer> setDifferentOrder = new ConcurrentSet<>();
        setDifferentOrder.add(3);
        setDifferentOrder.add(1);
        setDifferentOrder.add(2);
        assertEquals("Hash code must be independent of insertion order",
                set.hashCode(), setDifferentOrder.hashCode());

        // Changing the contents must change the hash code
        int oldHash = set.hashCode();
        set.add(4);
        assertNotEquals("Hash code should change when the set's contents change",
                oldHash, set.hashCode());
    }
}
