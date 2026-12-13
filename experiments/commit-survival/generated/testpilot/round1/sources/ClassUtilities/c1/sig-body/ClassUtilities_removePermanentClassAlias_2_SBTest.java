package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class ClassUtilities_removePermanentClassAlias_2_SBTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // Obtain the private static map that holds the aliases
        Field mapField = ClassUtilities.class.getDeclaredField("nameToClass");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) mapField.get(null);

        // Ensure a clean state for the test alias
        final String testAlias = "TestAliasForRemoval";
        aliasMap.remove(testAlias);

        // Put a known alias into the map
        aliasMap.put(testAlias, String.class);
        assertTrue("Alias should be present before removal", aliasMap.containsKey(testAlias));

        // Invoke the method under test
        ClassUtilities.removePermanentClassAlias(testAlias);

        // Verify that the alias has been removed
        assertFalse("Alias should be removed after calling removePermanentClassAlias", aliasMap.containsKey(testAlias));

        // Also verify that calling the method with a non‑existent alias does not throw
        try {
            ClassUtilities.removePermanentClassAlias("NonExistentAlias");
        } catch (Exception e) {
            fail("removePermanentClassAlias should not throw when alias does not exist: " + e);
        }
    }
}
