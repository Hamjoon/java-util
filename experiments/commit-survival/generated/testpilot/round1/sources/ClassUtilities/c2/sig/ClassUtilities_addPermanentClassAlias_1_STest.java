package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_STest {

    // Simple test class used only for this test to avoid clashes with existing aliases
    private static class TestClass {}

    @Test
    public void testAddPermanentClassAlias() {
        final String alias = "TestAlias";

        // Pre‑condition: the alias should not already be registered
        assertNull("Alias should not be present before registration", ClassUtilities.getClassForAlias(alias));

        // Register the permanent alias
        ClassUtilities.addPermanentClassAlias(TestClass.class, alias);

        // Verify that the class now reports the correct alias
        assertEquals("Class alias was not stored correctly", alias, ClassUtilities.getClassAlias(TestClass.class));

        // Verify that the alias resolves back to the original class
        assertEquals("Alias did not resolve to the correct class", TestClass.class, ClassUtilities.getClassForAlias(alias));
    }
}
