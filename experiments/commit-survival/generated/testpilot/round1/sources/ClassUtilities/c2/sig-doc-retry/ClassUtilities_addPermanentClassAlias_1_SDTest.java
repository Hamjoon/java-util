package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_addPermanentClassAlias_1_SDTest {

    /** Simple dummy class used only for this test – guarantees no prior alias exists. */
    private static class DummyClass {}

    @Test
    public void testAddPermanentClassAlias() {
        // Create a unique alias to avoid collisions with other tests that might run in the same JVM.
        String uniqueAlias = "DummyAlias_" + System.nanoTime();

        // Verify that before adding, the alias does not resolve to any class.
        assertNull("Class lookup should be null before registration",
                ClassUtilities.getClassForAlias(uniqueAlias));

        // Register the alias permanently.
        ClassUtilities.addPermanentClassAlias(DummyClass.class, uniqueAlias);

        // After registration the class should be retrievable from the alias.
        assertEquals("Class should be returned for the alias",
                DummyClass.class,
                ClassUtilities.getClassForAlias(uniqueAlias));
    }
}
