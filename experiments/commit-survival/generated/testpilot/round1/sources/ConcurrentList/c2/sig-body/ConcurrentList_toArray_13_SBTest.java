package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_toArray_13_SBTest {

    @Test
    public void testToArray() {
        // Prepare a ConcurrentList with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1) toArray with a zero‑length array should allocate a new array of exact size
        String[] resultZero = list.toArray(new String[0]);
        assertNotNull("Resulting array must not be null", resultZero);
        assertEquals("Array length must match list size", 3, resultZero.length);
        assertArrayEquals("Array contents must match list order", new String[]{"alpha", "beta", "gamma"}, resultZero);

        // 2) toArray with a larger pre‑allocated array should reuse the supplied array,
        //    fill the elements, set the element after the last one to null,
        //    and leave any further slots untouched.
        String[] larger = new String[]{"X", "Y", "Z", "U", "V"};
        String[] returned = list.toArray(larger);
        // The same array instance must be returned
        assertSame("Should return the supplied array when it is large enough", larger, returned);
        // Verify the filled elements
        assertEquals("First element must be 'alpha'", "alpha", returned[0]);
        assertEquals("Second element must be 'beta'", "beta", returned[1]);
        assertEquals("Third element must be 'gamma'", "gamma", returned[2]);
        // The slot immediately after the last element must be null
        assertNull("Slot after last element must be null", returned[3]);
        // Slots beyond the null must retain their original values
        assertEquals("Slot beyond null must retain original value", "V", returned[4]);

        // 3) toArray with an Object[] should still work and produce an Object[] of correct size
        Object[] objArray = list.toArray(new Object[0]);
        assertNotNull("Object array must not be null", objArray);
        assertEquals("Object array length must match list size", 3, objArray.length);
        assertArrayEquals("Object array contents must match list order",
                new Object[]{"alpha", "beta", "gamma"}, objArray);
    }
}
