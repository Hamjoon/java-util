package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 * The test verifies that the set of keys read from an additional {@code TrackingMap}
 * is merged into the calling map's internal {@code readKeys} collection.
 */
public class TrackingMap_informAdditionalUsage_18_SBDTest {

    /**
     * Creates two {@code TrackingMap} instances, reads a key from the additional map,
     * invokes {@code informAdditionalUsage} on the primary map and asserts that the
     * primary map's recorded read‑keys now contain the key read from the additional map.
     */
    @Test
    public void testInformAdditionalUsage() throws Exception {
        // ----- arrange -----
        // Primary map (empty read set initially)
        Map<String, Integer> primaryBacking = new HashMap<>();
        primaryBacking.put("x", 1);
        primaryBacking.put("y", 2);
        TrackingMap<String, Integer> primary = new TrackingMap<>(primaryBacking);

        // Additional map – we will read a key from it to populate its readKeys set
        Map<String, Integer> additionalBacking = new HashMap<>();
        additionalBacking.put("a", 10);
        additionalBacking.put("b", 20);
        TrackingMap<String, Integer> additional = new TrackingMap<>(additionalBacking);

        // Perform a read on the additional map – this should add "a" to its readKeys
        assertEquals(Integer.valueOf(10), additional.get("a"));

        // Verify via reflection that "a" is indeed recorded in additional's readKeys
        Set<?> additionalReadKeys = (Set<?>) getPrivateField(additional, "readKeys");
        assertTrue("Additional map should have recorded key 'a'", additionalReadKeys.contains("a"));
        assertFalse("Additional map should not have recorded key 'b'", additionalReadKeys.contains("b"));

        // ----- act -----
        // Merge the usage information from the additional map into the primary map
        primary.informAdditionalUsage(additional);

        // ----- assert -----
        // The primary map's readKeys should now contain the key read from the additional map
        Set<?> primaryReadKeys = (Set<?>) getPrivateField(primary, "readKeys");
        assertTrue("Primary map should have merged key 'a' from additional map", primaryReadKeys.contains("a"));
        // It should not contain "b" because it was never read in the additional map
        assertFalse("Primary map should not contain key 'b' (never read)", primaryReadKeys.contains("b"));
    }

    /**
     * Utility method to obtain the value of a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
