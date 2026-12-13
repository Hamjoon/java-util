package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_SDUTest {

    @Test
    public void testAddPermanentClassAlias() {
        final String alias = "myArrayListAlias";
        try {
            // Register the alias for java.util.ArrayList
            ClassUtilities.addPermanentClassAlias(java.util.ArrayList.class, alias);

            // Verify that the alias can be resolved via ClassUtilities (not via Class.forName)
            Class<?> resolved = ClassUtilities.forName(alias);
            assertEquals("Alias should resolve to java.util.ArrayList",
                         java.util.ArrayList.class, resolved);
        } catch (ClassNotFoundException e) {
            fail("Alias was not registered correctly, ClassUtilities.forName threw: " + e);
        } finally {
            // Clean up so other tests are not affected
            ClassUtilities.removePermanentClassAlias(alias);
        }
    }
}
