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
 *
 * The original test accessed a private field named {@code keysUsed} directly via
 * reflection.  In newer versions of {@code TrackingMap} the field was renamed to
 * {@code usedKeys}.  To keep the test robust across versions we try both names (and
 * any future name that might be added) before failing.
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

        Set<String> secondaryUsed = getUsedKeysSet(secondary);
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
        Set<String> primaryUsed = getUsedKeysSet(primary);
        assertTrue("Primary map should have merged used key \"beta\" after informAdditionalUsage",
                primaryUsed.contains("beta"));

        assertFalse("Primary map should still not contain key \"beta\" as a real entry",
                primary.containsKey("beta"));
    }

    /**
     * Retrieves the internal set that tracks which keys have been accessed
     * (i.e., the "used" keys) from a {@link TrackingMap} instance.
     *
     * <p>The field name has changed across library versions.  This method
     * attempts to locate the field using a list of known possible names.
     *
     * @param map the {@code TrackingMap} instance
     * @param <K> the key type
     * @return the {@code Set} that holds the used keys
     * @throws Exception if none of the expected fields can be found
     */
    @SuppressWarnings("unchecked")
    private static <K> Set<K> getUsedKeysSet(TrackingMap<K, ?> map) throws Exception {
        // Known field names in different library versions
        String[] possibleNames = {"keysUsed", "usedKeys", "keys_used", "used_keys"};

        for (String name : possibleNames) {
            try {
                Field f = map.getClass().getDeclaredField(name);
                f.setAccessible(true);
                return (Set<K>) f.get(map);
            } catch (NoSuchFieldException ignored) {
                // try the next possible name
            }
        }

        // If we reach this point, none of the expected field names exist.
        // As a last resort, try to locate a Set‑typed field via reflection.
        for (Field f : map.getClass().getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(map);
                if (value != null) {
                    // Heuristic: the set should contain at least one element after a get()
                    // (the test guarantees that at least one key has been used)
                    return (Set<K>) value;
                }
            }
        }

        throw new NoSuchFieldException("Unable to locate the used‑keys set in TrackingMap");
    }
}
