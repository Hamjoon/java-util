package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_2_SBUTest {

    @Test
    public void testAddPermanentClassAlias() {
        final String alias = "myArrayListAlias";
        try {
            // Add the alias for java.util.ArrayList
            ClassUtilities.addPermanentClassAlias(java.util.ArrayList.class, alias);

            // Resolve the alias using the utility method
            Class<?> resolved = ClassUtilities.forName(alias, getClass().getClassLoader());

            // Verify that the resolved class is exactly java.util.ArrayList
            assertEquals("Alias should resolve to java.util.ArrayList", java.util.ArrayList.class, resolved);
        } finally {
            // Clean up so other tests are not affected
            ClassUtilities.removePermanentClassAlias(alias);
        }
    }
}
