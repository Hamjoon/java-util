package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link CompactMap#isDefaultCompactMap()}.
 */
public class CompactMap_isDefaultCompactMap_1_STest {

    /**
     * Retrieves the singleton default {@link CompactMap} instance using reflection.
     * The exact field name may vary between library versions, so this method
     * searches for any static field of type {@code CompactMap} that is likely
     * to be the default instance.
     *
     * @return the default CompactMap instance
     * @throws Exception if the default instance cannot be located
     */
    private CompactMap getDefaultCompactMap() throws Exception {
        // First, try the documented field name (if it exists in the current version)
        try {
            Field f = CompactMap.class.getDeclaredField("DEFAULT");
            if (Modifier.isStatic(f.getModifiers()) && CompactMap.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (CompactMap) f.get(null);
            }
        } catch (NoSuchFieldException ignored) {
            // continue with a more generic search
        }

        // Fallback: scan all declared fields for a static CompactMap field
        for (Field f : CompactMap.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && CompactMap.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (CompactMap) f.get(null);
            }
        }

        // If we reach this point, the default instance could not be found
        throw new NoSuchFieldException("No static CompactMap field representing the default instance was found.");
    }

    @Test
    public void testIsDefaultCompactMap() {
        CompactMap defaultMap;
        try {
            defaultMap = getDefaultCompactMap();
        } catch (Exception e) {
            fail("Unable to obtain the default CompactMap instance: " + e);
            return; // unreachable – fail already called
        }

        // The default instance must report true.
        assertTrue("The default CompactMap instance should report true for isDefaultCompactMap()",
                defaultMap.isDefaultCompactMap());

        // A freshly constructed CompactMap should not be the default instance.
        CompactMap mutableMap = new CompactMap();
        assertFalse("A new CompactMap instance should report false for isDefaultCompactMap()",
                mutableMap.isDefaultCompactMap());

        // Adding entries must not turn a mutable map into the default.
        mutableMap.put("key", "value");
        assertFalse("A CompactMap with entries should still report false for isDefaultCompactMap()",
                mutableMap.isDefaultCompactMap());
    }
}
