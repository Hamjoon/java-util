package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SDTest {

    @Test
    public void testRemovePermanentClassAlias() {
        // Arrange: register a permanent alias for a known class
        String alias = "MyArrayList";
        ClassUtilities.registerPermanentClassAlias(alias, ArrayList.class);

        // Act & Assert: the alias should resolve to the original class
        assertEquals("Alias should resolve to ArrayList before removal",
                ArrayList.class,
                ClassUtilities.getClassFromAlias(alias));

        // Remove the alias
        ClassUtilities.removePermanentClassAlias(alias);

        // Verify that the alias no longer resolves
        assertNull("Alias should be removed and resolve to null",
                ClassUtilities.getClassFromAlias(alias));

        // Removing a non‑existent alias should be a no‑op and not throw
        ClassUtilities.removePermanentClassAlias(alias);
        assertNull("Alias should still be null after second removal attempt",
                ClassUtilities.getClassFromAlias(alias));
    }
}
