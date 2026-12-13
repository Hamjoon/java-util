package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SDUTest {

    @Test
    public void testRemovePermanentClassAlias() {
        final String alias = "myListAlias";

        // Ensure a clean state – remove the alias if it somehow already exists.
        try {
            ClassUtilities.removePermanentClassAlias(alias);
        } catch (Exception ignored) {
            // ignore any unexpected exception; the goal is just to start clean
        }

        // 1. Add a permanent alias for java.util.ArrayList
        ClassUtilities.addPermanentClassAlias(ArrayList.class, alias);

        // 2. Verify that the alias resolves to the expected class
        try {
            // The correct API to resolve an alias is getClassFromAlias
            Class<?> resolved = ClassUtilities.getClassFromAlias(alias);
            assertEquals("Alias should resolve to ArrayList.class", ArrayList.class, resolved);
        } catch (ClassNotFoundException e) {
            fail("Alias was not found after being added: " + e.getMessage());
        }

        // 3. Remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // 4. Verify that the alias no longer resolves (ClassNotFoundException expected)
        try {
            ClassUtilities.getClassFromAlias(alias);
            fail("Expected ClassNotFoundException after alias removal");
        } catch (ClassNotFoundException expected) {
            // Expected outcome – alias has been removed
        }

        // 5. Removing the same alias again should be a no‑op and must not throw
        try {
            ClassUtilities.removePermanentClassAlias(alias);
        } catch (Exception e) {
            fail("Removing a non‑existent alias should not throw an exception");
        }
    }
}
