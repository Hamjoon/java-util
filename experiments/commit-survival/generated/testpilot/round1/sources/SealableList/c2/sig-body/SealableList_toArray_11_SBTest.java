package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_toArray_11_SBTest {

    @Test
    public void testToArray() {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // First call to toArray()
        Object[] firstArray = list.toArray();

        // Verify size and order
        assertEquals("Array length should match list size", 3, firstArray.length);
        assertEquals("First element should be 'alpha'", "alpha", firstArray[0]);
        assertEquals("Second element should be 'beta'", "beta", firstArray[1]);
        assertEquals("Third element should be 'gamma'", "gamma", firstArray[2]);

        // Ensure the returned array is a copy, not the internal storage
        firstArray[0] = "delta";
        assertEquals("Modifying the array must not affect the list",
                "alpha", list.get(0));

        // Seal the list and call toArray() again
        list.seal();
        Object[] secondArray = list.toArray();

        // Verify that sealing does not change the array contents
        assertArrayEquals("Array after sealing should be identical to before",
                new Object[]{"alpha", "beta", "gamma"}, secondArray);

        // Ensure a new array instance is returned each time
        assertNotSame("Each call to toArray() should return a new array instance",
                firstArray, secondArray);
    }
}
