package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty SealableSet (raw type – the current implementation is not generic)
        SealableSet set = new SealableSet();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a few elements and verify the size reflects the additions
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals("Set should contain 3 elements after additions", 3, set.size());

        // Seal the set (prevent further modifications) and verify size stays the same
        ((Sealable) set).seal();
        assertEquals("Sealed set should retain its size", 3, set.size());

        // Attempt to add another element after sealing; size must remain unchanged
        try {
            set.add("delta");
            fail("Adding to a sealed set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // Expected – the set is sealed
        }
        assertEquals("Size must remain unchanged after a failed add on a sealed set", 3, set.size());
    }
}
