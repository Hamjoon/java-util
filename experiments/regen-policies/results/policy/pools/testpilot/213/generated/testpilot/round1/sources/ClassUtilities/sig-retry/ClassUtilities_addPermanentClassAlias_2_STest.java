package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_2_STest {

    @Test
    public void testAddPermanentClassAlias() {
        // Arrange: pick a concrete class and a unique alias
        Class<?> targetClass = java.util.ArrayList.class;
        String alias = "MyArrayListAlias";

        // Act: register the permanent alias
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Assert: the alias should resolve back to the original class.
        // The current version of ClassUtilities resolves an alias using a
        // ClassLoader argument, so we pass the context ClassLoader.
        Class<?> resolvedClass = ClassUtilities.getClassFromAlias(alias,
                Thread.currentThread().getContextClassLoader());

        assertNotNull("Alias should resolve to a class after registration", resolvedClass);
        assertEquals("Resolved class must be the same as the target class", targetClass, resolvedClass);
    }
}
