package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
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

        // Add the permanent alias
        ClassUtilities.addPermanentClassAlias(expectedClass, alias);

        // Retrieve the class via the alias and verify it matches the original class
        Class<?> actualClass = ClassUtilities.getClassFromAlias(alias);
        assertEquals("The class retrieved via the alias should be the one that was registered.",
                     expectedClass, actualClass);
    }
}
