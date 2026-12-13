package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_3_SDTest {

    // Simple class used for alias registration
    private static class Dummy {}

    @Test
    public void testRemovePermanentClassAlias() {
        // Register a permanent alias for Dummy (the current API does not expose the
        // “permanent” flag, so we simply register the alias – it is treated as permanent
        // by default in the library version used for the test).
        ClassUtilities.registerClassAlias("DummyAlias", Dummy.class);

        // Verify that the alias resolves to the correct class.
        // The current API requires a ClassLoader argument.
        Class<?> resolved = ClassUtilities.getClassFromAlias(
                "DummyAlias",
                Thread.currentThread().getContextClassLoader());

        assertEquals("Alias should resolve to Dummy class before removal",
                     Dummy.class,
                     resolved);

        // Remove the permanent alias.
        ClassUtilities.removePermanentClassAlias("DummyAlias");

        // After removal the alias should no longer resolve (null is returned).
        Class<?> afterRemoval = ClassUtilities.getClassFromAlias(
                "DummyAlias",
                Thread.currentThread().getContextClassLoader());

        assertNull("Alias should be removed and resolve to null",
                   afterRemoval);

        // Removing a non‑existent alias must not throw an exception.
        ClassUtilities.removePermanentClassAlias("DummyAlias");
    }
}
