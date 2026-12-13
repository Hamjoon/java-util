package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_lastIndexOf_9_SBTest {

    @Test
    public void testLastIndexOf() {
        // Use the raw type because the available SealableList implementation is not generic
        SealableList list = new SealableList();

        // Populate the list with duplicate values and nulls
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

        // If the implementation provides a seal() method, invoke it via reflection.
        // The test must still compile even when seal() is absent.
        try {
            java.lang.reflect.Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
            // After sealing, read‑only operations must still work
            assertEquals("After sealing, last index of 'alpha' should still be 2", 2, list.lastIndexOf("alpha"));
            assertEquals("After sealing, last index of null should still be 5", 5, list.lastIndexOf(null));
        } catch (NoSuchMethodException ignored) {
            // seal() is not present in this version of SealableList – that's fine.
        } catch (Exception e) {
            fail("Unexpected exception when invoking seal(): " + e);
        }
    }
}
