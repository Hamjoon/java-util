package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_SBDTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // The alias we will use for the test – choose a value that is unlikely to clash with real aliases.
        final String testAlias = "TestAliasForRemovePermanentClassAlias_12345";

        // Access the private static map that holds the permanent aliases.
        Field mapField = ClassUtilities.class.getDeclaredField("nameToClass");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> nameToClass = (Map<String, Class<?>>) mapField.get(null);

        // Ensure a clean state: the alias should not be present before we start.
        assertFalse("Alias should not be present before the test starts", nameToClass.containsKey(testAlias));

        // Insert the alias directly into the map to simulate a permanent alias registration.
        nameToClass.put(testAlias, String.class);
        assertTrue("Alias should be present after manual insertion", nameToClass.containsKey(testAlias));
        assertEquals("Alias should map to String.class", String.class, nameToClass.get(testAlias));

        // Now invoke the method under test.
        ClassUtilities.removePermanentClassAlias(testAlias);

        // Verify that the alias has been removed.
        assertFalse("Alias should have been removed by removePermanentClassAlias", nameToClass.containsKey(testAlias));
    }
}
