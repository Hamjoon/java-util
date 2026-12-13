package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_hashCode_15_STest {

    @Test
    public void testHashCode() {
        // Empty set should have hash code 0
        CompactSet<Integer> empty = new CompactSet<>();
        assertEquals("Empty set hashCode should be 0", 0, empty.hashCode());

        // Populate first set
        CompactSet<Integer> set1 = new CompactSet<>();
        set1.add(1);
        set1.add(2);
        set1.add(3);

        // Expected hash code per Set contract: sum of element hash codes
        int expectedHash = Integer.valueOf(1).hashCode()
                         + Integer.valueOf(2).hashCode()
                         + Integer.valueOf(3).hashCode();
        assertEquals("Hash code should equal sum of element hash codes", expectedHash, set1.hashCode());

        // Populate second set with same elements in different order
        CompactSet<Integer> set2 = new CompactSet<>();
        set2.add(3);
        set2.add(1);
        set2.add(2);

        // Hash codes of equal sets must be equal regardless of insertion order
        assertEquals("Hash codes of equal sets must match", set1.hashCode(), set2.hashCode());

        // Modify set1 and ensure hash code changes accordingly
        set1.remove(2);
        int expectedAfterRemoval = Integer.valueOf(1).hashCode()
                                    + Integer.valueOf(3).hashCode();
        assertEquals("Hash code should reflect removal of an element", expectedAfterRemoval, set1.hashCode());

        // Ensure that after removal, hash codes diverge
        assertNotEquals("Hash codes should differ after mutation", set1.hashCode(), set2.hashCode());
    }
}
