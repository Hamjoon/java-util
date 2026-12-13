package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * Tests for {@link ClassUtilities#removePermanentClassAlias(String)}.
 */
public class ClassUtilities_removePermanentClassAlias_2_SBDUTest {

    @Test
    public void testRemovePermanentClassAlias() {
        final String alias = "myListAlias";

        // Ensure the alias is not present before we start.
        assertNull("Alias should not exist initially",
                ClassUtilities.getClassForAliasOrNull(alias));

        // Register the alias.
        ClassUtilities.addPermanentClassAlias(ArrayList.class, alias);
        assertEquals("Alias should resolve to ArrayList after registration",
                ArrayList.class,
                ClassUtilities.getClassForAliasOrNull(alias));

        // Remove the alias.
        ClassUtilities.removePermanentClassAlias(alias);
        assertNull("Alias should be removed and resolve to null",
                ClassUtilities.getClassForAliasOrNull(alias));

        // Removing a non‑existent alias must be a no‑op and must not throw.
        try {
            ClassUtilities.removePermanentClassAlias(alias);
        } catch (Exception e) {
            fail("Removing a non‑existent alias should not throw an exception, but got: " + e);
        }
    }
}
