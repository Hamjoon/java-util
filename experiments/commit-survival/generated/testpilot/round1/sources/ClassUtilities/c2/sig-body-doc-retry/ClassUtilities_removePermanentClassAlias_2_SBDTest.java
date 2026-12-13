package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SBDTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // Use a unique alias to avoid interference with other tests / static state
        final String alias = "TestAlias_12345";

        // Ensure a clean start – if the alias somehow already exists, remove it first
        ClassUtilities.removePermanentClassAlias(alias);

        // Add a permanent alias for java.lang.String (the API expects the class name as a String)
        ClassUtilities.addPermanentClassAlias(alias, "java.lang.String");

        // Verify that the alias resolves to the expected class
        Class<?> beforeRemoval = ClassUtilities.getClass(alias, Thread.currentThread().getContextClassLoader());
        assertEquals("Alias should resolve to java.lang.String before removal", String.class, beforeRemoval);

        // Now remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // After removal the alias should no longer resolve – getClass should return null
        Class<?> afterRemoval = ClassUtilities.getClass(alias, Thread.currentThread().getContextClassLoader());
        assertNull("Alias should no longer resolve after removal", afterRemoval);
    }
}
