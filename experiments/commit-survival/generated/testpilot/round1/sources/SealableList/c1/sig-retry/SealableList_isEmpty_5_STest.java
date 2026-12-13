package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // 1. New list should be empty
        SealableList list = new SealableList();
        assertTrue("A newly created SealableList must be empty", list.isEmpty());

        // 2. After adding an element it must report not empty
        list.add("first");
        assertFalse("SealableList with one element must not be empty", list.isEmpty());

        // 3. After clearing it must be empty again
        list.clear();
        assertTrue("SealableList after clear must be empty", list.isEmpty());

        // 4. Verify behaviour with a second list (no sealing support in this version)
        SealableList anotherList = new SealableList();
        anotherList.add(42);
        assertFalse("Another SealableList with an element must not be empty", anotherList.isEmpty());

        // 5. Verify that an empty list remains empty
        SealableList emptyList = new SealableList();
        assertTrue("A freshly created empty SealableList must report empty", emptyList.isEmpty());
    }
}
