package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SBDTest {

    @Test
    public void testRemovePermanentClassAlias() {
        // Arrange: register a permanent alias for a known class
        String alias = "MyArrayListAlias";
        Class<?> targetClass = ArrayList.class;
        ClassUtilities.addPermanentClassAlias(alias, targetClass);

        // Verify that the alias resolves correctly before removal
        Class<?> resolvedBefore = ClassUtilities.getClassFromAlias(alias);
        assertNotNull("Alias should resolve to a class before removal", resolvedBefore);
        assertEquals("Resolved class should be ArrayList", targetClass, resolvedBefore);

        // Act: remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // Assert: the alias should no longer resolve
        Class<?> resolvedAfter = ClassUtilities.getClassFromAlias(alias);
        assertNull("Alias should not resolve after removal", resolvedAfter);

        // Additional sanity check: removing a non‑existent alias should not throw
        try {
            ClassUtilities.removePermanentClassAlias("NonExistentAlias");
        } catch (Exception e) {
            fail("Removing a non‑existent alias should not throw an exception, but got: " + e);
        }
    }
}
