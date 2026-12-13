package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ConcurrentList_toArray_13_STest {

    @Test
    public void testToArray() {
        // Prepare a ConcurrentList with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);
        Integer[] expected = new Integer[]{10, 20, 30};

        // 1) Array of exact size – should be returned unchanged and contain the elements
        Integer[] exact = new Integer[3];
        Integer[] exactResult = list.toArray(exact);
        assertSame("Exact‑size array should be returned", exact, exactResult);
        assertArrayEquals("Exact‑size array should contain list elements", expected, exactResult);

        // 2) Array larger than the list – should be returned unchanged,
        //    element at list.size() must be set to null, rest unchanged
        Integer[] larger = new Integer[5];
        // fill with sentinel values to ensure they stay untouched after the null terminator
        Arrays.fill(larger, -1);
        Integer[] largerResult = list.toArray(larger);
        assertSame("Larger array should be returned", larger, largerResult);
        assertArrayEquals("First three positions must match list elements",
                expected, Arrays.copyOf(largerResult, 3));
        assertNull("Element immediately after the last should be null", largerResult[3]);
        // the remaining positions should retain their original sentinel values
        assertEquals("Sentinel value should remain after null terminator", Integer.valueOf(-1), largerResult[4]);

        // 3) Array smaller than the list – a new array of the correct size must be created
        Integer[] smaller = new Integer[2];
        Integer[] smallerResult = list.toArray(smaller);
        assertNotSame("Smaller array should NOT be returned", smaller, smallerResult);
        assertArrayEquals("New array must contain list elements", expected, smallerResult);
        // also verify the runtime type matches the component type of the supplied array
        assertEquals("Component type of returned array must match supplied array type",
                smaller.getClass().getComponentType(),
                smallerResult.getClass().getComponentType());
    }
}
