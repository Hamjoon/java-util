package com.cedarsoftware.util;

import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_3_STest {

    @Test
    public void testRemovePermanentClassAlias() {
        final String alias = "MyArrayListAlias";
        final Class<?> expected = ArrayList.class;
        final ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // Ensure a clean start – any previous registration for this alias is removed.
        try {
            ClassUtilities.removePermanentClassAlias(alias);
        } catch (Exception ignored) {
        }

        // Register the alias permanently.  The API expects the class name as a String.
        ClassUtilities.addPermanentClassAlias(alias, expected.getName());

        // Verify that the alias resolves to the expected class before removal.
        Class<?> resolved = ClassUtilities.getClassFromAlias(alias, loader);
        assertEquals("Alias should resolve to the registered class before removal",
                expected, resolved);

        // Remove the alias.
        ClassUtilities.removePermanentClassAlias(alias);

        // After removal the alias must no longer resolve – the API returns null.
        Class<?> afterRemoval = ClassUtilities.getClassFromAlias(alias, loader);
        assertNull("Alias should no longer resolve after removal", afterRemoval);

        // Removing a non‑existent alias should be a no‑op and must not throw.
        ClassUtilities.removePermanentClassAlias(alias);
    }
}
