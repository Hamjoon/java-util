package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_2_STest {

    /**
     * Helper that extracts the internal alias‑to‑class map from {@link ClassUtilities}
     * via reflection.  The map is expected to be a {@code Map<String,Class<?>>}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getAliasMap() throws Exception {
        Field f = ClassUtilities.class.getDeclaredField("classAliasMap");
        f.setAccessible(true);
        return (Map<String, Class<?>>) f.get(null);
    }

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // Define a unique alias for the test
        String alias = "TestArrayListAlias";

        // Ensure a clean state – any previous registration of this alias is removed
        ClassUtilities.removePermanentClassAlias(alias);

        // Register the alias permanently for java.util.ArrayList.
        // The current API expects the fully‑qualified class name as a String.
        ClassUtilities.addPermanentClassAlias(alias, java.util.ArrayList.class.getName());

        // Verify that the alias resolves to the expected class via the internal map
        Map<String, Class<?>> aliasMap = getAliasMap();
        assertTrue("Alias should be present after registration", aliasMap.containsKey(alias));
        assertEquals("Alias should map to java.util.ArrayList", java.util.ArrayList.class, aliasMap.get(alias));

        // Now remove the permanent alias
        ClassUtilities.removePermanentClassAlias(alias);

        // The alias should no longer be present in the map
        aliasMap = getAliasMap(); // re‑fetch in case the map was replaced internally
        assertFalse("Alias should be removed after calling removePermanentClassAlias", aliasMap.containsKey(alias));

        // Removing a non‑existent alias must not throw an exception
        ClassUtilities.removePermanentClassAlias(alias);
    }
}
