package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_13_SBTest {

    @Test
    public void testToArray() {
        // Create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1. toArray with a zero‑length array – should allocate a new array of the correct runtime type
        String[] zeroLength = new String[0];
        String[] resultFromZero = list.toArray(zeroLength);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, resultFromZero);
        assertEquals(String[].class, resultFromZero.getClass());

        // 2. toArray with a pre‑sized array that is larger than the list – should return the same array,
        //    fill the used slots, and set the element after the last to null
        String[] larger = new String[5];
        String[] resultFromLarger = list.toArray(larger);
        assertSame("Should return the supplied array when it is large enough", larger, resultFromLarger);
        assertEquals("alpha", resultFromLarger[0]);
        assertEquals("beta",  resultFromLarger[1]);
        assertEquals("gamma", resultFromLarger[2]);
        assertNull("Element after the last should be null", resultFromLarger[3]);
        assertNull("Trailing elements should remain null", resultFromLarger[4]);

        // 3. Ensure the returned array is a snapshot – further modifications to the list must not affect it
        list.add("delta");
        assertEquals("List size should now be 4", 4, list.size());
        // The previously obtained array must still contain only the original three elements
        assertEquals("alpha", resultFromLarger[0]);
        assertEquals("beta",  resultFromLarger[1]);
        assertEquals("gamma", resultFromLarger[2]);
        assertNull("The null sentinel must still be present", resultFromLarger[3]);
    }
}
