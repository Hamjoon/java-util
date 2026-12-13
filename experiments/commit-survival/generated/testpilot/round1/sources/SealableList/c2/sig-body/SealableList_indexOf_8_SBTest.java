package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_indexOf_8_SBTest {

    @Test
    public void testIndexOf() {
        // Create a SealableList and populate it with several elements, including a null.
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add(null); // position 3

        // Verify that indexOf returns the correct index for existing elements.
        assertEquals("Index of first element should be 0", 0, list.indexOf("alpha"));
        assertEquals("Index of middle element should be 1", 1, list.indexOf("beta"));
        assertEquals("Index of last non‑null element should be 2", 2, list.indexOf("gamma"));
        assertEquals("Index of null element should be 3", 3, list.indexOf(null));

        // Verify that indexOf returns -1 for an element that is not present.
        assertEquals("Index of absent element should be -1", -1, list.indexOf("delta"));

        // Seal the list and ensure that indexOf still works correctly after sealing.
        list.seal();

        // The list is now immutable; indexOf should still locate existing elements.
        assertEquals("After sealing, index of first element should still be 0", 0, list.indexOf("alpha"));
        assertEquals("After sealing, index of null should still be 3", 3, list.indexOf(null));
        assertEquals("After sealing, index of absent element should still be -1", -1, list.indexOf("epsilon"));
    }
}
