package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

public class SealableList_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a SealableList that wraps an empty ArrayList
        SealableList<String> list = new SealableList<>(new ArrayList<>());

        // The freshly created list must be empty
        assertTrue("A newly created SealableList should be empty", list.isEmpty());

        // Add an element and verify that the list is no longer empty
        list.add("first element");
        assertFalse("After adding an element the SealableList should not be empty", list.isEmpty());

        // Seal the list (no further modifications allowed) and verify isEmpty still reflects the content
        list.seal();
        assertFalse("A sealed SealableList that contains elements should still report not empty", list.isEmpty());

        // Remove the element and confirm the list becomes empty again
        list.remove(0);
        assertTrue("After removing all elements the SealableList should be empty again", list.isEmpty());
    }
}
