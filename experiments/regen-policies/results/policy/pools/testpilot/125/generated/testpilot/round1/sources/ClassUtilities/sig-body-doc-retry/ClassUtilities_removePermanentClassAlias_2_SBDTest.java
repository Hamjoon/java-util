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

        // NOTE: In the current version of ClassUtilities the parameters are (Class, String)
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Verify that the alias resolves correctly before removal.
        // The resolution method takes the alias and a ClassLoader (may be null).
        Class<?> resolvedBefore = ClassUtilities.getClassFromAlias(alias, Thread.currentThread().getContextClassLoader());
        assertNotNull("Alias should resolve to a class before removal", resolvedBefore);
        assertEquals("Resolved class should be ArrayList", targetClass, resolvedBefore);

        // Act: remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // Assert: the alias should no longer resolve
        Class<?> resolvedAfter = ClassUtilities.getClassFromAlias(alias, Thread.currentThread().getContextClassLoader());
        assertNull("Alias should not resolve after removal", resolvedAfter);

        // Additional sanity check: removing a non‑existent alias should not throw
        try {
            ClassUtilities.removePermanentClassAlias("NonExistentAlias");
        } catch (Exception e) {
            fail("Removing a non‑existent alias should not throw an exception, but got: " + e);
        }
    }
}
