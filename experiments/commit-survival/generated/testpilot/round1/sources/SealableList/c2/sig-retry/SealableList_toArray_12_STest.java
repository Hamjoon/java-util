package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SealableList_toArray_12_STest {

    @Test
    public void testToArray() {
        // Prepare a SealableList with known contents
        SealableList<String> list = new SealableList<String>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1. Exact‑size array: should be returned unchanged and filled with the list elements
        String[] exact = new String[3];
        String[] resultExact = list.toArray(exact);
        assertSame("Exact‑size array should be returned", exact, resultExact);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, resultExact);

        // 2. Larger array: should be returned unchanged, elements copied, and element at list size set to null
        String[] larger = new String[5];
        larger[3] = "shouldBeOverwritten";
        larger[4] = "remain";
        String[] resultLarger = list.toArray(larger);
        assertSame("Larger array should be returned", larger, resultLarger);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma", null, "remain"}, resultLarger);

        // 3. Smaller array: a new array of the correct runtime type should be allocated
        String[] smaller = new String[2];
        String[] resultSmaller = list.toArray(smaller);
        assertNotSame("Smaller array should not be returned", smaller, resultSmaller);
        assertEquals("Result array should have the same component type as the input array",
                     String.class, resultSmaller.getClass().getComponentType());
        assertEquals("Result array length should match the list size", 3, resultSmaller.length);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, resultSmaller);
    }
}
