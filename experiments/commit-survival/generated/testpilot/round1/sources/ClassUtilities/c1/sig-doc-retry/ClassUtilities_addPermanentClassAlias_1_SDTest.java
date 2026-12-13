package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_SDTest {

    @Test
    public void testAddPermanentClassAlias() {
        // Arrange: pick a class and a unique alias
        Class<?> clazz = java.util.HashMap.class;
        String alias = "MyHashMapAlias";

        // Act: add the permanent alias
        ClassUtilities.addPermanentClassAlias(clazz, alias);

        // Assert: the alias can be retrieved from the class via the alias registry
        assertEquals("Alias should be stored for the class",
                     alias,
                     ClassAliasRegistry.getClassAlias(clazz));

        // Assert: the class can be retrieved from the alias via the alias registry
        assertSame("Class should be resolved from the alias",
                   clazz,
                   ClassAliasRegistry.getClassForAlias(alias));
    }
}
