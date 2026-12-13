package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_3_SBDTest {

    @Test
    public void testRemovePermanentClassAlias() {
        // Arrange: register a permanent alias for a known class
        String alias = "MyArrayListAlias";
        Class<?> targetClass = java.util.ArrayList.class;
        ClassUtilities.addPermanentClassAlias(alias, targetClass);

        // Verify that the alias resolves correctly before removal
        Class<?> beforeRemoval = ClassUtilities.getClassForName(alias);
        assertNotNull("Alias should resolve to a class before removal", beforeRemoval);
        assertEquals("Alias should resolve to the expected class before removal",
                     targetClass, beforeRemoval);

        // Act: remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // Assert: the alias should no longer resolve (null is returned)
        Class<?> afterRemoval = ClassUtilities.getClassForName(alias);
        assertNull("Alias should not resolve after removal", afterRemoval);
    }
}
