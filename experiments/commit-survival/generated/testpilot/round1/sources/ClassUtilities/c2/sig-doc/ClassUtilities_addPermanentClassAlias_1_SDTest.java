package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_SDTest {

    /** Simple dummy class used only for this test – guarantees no prior alias exists. */
    private static class DummyClass {}

    @Test
    public void testAddPermanentClassAlias() {
        // Create a unique alias to avoid collisions with other tests that might run in the same JVM.
        String uniqueAlias = "DummyAlias_" + System.nanoTime();

        // Verify that before adding, no alias is associated with the dummy class.
        assertNull("Alias should be null before registration", ClassUtilities.getClassAlias(DummyClass.class));
        assertNull("Class lookup should be null before registration", ClassUtilities.getClassForAlias(uniqueAlias));

        // Register the alias permanently.
        ClassUtilities.addPermanentClassAlias(DummyClass.class, uniqueAlias);

        // After registration the alias should be retrievable from the class.
        assertEquals("Alias should be returned for the dummy class",
                     uniqueAlias,
                     ClassUtilities.getClassAlias(DummyClass.class));

        // And the class should be retrievable from the alias.
        assertEquals("Class should be returned for the alias",
                     DummyClass.class,
                     ClassUtilities.getClassForAlias(uniqueAlias));
    }
}
