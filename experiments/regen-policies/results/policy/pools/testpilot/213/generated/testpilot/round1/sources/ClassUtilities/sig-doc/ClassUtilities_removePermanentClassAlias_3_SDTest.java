package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_3_SDTest {

    // Simple class used for alias registration
    private static class Dummy {}

    @Test
    public void testRemovePermanentClassAlias() {
        // Register a permanent alias for Dummy
        ClassUtilities.registerClassAlias("DummyAlias", Dummy.class, true);

        // Verify that the alias resolves to the correct class
        assertEquals("Alias should resolve to Dummy class before removal",
                     Dummy.class,
                     ClassUtilities.getClassFromAlias("DummyAlias"));

        // Remove the permanent alias
        ClassUtilities.removePermanentClassAlias("DummyAlias");

        // After removal the alias should no longer resolve (null is returned)
        assertNull("Alias should be removed and resolve to null",
                   ClassUtilities.getClassFromAlias("DummyAlias"));

        // Removing a non‑existent alias must not throw an exception
        ClassUtilities.removePermanentClassAlias("DummyAlias");
    }
}
