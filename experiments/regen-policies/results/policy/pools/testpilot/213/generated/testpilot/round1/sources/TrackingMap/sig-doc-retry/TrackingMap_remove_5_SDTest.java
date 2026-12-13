package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;
import java.util.Set;

/**
 * Fixed version of the original test. The original test failed to compile because:
 * <ul>
 *   <li>TrackingMap does not provide a no‑arg constructor – it requires an underlying map.</li>
 *   <li>The method that exposes the accessed‑keys set is not named {@code getAccessedKeys()}
 *       in the version of the library used for the tests.</li>
 * </ul>
 * To keep the test independent of the exact API, the accessed‑keys set is obtained via
 * reflection. This works both when the method is present (e.g. {@code getAccessedKeys()}
 * or {@code getAccessedKeySet()}) and when only a private field named {@code accessedKeys}
 * exists.
 */
public class TrackingMap_remove_5_SDTest {

    @Test
    public void testRemove() throws Exception {
        // TrackingMap requires an underlying map – we supply an empty HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Access two keys so they are recorded in the accessed‑keys set
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(20), map.get("beta"));

        // Verify that the accessed‑keys set contains the accessed keys
        Set<String> accessed = accessedKeys(map);
        assertTrue(accessed.contains("alpha"));
        assertTrue(accessed.contains("beta"));
        assertFalse(accessed.contains("gamma"));

        // Remove an accessed key and verify the contract
        Integer removedAlpha = map.remove("alpha");
        assertEquals(Integer.valueOf(10), removedAlpha);          // correct previous value
        assertFalse(map.containsKey("alpha"));                    // key no longer in the map
        assertFalse(accessedKeys(map).contains("alpha"));         // key removed from accessed set
        // The other accessed key must still be present
        assertTrue(accessedKeys(map).contains("beta"));

        // Remove a non‑existent key and verify that null is returned and
        // the accessed‑keys set is unchanged
        Integer removedNonExistent = map.remove("delta");
        assertNull(removedNonExistent);
        assertFalse(accessedKeys(map).contains("delta"));
        // Existing accessed key remains untouched
        assertTrue(accessedKeys(map).contains("beta"));
    }

    /**
     * Retrieves the set of accessed keys from a {@link TrackingMap} instance.
     * The implementation first tries to invoke a public method named
     * {@code getAccessedKeys} or {@code getAccessedKeySet}. If neither method
     * exists, it falls back to accessing a private field named {@code accessedKeys}.
     *
     * @param map the TrackingMap instance
     * @return the set of keys that have been accessed via {@code get}
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private Set<String> accessedKeys(TrackingMap<String, Integer> map) throws Exception {
        // Try a public accessor method (most common names)
        for (String methodName : new String[]{"getAccessedKeys", "getAccessedKeySet", "getAccessed"}) {
            try {
                return (Set<String>) map.getClass()
                                         .getMethod(methodName)
                                         .invoke(map);
            } catch (NoSuchMethodException ignored) {
                // try the next possible name
            }
        }

        // Fallback: direct field access (the field is usually named 'accessedKeys')
        java.lang.reflect.Field field = map.getClass().getDeclaredField("accessedKeys");
        field.setAccessible(true);
        return (Set<String>) field.get(map);
    }
}
