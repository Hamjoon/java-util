package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_lastIndexOf_9_SBTest {

    @Test
    public void testLastIndexOf() {
        // Create a SealableList and populate it with duplicate values and nulls
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("alpha");   // duplicate
        list.add(null);
        list.add("gamma");
        list.add(null);      // duplicate null

        // Verify that lastIndexOf returns the index of the *last* occurrence
        assertEquals("Last index of duplicate 'alpha' should be 2", 2, list.lastIndexOf("alpha"));
        assertEquals("Last index of duplicate null should be 5", 5, list.lastIndexOf(null));

        // Verify that a value not present yields -1
        assertEquals("Value not present should return -1", -1, list.lastIndexOf("delta"));

        // Seal the list and ensure lastIndexOf still works (read‑only operations must remain functional)
        list.seal();
        assertEquals("After sealing, last index of 'alpha' should still be 2", 2, list.lastIndexOf("alpha"));
        assertEquals("After sealing, last index of null should still be 5", 5, list.lastIndexOf(null));
    }
}
