package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

/**
 * Tests the {@code put(K,V)} method of {@link TrackingMap}.
 */
public class TrackingMap_put_2_SDUTest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap.  The concrete TrackingMap implementation
        // requires an underlying map to be supplied, so we pass an empty HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // 1. Inserting a new key should return null and increase the size
        Integer previous = map.put("alpha", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Map size should be 1 after first insertion", 1, map.size());
        assertEquals("Value associated with 'alpha' should be 1", Integer.valueOf(1), map.get("alpha"));

        // 2. Inserting another new key
        previous = map.put("beta", 2);
        assertNull("Second insertion of a new key should return null", previous);
        assertEquals("Map size should be 2 after second insertion", 2, map.size());
        assertEquals("Value associated with 'beta' should be 2", Integer.valueOf(2), map.get("beta"));

        // 3. Updating an existing key should return the old value and keep size unchanged
        previous = map.put("alpha", 10);
        assertEquals("Updating existing key should return previous value", Integer.valueOf(1), previous);
        assertEquals("Map size should remain 2 after updating existing key", 2, map.size());
        assertEquals("Value associated with 'alpha' should be updated to 10", Integer.valueOf(10), map.get("alpha"));

        // 4. Inserting a null key (if supported) – behavior depends on implementation;
        //    TrackingMap mirrors java.util.HashMap semantics, so null keys are allowed.
        previous = map.put(null, 99);
        assertNull("First insertion of null key should return null", previous);
        assertEquals("Map should contain the null key", Integer.valueOf(99), map.get(null));

        // 5. Updating the null key should return the previous value
        previous = map.put(null, 100);
        assertEquals("Updating null key should return previous value", Integer.valueOf(99), previous);
        assertEquals("Null key should now map to 100", Integer.valueOf(100), map.get(null));

        // 6. Optional: verify internal tracking if the method exists.
        //    The test tolerates the absence of a getChanges() method.
        try {
            java.lang.reflect.Method m = map.getClass().getMethod("getChanges");
            @SuppressWarnings("unchecked")
            java.util.Map<String, Boolean> changes = (java.util.Map<String, Boolean>) m.invoke(map);
            // The keys "alpha", "beta", and null should be present as added entries.
            assertTrue("Changes should contain key 'alpha'", changes.containsKey("alpha"));
            assertTrue("Changes should contain key 'beta'", changes.containsKey("beta"));
            assertTrue("Changes should contain null key", changes.containsKey(null));
            // All should be marked as additions (true) because we never removed entries.
            for (Boolean added : changes.values()) {
                assertTrue("All tracked changes should be additions", added);
            }
        } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException ignored) {
            // If TrackingMap does not expose change tracking, the test still passes.
        }
    }
}
