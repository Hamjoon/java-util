package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_SDUTest {

    @Test
    public void testAddPermanentClassAlias() {
        final String alias = "myArrayListAlias";
        try {
            // Register the alias for java.util.ArrayList
            ClassUtilities.addPermanentClassAlias(java.util.ArrayList.class, alias);

            // Verify that Class.forName can resolve the alias to the original class
            Class<?> resolved = Class.forName(alias);
            assertEquals("Alias should resolve to java.util.ArrayList", java.util.ArrayList.class, resolved);
        } catch (ClassNotFoundException e) {
            fail("Alias was not registered correctly, Class.forName threw: " + e);
        } finally {
            // Clean up so other tests are not affected
            ClassUtilities.removePermanentClassAlias(alias);
        }
    }
}
