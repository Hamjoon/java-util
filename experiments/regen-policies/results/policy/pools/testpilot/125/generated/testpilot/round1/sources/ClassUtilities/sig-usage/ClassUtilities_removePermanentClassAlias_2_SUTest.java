package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SUTest {

    @Test
    public void testRemovePermanentClassAlias() {
        // Ensure the alias is not present before the test starts
        ClassUtilities.removePermanentClassAlias("mylist");
        assertNull("Alias should not resolve before being added",
                ClassUtilities.getClassForName("mylist"));

        // Add a permanent alias for ArrayList
        ClassUtilities.addPermanentClassAlias(ArrayList.class, "mylist");
        assertEquals("Alias should resolve to the added class",
                ArrayList.class,
                ClassUtilities.getClassForName("mylist"));

        // Remove the alias and verify it no longer resolves
        ClassUtilities.removePermanentClassAlias("mylist");
        assertNull("Alias should not resolve after removal",
                ClassUtilities.getClassForName("mylist"));

        // Removing a non‑existent alias must not throw an exception
        ClassUtilities.removePermanentClassAlias("mylist");
    }
}
