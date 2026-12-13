package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_indexOf_8_SBTest {

    @Test
    public void testIndexOf() {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<String>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Normal indexOf behavior
        assertEquals("Index of first element should be 0", 0, list.indexOf("alpha"));
        assertEquals("Index of middle element should be 1", 1, list.indexOf("beta"));
        assertEquals("Index of last element should be 2", 2, list.indexOf("gamma"));
        assertEquals("Non‑existent element should return -1", -1, list.indexOf("delta"));

        // Null handling – not present yet
        assertEquals("Null not present should return -1", -1, list.indexOf(null));

        // Add a null element and verify indexOf(null)
        list.add(null);
        assertEquals("Null element should be found at index 3", 3, list.indexOf(null));

        // Seal the list and verify indexOf still works
        ((Sealable) list).seal();
        assertEquals("After sealing, index should still be correct for existing element", 1, list.indexOf("beta"));
        assertEquals("After sealing, index should still be correct for null element", 3, list.indexOf(null));
        assertEquals("After sealing, non‑existent element should still return -1", -1, list.indexOf("epsilon"));
    }
}
