package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SBTest {

    @Test
    public void testRemovePermanentClassAlias() {
        // Arrange: add a permanent alias for a known class
        final String alias = "MyStringAlias";
        ClassUtilities.addPermanentClassAlias(alias, String.class);

        // Verify that the alias is correctly registered
        Class<?> beforeRemoval = ClassUtilities.getClassForName(alias);
        assertNotNull("Alias should be registered before removal", beforeRemoval);
        assertEquals("Alias should map to java.lang.String", String.class, beforeRemoval);

        // Act: remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // Assert: the alias should no longer be resolvable
        Class<?> afterRemoval = ClassUtilities.getClassForName(alias);
        assertNull("Alias should be removed and resolve to null", afterRemoval);
    }
}
