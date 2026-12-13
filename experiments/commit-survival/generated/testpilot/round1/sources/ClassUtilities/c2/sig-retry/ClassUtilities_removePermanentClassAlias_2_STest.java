package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * Tests for {@link ClassUtilities#removePermanentClassAlias(String)}.
 */
public class ClassUtilities_removePermanentClassAlias_2_STest {

    @Test
    public void testRemovePermanentClassAlias() {
        // Arrange: add a known permanent alias.
        // The current API expects the fully‑qualified class name as a String.
        String alias = "MyArrayListAlias";
        String className = ArrayList.class.getName();
        ClassUtilities.addPermanentClassAlias(alias, className);

        // Verify that the alias resolves correctly before removal.
        // The lookup method now requires an explicit ClassLoader.
        Class<?> beforeRemoval = ClassUtilities.getClassFromAlias(alias,
                Thread.currentThread().getContextClassLoader());
        assertEquals("Alias should resolve to the expected class before removal",
                ArrayList.class, beforeRemoval);

        // Act: remove the alias.
        ClassUtilities.removePermanentClassAlias(alias);

        // Assert: after removal the alias should no longer resolve (null).
        Class<?> afterRemoval = ClassUtilities.getClassFromAlias(alias,
                Thread.currentThread().getContextClassLoader());
        assertNull("Alias should no longer resolve after removal", afterRemoval);
    }
}
