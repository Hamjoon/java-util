package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_STest {

    @Test
    public void testRemovePermanentClassAlias() {
        // Define a unique alias for the test
        String alias = "TestArrayListAlias";

        // Ensure a clean state – any previous registration of this alias is removed
        ClassUtilities.removePermanentClassAlias(alias);

        // Register the alias permanently for java.util.ArrayList
        ClassUtilities.addPermanentClassAlias(alias, java.util.ArrayList.class);

        // Verify that the alias resolves to the expected class
        assertEquals(java.util.ArrayList.class, ClassUtilities.getClassFromAlias(alias));

        // Now remove the permanent alias
        ClassUtilities.removePermanentClassAlias(alias);

        // The alias should no longer resolve to a class (null is returned)
        assertNull(ClassUtilities.getClassFromAlias(alias));

        // Removing a non‑existent alias must not throw an exception
        ClassUtilities.removePermanentClassAlias(alias);
    }
}
