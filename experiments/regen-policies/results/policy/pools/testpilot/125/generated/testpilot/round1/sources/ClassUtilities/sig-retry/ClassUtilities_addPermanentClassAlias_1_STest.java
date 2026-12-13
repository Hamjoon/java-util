package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_STest {

    @Test
    public void testAddPermanentClassAlias() {
        // Use a well‑known class and a unique alias for the test
        final Class<?> targetClass = java.util.ArrayList.class;
        final String alias = "TestArrayListAlias_12345";

        // Register the permanent alias
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Verify that the alias resolves back to the original class
        Class<?> resolved = ClassUtilities.getClass(alias);
        assertNotNull("Alias should resolve to a class after registration", resolved);
        assertSame("Resolved class must be the original class", targetClass, resolved);
    }
}
