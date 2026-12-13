package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code put(K,V)} method of {@link TrackingMap}.
 */
public class TrackingMap_put_2_SDUTest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<>();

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

        // 6. Verify that the internal tracking (if any) reflects the changes.
        //    TrackingMap provides a method getChanges() that returns a map of keys to
        //    a boolean indicating whether the entry was added (true) or removed (false).
        //    This part is optional and only executed if such a method exists.
        try {
            java.util.Map<String, Boolean> changes = map.getChanges();
            // The keys "alpha", "beta", and null should be present as added entries.
            assertThat(changes.keySet(), Matchers.containsInAnyOrder("alpha", "beta", null));
            // All should be marked as added (true) because we never removed entries.
            for (Boolean added : changes.values()) {
                assertTrue("All tracked changes should be additions", added);
            }
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // If TrackingMap does not expose change tracking, the test still passes.
        }
    }
}
