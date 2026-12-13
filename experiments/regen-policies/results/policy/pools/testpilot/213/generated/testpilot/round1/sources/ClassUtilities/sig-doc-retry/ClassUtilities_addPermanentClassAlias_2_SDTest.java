package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_2_SDTest {

    @Test
    public void testAddPermanentClassAlias() {
        // Choose a well‑known class and a unique alias
        final Class<?> targetClass = java.util.ArrayList.class;
        final String alias = "com.cedarsoftware.util.TestArrayListAlias";

        // The alias must not be resolvable before registration
        try {
            ClassUtilities.forName(alias);
            fail("Alias should not be resolvable before registration");
        } catch (ClassNotFoundException ignored) {
            // expected
        }

        // Register the permanent alias
        ClassUtilities.addPermanentClassAlias(targetClass, alias);

        // Verify that the alias can now be resolved via ClassUtilities.forName()
        try {
            Class<?> resolved = ClassUtilities.forName(alias);
            assertEquals("Resolved class should match the original class", targetClass, resolved);
        } catch (ClassNotFoundException e) {
            fail("Alias was not found after registration: " + e.getMessage());
        }
    }
}
