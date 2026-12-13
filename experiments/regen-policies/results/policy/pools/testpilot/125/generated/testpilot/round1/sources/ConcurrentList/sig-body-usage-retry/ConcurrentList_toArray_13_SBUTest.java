package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class ConcurrentList_toArray_13_SBUTest {

    @Test
    public void testToArray() {
        // Prepare a ConcurrentList with known elements
        List<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1. Passing a zero‑length array should return a new array of the correct size
        String[] zeroLen = new String[0];
        String[] resultFromZero = list.toArray(zeroLen);
        assertNotSame("Should not return the supplied zero‑length array", zeroLen, resultFromZero);
        assertArrayEquals("Array contents must match list elements",
                new String[]{"alpha", "beta", "gamma"}, resultFromZero);
        assertEquals("Returned array must have the same runtime component type",
                String.class, resultFromZero.getClass().getComponentType());

        // 2. Passing an array of exact size should be filled and returned (same reference)
        String[] exactSize = new String[3];
        String[] resultExact = list.toArray(exactSize);
        assertSame("Should return the supplied array when it is large enough", exactSize, resultExact);
        assertArrayEquals("Array should contain the list elements",
                new String[]{"alpha", "beta", "gamma"}, resultExact);
        // No trailing null should be set because the array fits exactly
        assertNull("No extra slot should be set to null",
                resultExact.length > list.size() ? resultExact[list.size()] : null);

        // 3. Passing a larger array should be filled and the extra slot set to null
        String[] larger = new String[5];
        larger[3] = "shouldBeOverwritten";
        larger[4] = "alsoOverwritten";
        String[] resultLarger = list.toArray(larger);
        assertSame("Should return the supplied larger array", larger, resultLarger);
        assertArrayEquals("First three slots must contain list elements",
                new String[]{"alpha", "beta", "gamma", null, "alsoOverwritten"}, resultLarger);
        assertNull("Element immediately after the last list element must be null", resultLarger[3]);

        // 4. Modifying the returned array must not affect the original list
        resultFromZero[0] = "changed";
        assertEquals("List element should remain unchanged after array mutation",
                "alpha", list.get(0));

        // 5. Supplying an array of an incompatible type must throw ArrayStoreException
        // Use a raw reference to bypass generic compile‑time checks
        @SuppressWarnings("rawtypes")
        List rawList = list;
        try {
            rawList.toArray(new Integer[3]); // Integer[] cannot hold String values
            fail("Expected ArrayStoreException when array component type is incompatible");
        } catch (ArrayStoreException expected) {
            // expected path
        }
    }
}
