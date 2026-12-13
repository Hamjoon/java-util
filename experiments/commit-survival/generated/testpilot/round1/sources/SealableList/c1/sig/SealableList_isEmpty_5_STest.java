package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // 1. New list should be empty
        SealableList<String> list = new SealableList<>();
        assertTrue("A newly created SealableList must be empty", list.isEmpty());

        // 2. After adding an element it must report not empty
        list.add("first");
        assertFalse("SealableList with one element must not be empty", list.isEmpty());

        // 3. After clearing it must be empty again
        list.clear();
        assertTrue("SealableList after clear must be empty", list.isEmpty());

        // 4. Verify behaviour after sealing a non‑empty list
        list.add("second");
        list.seal();                     // make the list immutable
        assertFalse("A sealed, non‑empty SealableList must still report not empty", list.isEmpty());

        // 5. Verify behaviour after sealing an empty list
        SealableList<Integer> emptySealed = new SealableList<>();
        emptySealed.seal();
        assertTrue("A sealed, empty SealableList must report empty", emptySealed.isEmpty());
    }
}
