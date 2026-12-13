package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_3_STest {

    @Test
    public void testRemovePermanentClassAlias() {
        final String alias = "MyArrayListAlias";
        final Class<?> expected = ArrayList.class;

        // Ensure a clean start – any previous registration for this alias is removed.
        try {
            ClassUtilities.removePermanentClassAlias(alias);
        } catch (Exception ignored) {
        }

        // Register the alias permanently.
        ClassUtilities.addPermanentClassAlias(alias, expected);

        // Verify that the alias resolves to the expected class.
        assertEquals("Alias should resolve to the registered class before removal",
                expected, ClassUtilities.getClassFromAlias(alias));

        // Remove the alias.
        ClassUtilities.removePermanentClassAlias(alias);

        // After removal the alias must no longer resolve – an exception is expected.
        try {
            ClassUtilities.getClassFromAlias(alias);
            fail("Expected an exception when resolving a removed alias");
        } catch (Exception ignored) {
            // Expected path – the alias is no longer known.
        }

        // Removing a non‑existent alias should be a no‑op and must not throw.
        ClassUtilities.removePermanentClassAlias(alias);
    }
}
