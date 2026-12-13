package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_lastIndexOf_9_STest {

    @Test
    public void testLastIndexOf() {
        // Create a SealableList and populate it with duplicate and distinct values
        SealableList<Integer> list = new SealableList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(2);
        list.add(4);

        // The last occurrence of 2 should be at index 3 (0‑based)
        assertEquals("lastIndexOf should return the index of the last matching element", 3, list.lastIndexOf(2));

        // An element that is not present must yield -1
        assertEquals("lastIndexOf should return -1 when the element is absent", -1, list.lastIndexOf(5));

        // Verify that null values are handled correctly
        list.add(null);
        assertEquals("lastIndexOf should locate a null element", 5, list.lastIndexOf(null));

        // Seal the list and ensure the method still works on a read‑only list
        list.seal();
        assertEquals("lastIndexOf must still work after the list is sealed", 3, list.lastIndexOf(2));
        assertEquals("lastIndexOf must still return -1 for absent elements after sealing", -1, list.lastIndexOf("string"));
    }
}
