package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_2_SBDUTest {

    @Test
    public void testAddPermanentClassAlias() {
        final String alias = "MyArrayListAlias";
        // Ensure the alias is not already present; if it is, clean it first.
        ClassUtilities.removePermanentClassAlias(alias);
        try {
            // Add the permanent alias for java.util.ArrayList
            ClassUtilities.addPermanentClassAlias(ArrayList.class, alias);

            // Resolve the alias using ClassUtilities.forName and verify it returns the expected class.
            Class<?> resolved = ClassUtilities.forName(alias, Thread.currentThread().getContextClassLoader());
            assertNotNull("Resolved class should not be null", resolved);
            assertEquals("Alias should resolve to java.util.ArrayList", ArrayList.class, resolved);
        } finally {
            // Clean up: remove the alias so other tests are not affected.
            ClassUtilities.removePermanentClassAlias(alias);
        }
    }
}
