package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * Tests for {@link ClassUtilities#removePermanentClassAlias(String)}.
 */
public class ClassUtilities_removePermanentClassAlias_2_SBUTest {

    @Test
    public void testRemovePermanentClassAlias() {
        final String alias = "myListAlias";
        final ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // Ensure the alias is not present before the test starts
        assertNull("Alias should not be present initially",
                ClassUtilities.getClassFromAlias(alias, loader));

        // Add the alias for ArrayList
        ClassUtilities.addPermanentClassAlias(ArrayList.class, alias);
        assertEquals("Alias should resolve to ArrayList after addition",
                ArrayList.class,
                ClassUtilities.getClassFromAlias(alias, loader));

        // Remove the alias
        ClassUtilities.removePermanentClassAlias(alias);
        assertNull("Alias should be removed and resolve to null",
                ClassUtilities.getClassFromAlias(alias, loader));

        // Removing a non‑existent alias must not throw and must leave state unchanged
        try {
            ClassUtilities.removePermanentClassAlias(alias);
        } catch (Exception e) {
            fail("Removing a non‑existent alias should not throw an exception");
        }
        assertNull("Alias should still be null after second removal attempt",
                ClassUtilities.getClassFromAlias(alias, loader));
    }
}
