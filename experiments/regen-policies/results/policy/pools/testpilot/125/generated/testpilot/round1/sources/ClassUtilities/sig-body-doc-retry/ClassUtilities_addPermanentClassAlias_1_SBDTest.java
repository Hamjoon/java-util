package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_SBDTest {

    @Test
    public void testAddPermanentClassAlias() throws Exception {
        // Alias that is not yet registered
        final String alias = "MyArrayListAlias";

        // Verify that the alias cannot be resolved before registration
        try {
            ClassUtilities.classForName(alias);
            fail("Expected ClassNotFoundException because alias has not been registered yet.");
        } catch (ClassNotFoundException ignored) {
            // expected
        }

        // Register the alias for java.util.ArrayList
        ClassUtilities.addPermanentClassAlias(java.util.ArrayList.class, alias);

        // Resolve the class via the newly‑registered alias
        Class<?> viaAlias = ClassUtilities.classForName(alias);
        assertEquals("Alias should resolve to java.util.ArrayList", java.util.ArrayList.class, viaAlias);

        // Ensure the original fully‑qualified name still resolves correctly
        Class<?> viaOriginalName = ClassUtilities.classForName(java.util.ArrayList.class.getName());
        assertEquals("Original class name should still resolve to java.util.ArrayList",
                java.util.ArrayList.class, viaOriginalName);
    }
}
