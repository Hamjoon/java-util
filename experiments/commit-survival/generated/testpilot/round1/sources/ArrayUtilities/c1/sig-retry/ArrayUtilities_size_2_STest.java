package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_size_2_STest {

    @Test
    public void testSizeValidInputs() {
        // null should be reported as size 0
        assertEquals(0, ArrayUtilities.size(null));

        // primitive array
        int[] intArray = {1, 2, 3};
        assertEquals(3, ArrayUtilities.size(intArray));

        // object array
        String[] strArray = {"a", "b"};
        assertEquals(2, ArrayUtilities.size(strArray));

        // Collection (ArrayList)
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        assertEquals(5, ArrayUtilities.size(list));

        // Map
        Map<String, String> map = new HashMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");
        assertEquals(2, ArrayUtilities.size(map));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSizeInvalidObject() {
        // Non‑array, non‑collection, non‑map object should throw IllegalArgumentException
        Object plainObject = new Object();
        ArrayUtilities.size(plainObject);
    }
}
