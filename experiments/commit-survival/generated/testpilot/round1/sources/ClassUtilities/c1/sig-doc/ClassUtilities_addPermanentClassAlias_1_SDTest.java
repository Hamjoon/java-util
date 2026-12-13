package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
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

        // Assert: the alias can be retrieved from the class
        assertEquals("Alias should be stored for the class", alias, ClassUtilities.getClassAlias(clazz));

        // Assert: the class can be retrieved from the alias
        assertSame("Class should be resolved from the alias", clazz, ClassUtilities.getClassForAlias(alias));
    }
}
