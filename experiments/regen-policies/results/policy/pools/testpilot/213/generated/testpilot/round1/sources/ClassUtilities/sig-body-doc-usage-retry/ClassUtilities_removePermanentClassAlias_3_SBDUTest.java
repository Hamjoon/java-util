package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_3_SBDUTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // Arrange: register a permanent alias for java.util.ArrayList
        ClassUtilities.addPermanentClassAlias(java.util.ArrayList.class, "myList");

        // Act & Assert: the alias resolves to the expected class
        Class<?> resolved = ClassUtilities.forName("myList", null);
        assertEquals(java.util.ArrayList.class, resolved);

        // Act: remove the alias
        ClassUtilities.removePermanentClassAlias("myList");

        // Assert: after removal the alias can no longer be resolved and an exception is thrown
        try {
            ClassUtilities.forName("myList", null);
            fail("Expected an exception after alias removal");
        } catch (Exception expected) {
            // expected path – the exact exception type is implementation‑dependent
        }

        // Additional sanity check: removing a non‑existent alias should not throw any exception
        ClassUtilities.removePermanentClassAlias("nonexistentAlias");
    }
}
