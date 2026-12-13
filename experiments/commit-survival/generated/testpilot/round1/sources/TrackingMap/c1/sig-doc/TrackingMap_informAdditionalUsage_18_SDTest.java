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
 */
public class TrackingMap_informAdditionalUsage_18_SDTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create the primary TrackingMap and populate it with a single entry.
        // --------------------------------------------------------------------
        Map<String, Integer> primaryBacking = new HashMap<>();
        primaryBacking.put("alpha", 10);
        TrackingMap<String, Integer> primary = new TrackingMap<>(primaryBacking);

        // Access a key in the primary map so that it has at least one used key.
        primary.get("alpha");   // marks "alpha" as used

        // --------------------------------------------------------------------
        // 2. Create a secondary TrackingMap that contains a *different* key.
        //    Access that key so it becomes a "used" key in the secondary map.
        // --------------------------------------------------------------------
        Map<String, Integer> secondaryBacking = new HashMap<>();
        secondaryBacking.put("beta", 20);
        TrackingMap<String, Integer> secondary = new TrackingMap<>(secondaryBacking);

        // Mark "beta" as used in the secondary map.
        secondary.get("beta");

        // --------------------------------------------------------------------
        // 3. Verify pre‑conditions:
        //    - The primary map does NOT contain the key "beta".
        //    - The secondary map has recorded "beta" as a used key.
        // --------------------------------------------------------------------
        assertFalse("Primary map should not contain key \"beta\" before informAdditionalUsage",
                primary.containsKey("beta"));

        // The internal set of used keys is private; we obtain it via reflection.
        Set<String> secondaryUsed = (Set<String>) getPrivateField(secondary, "keysUsed");
        assertTrue("Secondary map must have recorded key \"beta\" as used", secondaryUsed.contains("beta"));

        // --------------------------------------------------------------------
        // 4. Call informAdditionalUsage on the primary map, passing the secondary.
        // --------------------------------------------------------------------
        primary.informAdditionalUsage(secondary);

        // --------------------------------------------------------------------
        // 5. Verify post‑conditions:
        //    - The primary map's internal used‑key set now contains "beta".
        //    - The primary map still does not contain "beta" as a real entry.
        // --------------------------------------------------------------------
        Set<String> primaryUsed = (Set<String>) getPrivateField(primary, "keysUsed");
        assertTrue("Primary map should have merged used key \"beta\" after informAdditionalUsage",
                primaryUsed.contains("beta"));

        assertFalse("Primary map should still not contain key \"beta\" as a real entry",
                primary.containsKey("beta"));
    }

    /**
     * Helper that uses reflection to obtain the value of a private field.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the private field
     * @return the field's value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
