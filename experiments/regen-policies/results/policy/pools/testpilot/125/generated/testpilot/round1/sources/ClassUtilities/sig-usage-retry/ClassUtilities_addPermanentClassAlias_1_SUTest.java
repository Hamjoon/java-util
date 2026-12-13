package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * Tests for {@link ClassUtilities#addPermanentClassAlias(Class, String)}.
 */
public class ClassUtilities_addPermanentClassAlias_1_SUTest {

    @Test
    public void testAddPermanentClassAlias() {
        final String alias = "myArrayListAlias";

        // Ensure the alias is not present before the test runs
        Class<?> before = ClassUtilities.getClassFromAlias(alias, Thread.currentThread().getContextClassLoader());
        assertNull("Alias should not exist before adding it", before);

        // Add the permanent alias
        ClassUtilities.addPermanentClassAlias(ArrayList.class, alias);

        // Verify that the alias now resolves to the correct class
        Class<?> afterAdd = ClassUtilities.getClassFromAlias(alias, Thread.currentThread().getContextClassLoader());
        assertNotNull("Alias should resolve after being added", afterAdd);
        assertEquals("Alias should resolve to ArrayList.class", ArrayList.class, afterAdd);

        // Clean‑up: remove the alias so other tests are not affected
        ClassUtilities.removePermanentClassAlias(alias);
        Class<?> afterRemove = ClassUtilities.getClassFromAlias(alias, Thread.currentThread().getContextClassLoader());
        assertNull("Alias should be removed and no longer resolve", afterRemove);
    }
}
