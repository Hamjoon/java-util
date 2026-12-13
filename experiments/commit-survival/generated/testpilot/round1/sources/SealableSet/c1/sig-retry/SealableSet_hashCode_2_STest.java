package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create two sets with the same elements added in different order
        SealableSet<Integer> set1 = new SealableSet<Integer>();
        set1.add(1);
        set1.add(2);

        SealableSet<Integer> set2 = new SealableSet<Integer>();
        set2.add(2);
        set2.add(1);

        // hashCode should be order‑independent and equal for equal contents
        assertEquals("Hash codes should match for sets with same elements",
                     set1.hashCode(), set2.hashCode());

        // Changing the content of a set must change its hashCode
        int hashBefore = set1.hashCode();
        set1.add(3);
        int hashAfter = set1.hashCode();
        assertNotEquals("Hash code should change when the set content changes",
                        hashBefore, hashAfter);
    }
}
