package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_indexOf_9_SBTest {

    @Test
    public void testIndexOf() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // indexOf on an empty list should return -1
        assertEquals(-1, list.indexOf("a"));

        // Populate the list with several elements, including duplicates and a null
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add("beta");   // duplicate entry
        list.add(null);     // null entry

        // Verify that indexOf returns the index of the first occurrence
        assertEquals(0, list.indexOf("alpha"));
        assertEquals(1, list.indexOf("beta"));   // first "beta"
        assertEquals(2, list.indexOf("gamma"));
        assertEquals(4, list.indexOf(null));

        // Verify that a non‑present element yields -1
        assertEquals(-1, list.indexOf("delta"));

        // Add another "alpha" to ensure indexOf still returns the first occurrence
        list.add("alpha");
        assertEquals(0, list.indexOf("alpha"));
    }
}
