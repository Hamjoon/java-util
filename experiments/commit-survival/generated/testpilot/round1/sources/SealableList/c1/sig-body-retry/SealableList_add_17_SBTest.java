package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SealableList_add_17_SBTest {

    @SuppressWarnings("unchecked")
    @Test
    public void testAdd() {
        // Create a fresh SealableList and verify normal add behavior
        SealableList list = new SealableList();
        assertTrue("add should return true for a new element", list.add("first"));
        assertEquals("list size should be 1 after one add", 1, list.size());
        assertEquals("first", list.get(0));

        // Seal the list via reflection (the public seal() method is not available in this version)
        try {
            Field sealedField = list.getClass().getDeclaredField("sealed");
            sealedField.setAccessible(true);
            sealedField.setBoolean(list, true);
        } catch (Exception e) {
            fail("Unable to set sealed flag via reflection: " + e);
        }

        // Verify that adding to a sealed list throws IllegalStateException
        try {
            list.add("second");
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
