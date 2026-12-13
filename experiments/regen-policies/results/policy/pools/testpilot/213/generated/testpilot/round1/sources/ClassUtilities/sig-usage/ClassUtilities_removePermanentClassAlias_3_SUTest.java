package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

public class ClassUtilities_removePermanentClassAlias_3_SUTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // Arrange: add a permanent alias for ArrayList
        String alias = "myListAlias";
        ClassUtilities.addPermanentClassAlias(ArrayList.class, alias);

        // Verify that the alias works before removal
        Class<?> beforeRemoval = ClassUtilities.forName(alias, null);
        assertEquals("Alias should resolve to ArrayList before removal", ArrayList.class, beforeRemoval);

        // Act: remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // Assert: the alias should no longer be resolvable
        try {
            ClassUtilities.forName(alias, null);
            fail("Expected ClassNotFoundException after removing alias");
        } catch (ClassNotFoundException expected) {
            // expected path
        }

        // Additional check: removing a non‑existent alias should be a no‑op and not throw
        ClassUtilities.removePermanentClassAlias("nonExistentAlias");
        // No exception means the test passes for this part
    }
}
