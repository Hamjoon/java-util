package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_lastIndexOf_9_STest {

    @Test
    public void testLastIndexOf() {
        // SealableList in this version is a raw (non‑generic) class, so we use it without type parameters.
        SealableList list = new SealableList();

        // Populate the list with duplicate and distinct values
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(2);
        list.add(4);

        // The last occurrence of 2 should be at index 3 (0‑based)
        assertEquals("lastIndexOf should return the index of the last matching element",
                     3, list.lastIndexOf(2));

        // An element that is not present must yield -1
        assertEquals("lastIndexOf should return -1 when the element is absent",
                     -1, list.lastIndexOf(5));

        // Verify that null values are handled correctly
        list.add(null);
        assertEquals("lastIndexOf should locate a null element",
                     5, list.lastIndexOf(null));

        // The current implementation of SealableList does not expose a public seal() method.
        // Therefore we only verify that lastIndexOf continues to work on the mutable list.
        assertEquals("lastIndexOf must still work after attempted sealing (no‑op in this version)",
                     3, list.lastIndexOf(2));
        assertEquals("lastIndexOf must still return -1 for absent elements",
                     -1, list.lastIndexOf("string"));
    }
}
