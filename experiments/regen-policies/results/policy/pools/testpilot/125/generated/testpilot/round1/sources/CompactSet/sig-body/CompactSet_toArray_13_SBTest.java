package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_toArray_13_SBTest {

    @Test
    public void testToArray() {
        // Prepare a CompactSet with a known insertion order
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1) Array of exact size – should be filled and returned unchanged
        String[] exact = new String[3];
        String[] resultExact = set.toArray(exact);
        assertSame("When the supplied array is exactly the right size, the same array should be returned",
                exact, resultExact);
        assertArrayEquals("Array contents must match the set's iteration order",
                new String[]{"alpha", "beta", "gamma"}, resultExact);

        // 2) Array larger than needed – should be filled, a null placed after the last element,
        //    and the original array returned
        String[] larger = new String[5];
        String[] resultLarger = set.toArray(larger);
        assertSame("When the supplied array is larger than needed, the same array should be returned",
                larger, resultLarger);
        assertEquals("alpha", resultLarger[0]);
        assertEquals("beta", resultLarger[1]);
        assertEquals("gamma", resultLarger[2]);
        assertNull("Element immediately after the last populated slot must be null", resultLarger[3]);

        // 3) Array smaller than needed – a new array of the same runtime type must be allocated
        String[] smaller = new String[2];
        String[] resultSmaller = set.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created",
                smaller, resultSmaller);
        assertArrayEquals("Newly created array must contain all elements in order",
                new String[]{"alpha", "beta", "gamma"}, resultSmaller);
    }
}
