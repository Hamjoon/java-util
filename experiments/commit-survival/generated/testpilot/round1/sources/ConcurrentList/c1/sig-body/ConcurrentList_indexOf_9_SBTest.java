package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_indexOf_9_SBTest {

    @Test
    public void testIndexOf() {
        // Create a ConcurrentList and populate it with a known sequence
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add("beta");   // duplicate element to test first‑occurrence behavior
        list.add(null);     // include a null element

        // Verify that indexOf returns the index of the first matching element
        assertEquals("First occurrence of \"beta\" should be at index 1", 1, list.indexOf("beta"));
        assertEquals("Element \"gamma\" should be at index 2", 2, list.indexOf("gamma"));
        assertEquals("Null element should be at index 4", 4, list.indexOf(null));

        // Verify that a non‑present element yields -1
        assertEquals("Non‑existent element should return -1", -1, list.indexOf("delta"));
    }
}
