package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_3_SDUTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        final String alias = "myListAlias";

        // Ensure the alias is not present before the test starts
        try {
            ClassUtilities.removePermanentClassAlias(alias);
        } catch (Exception ignored) {
            // ignore any exception – we just want a clean state
        }

        // Register the alias
        ClassUtilities.addPermanentClassAlias(ArrayList.class, alias);

        // Verify that the alias resolves to the expected class
        Class<?> resolved = ClassUtilities.forName(alias, Thread.currentThread().getContextClassLoader());
        assertEquals("Alias should resolve to ArrayList before removal", ArrayList.class, resolved);

        // Remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // After removal the alias must no longer be resolvable
        try {
            ClassUtilities.forName(alias, Thread.currentThread().getContextClassLoader());
            fail("Expected ClassNotFoundException after alias removal");
        } catch (ClassNotFoundException expected) {
            // Expected outcome – the alias has been removed
        }
    }
}
