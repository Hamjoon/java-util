package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_size_1_SBTest {

    @Test
    public void testSize() {
        // Empty set – size should be 0
        CompactSet<Integer> set = new CompactSet<>();
        assertEquals("Empty CompactSet should have size 0", 0, set.size());

        // Add a few distinct elements – still using the compact array representation
        for (int i = 0; i < 10; i++) {
            set.add(i);
        }
        assertEquals("CompactSet with 10 distinct elements should report size 10", 10, set.size());

        // Adding duplicates must not change the size
        for (int i = 0; i < 5; i++) {
            set.add(i); // duplicate values
        }
        assertEquals("Adding duplicate elements must not increase size", 10, set.size());

        // Add many more elements to force the internal representation to switch to a Set
        for (int i = 10; i < 30; i++) {
            set.add(i);
        }
        assertEquals("CompactSet after adding up to 30 distinct elements should report size 30", 30, set.size());
    }
}
