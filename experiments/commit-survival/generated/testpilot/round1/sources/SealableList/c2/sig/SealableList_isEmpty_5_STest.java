package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create a new SealableList – it should be empty initially.
        SealableList<String> list = new SealableList<>();
        assertTrue("Newly created list must be empty", list.isEmpty());

        // Add an element and verify that the list is no longer empty.
        list.add("first element");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Seal the list (makes it immutable) and verify that isEmpty() still reflects the content.
        list.seal();
        assertFalse("Sealed list should still report not empty when it contains elements", list.isEmpty());

        // For completeness, clear the list via reflection (if supported) or create a new empty sealed list.
        // Here we simply create a new empty sealed list to confirm isEmpty() works on a sealed empty list.
        SealableList<String> emptySealed = new SealableList<>();
        emptySealed.seal();
        assertTrue("Sealed empty list must report as empty", emptySealed.isEmpty());
    }
}
