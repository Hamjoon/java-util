package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;
import java.util.UUID;

import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_2_SBTest {

    @Test
    public void testAddPermanentClassAlias() {
        // Create a unique alias to avoid interference with other tests or previous runs
        String alias = "Alias_" + UUID.randomUUID().toString();
        Class<?> expectedClass = HashMap.class;

        // Register the permanent alias
        ClassUtilities.addPermanentClassAlias(expectedClass, alias);

        // Retrieve the class via the alias using the overload that requires a ClassLoader
        Class<?> actualClass = ClassUtilities.getClassFromAlias(alias,
                Thread.currentThread().getContextClassLoader());

        // Verify that the retrieved class matches the one that was registered
        assertEquals("The class retrieved via the alias should be the one that was registered.",
                expectedClass, actualClass);
    }
}
