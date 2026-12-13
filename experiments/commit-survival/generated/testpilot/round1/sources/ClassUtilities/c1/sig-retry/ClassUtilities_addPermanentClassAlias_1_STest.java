package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_STest {

    // Simple class used for aliasing in the test
    static class DummyClass {}

    @Test
    public void testAddPermanentClassAlias() {
        String alias = "DummyAlias";

        // Before adding, the alias should not resolve to a class
        try {
            ClassUtilities.getClassForName(alias);
            fail("Expected ClassNotFoundException before alias is added");
        } catch (ClassNotFoundException ignored) {
            // Expected – the alias is not yet known
        }

        // Add the permanent alias
        ClassUtilities.addPermanentClassAlias(DummyClass.class, alias);

        // Verify that the alias can now be used to retrieve the original class
        try {
            Class<?> resolved = ClassUtilities.getClassForName(alias);
            assertEquals("Class lookup by alias failed", DummyClass.class, resolved);
        } catch (ClassNotFoundException e) {
            fail("Alias should resolve to the class after being added: " + e);
        }
    }
}
