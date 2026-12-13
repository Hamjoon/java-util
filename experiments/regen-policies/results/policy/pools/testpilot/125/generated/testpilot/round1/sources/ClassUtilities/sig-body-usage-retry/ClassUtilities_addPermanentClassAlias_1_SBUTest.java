package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * Tests for {@link ClassUtilities#addPermanentClassAlias(Class, String)}.
 */
public class ClassUtilities_addPermanentClassAlias_1_SBUTest {

    @Test
    public void testAddPermanentClassAlias() {
        final String alias = "myListAlias";

        // Ensure the alias is not already registered (clean state)
        assertNull("Alias should not exist before test",
                ClassUtilities.getClassFromAlias(alias, Thread.currentThread().getContextClassLoader()));

        // Register the alias and verify it maps to the expected class
        ClassUtilities.addPermanentClassAlias(ArrayList.class, alias);
        try {
            Class<?> resolved = ClassUtilities.getClassFromAlias(alias,
                    Thread.currentThread().getContextClassLoader());
            assertNotNull("Alias should resolve to a class after registration", resolved);
            assertEquals("Alias should resolve to ArrayList.class", ArrayList.class, resolved);
        } finally {
            // Clean up: remove the alias so other tests are not affected
            ClassUtilities.removePermanentClassAlias(alias);
        }

        // Verify the alias has been removed
        assertNull("Alias should be removed after cleanup",
                ClassUtilities.getClassFromAlias(alias, Thread.currentThread().getContextClassLoader()));
    }
}
