package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SDTest {

    @Test
    public void testRemovePermanentClassAlias() {
        // Arrange – create a unique alias and associate it with a known class
        final String alias = "TestAliasForRemove";
        final Class<?> expectedClass = java.util.HashMap.class;

        // Ensure a clean state before the test runs
        ClassUtilities.removePermanentClassAlias(alias);

        // Act – add the alias, verify it is present, then remove it
        ClassUtilities.addPermanentClassAlias(alias, expectedClass);
        assertEquals("Alias should resolve to the expected class after addition",
                     expectedClass,
                     ClassUtilities.getClassForAlias(alias));

        // Now remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // Assert – after removal the alias should no longer resolve (null is returned)
        assertNull("Alias should be null after removal", ClassUtilities.getClassForAlias(alias));

        // Additional sanity check: removing a non‑existent alias should not throw
        try {
            ClassUtilities.removePermanentClassAlias("nonExistentAlias");
        } catch (Exception e) {
            fail("Removing a non‑existent alias should not throw an exception, but got: " + e);
        }
    }
}
