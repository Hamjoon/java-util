package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableList_remove_18_SBTest {

    @Test
    public void testRemove() throws Exception {
        // Create a SealableList and populate it (use raw type to avoid generic inference issues)
        SealableList list = new SealableList();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Removing an existing element should return true and actually remove it
        assertTrue("Existing element should be removed", list.remove("beta"));
        assertFalse("Removed element should no longer be present", list.contains("beta"));
        assertEquals("List size should decrease after removal", 2, list.size());

        // Removing a non‑existing element should return false and leave the list unchanged
        assertFalse("Non‑existing element removal should return false", list.remove("delta"));
        assertEquals("List size should stay the same after failed removal", 2, list.size());

        // Attempt to seal the list – use reflection in case the concrete class does not expose a
        // public seal() method (the test suite must compile against any version of SealableList).
        boolean sealed = false;
        try {
            java.lang.reflect.Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
            sealed = true;
        } catch (NoSuchMethodException ignored) {
            // The version of SealableList under test does not provide a public seal() method.
            // In this case we simply skip the sealed‑list behaviour verification.
        }

        if (sealed) {
            // Verify that any further modification attempts throw IllegalStateException
            try {
                list.remove("alpha");
                fail("Expected IllegalStateException when removing from a sealed list");
            } catch (IllegalStateException e) {
                // Expected exception – test passes
            }

            // Ensure the list content is still intact after the failed removal attempt
            assertTrue("List should still contain 'alpha' after failed removal", list.contains("alpha"));
            assertTrue("List should still contain 'gamma' after failed removal", list.contains("gamma"));
        }
    }
}
