package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_STest {

    // Simple class used for aliasing in the test
    static class DummyClass {}

    @Test
    public void testAddPermanentClassAlias() {
        String alias = "DummyAlias";

        // Before adding, there should be no alias for the class
        assertNull("Alias should initially be null", ClassUtilities.getClassAlias(DummyClass.class));

        // Add the permanent alias
        ClassUtilities.addPermanentClassAlias(DummyClass.class, alias);

        // Verify that the alias is now registered for the class
        assertEquals("Alias was not registered correctly", alias, ClassUtilities.getClassAlias(DummyClass.class));

        // Verify that the alias can be used to retrieve the original class
        assertEquals("Class lookup by alias failed", DummyClass.class, ClassUtilities.getClassForAlias(alias));
    }
}
