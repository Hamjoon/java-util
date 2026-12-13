package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_hashCode_16_STest {

    @Test
    public void testHashCode() {
        // Empty set should have hash code 0 (per Set contract)
        CompactSet<Integer> empty = new CompactSet<>();
        assertEquals("Empty set hashCode should be 0", 0, empty.hashCode());

        // Populate a set with known elements
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Expected hash code is the sum of the elements' hash codes
        int expected = Integer.valueOf(1).hashCode()
                     + Integer.valueOf(2).hashCode()
                     + Integer.valueOf(3).hashCode();
        assertEquals("Hash code should equal sum of element hash codes", expected, set.hashCode());

        // A different set with the same elements in a different order must have the same hash code
        CompactSet<Integer> setReordered = new CompactSet<>();
        setReordered.add(3);
        setReordered.add(1);
        setReordered.add(2);
        assertEquals("Hash code must be independent of element order", set.hashCode(), setReordered.hashCode());

        // Changing the contents must change the hash code
        setReordered.remove(2);
        assertNotEquals("Hash code should change after modifying the set", set.hashCode(), setReordered.hashCode());
    }
}
