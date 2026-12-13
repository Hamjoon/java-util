package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SBTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // Use a unique alias to avoid interference with other tests / existing aliases
        final String alias = "TestAlias_12345";

        // Ensure a clean state: remove the alias if it somehow already exists
        ClassUtilities.removePermanentClassAlias(alias);

        // Add a permanent alias for java.lang.String.
        // The API expects the fully‑qualified class name as a String.
        ClassUtilities.addPermanentClassAlias(alias, "java.lang.String");

        // Verify that the alias resolves to the expected class.
        // The current version of ClassUtilities requires the two‑argument form.
        Class<?> beforeRemoval = ClassUtilities.getClassForName(alias, false);
        assertEquals("Alias should resolve to String before removal", String.class, beforeRemoval);

        // Now remove the permanent alias
        ClassUtilities.removePermanentClassAlias(alias);

        // After removal, the alias should no longer resolve.
        // getClassForName may either return null or throw ClassNotFoundException.
        Class<?> afterRemoval = null;
        try {
            afterRemoval = ClassUtilities.getClassForName(alias, false);
        } catch (ClassNotFoundException e) {
            // Expected behaviour – keep afterRemoval as null
        }
        assertNull("Alias should not resolve after removal", afterRemoval);
    }
}
