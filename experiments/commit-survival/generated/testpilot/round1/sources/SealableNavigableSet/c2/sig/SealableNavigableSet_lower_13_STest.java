package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableSet_lower_13_STest {

    @Test
    public void testLower() {
        // Create a mutable SealableNavigableSet and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();
        set.add(1);
        set.add(3);
        set.add(5);

        // Verify lower(E) returns the greatest element strictly less than the given element
        assertEquals(Integer.valueOf(1), set.lower(3));   // 1 is the element lower than 3
        assertNull(set.lower(1));                         // no element lower than the smallest
        assertEquals(Integer.valueOf(3), set.lower(4)); // 3 is the greatest element < 4

        // Seal the set – it becomes read‑only but navigation methods must still work
        set.seal();
        assertEquals(Integer.valueOf(3), set.lower(5)); // still returns 3 after sealing

        // Passing null should result in a NullPointerException, matching NavigableSet contract
        try {
            set.lower(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
