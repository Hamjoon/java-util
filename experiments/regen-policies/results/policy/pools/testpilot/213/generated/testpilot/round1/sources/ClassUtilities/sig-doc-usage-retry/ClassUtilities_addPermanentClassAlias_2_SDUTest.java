package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_2_SDUTest {

    @Test
    public void testAddPermanentClassAlias() {
        final String alias = "ArrayListAliasTest";

        // Ensure the alias is not present before the test starts
        ClassUtilities.removePermanentClassAlias(alias);

        // Register the alias for java.util.ArrayList
        ClassUtilities.addPermanentClassAlias(java.util.ArrayList.class, alias);

        // Verify that the alias can be resolved via ClassUtilities.forName
        Class<?> resolved = ClassUtilities.forName(alias, this.getClass().getClassLoader());
        assertEquals("Resolved class should be java.util.ArrayList",
                     java.util.ArrayList.class, resolved);

        // Clean up: remove the alias and ensure it is no longer resolvable
        ClassUtilities.removePermanentClassAlias(alias);
        Class<?> afterRemoval = ClassUtilities.forName(alias, this.getClass().getClassLoader());
        assertNull("Alias '" + alias + "' should not be resolvable after removal", afterRemoval);
    }
}
