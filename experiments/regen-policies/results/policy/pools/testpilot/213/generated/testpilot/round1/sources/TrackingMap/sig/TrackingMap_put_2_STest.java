package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the {@code put(K,V)} method of {@link TrackingMap}.
 * The test verifies:
 * <ul>
 *   <li>Return value of {@code put}</li>
 *   <li>Correct storage of the new entry</li>
 *   <li>Proper population of the tracking maps (added, removed, changed)</li>
 *   <li>Behaviour when the same key is updated after the initial insertion</li>
 * </ul>
 */
public class TrackingMap_put_2_STest {

    @Test
    public void testPut() {
        // -----------------------------------------------------------------
        // 1. Insert a brand‑new entry
        // -----------------------------------------------------------------
        TrackingMap<String, Integer> map = new TrackingMap<>();

        // map is initially empty
        assertTrue("Map should start empty", map.isEmpty());

        // first put – no previous value
        Integer previous = map.put("alpha", 10);
        assertNull("First put should return null", previous);
        assertEquals("Value should be stored", Integer.valueOf(10), map.get("alpha"));

        // tracking maps after first insertion
        Map<String, Integer> added = map.getAdded();
        Map<String, Integer> removed = map.getRemoved();
        Map<String, Integer> changed = map.getChanged();

        assertTrue("Added map must contain the new key", added.containsKey("alpha"));
        assertEquals("Added map must hold the new value", Integer.valueOf(10), added.get("alpha"));
        assertTrue("Removed map must be empty after first put", removed.isEmpty());
        assertTrue("Changed map must be empty after first put", changed.isEmpty());

        // -----------------------------------------------------------------
        // 2. Update the same key with a different value
        // -----------------------------------------------------------------
        Integer previous2 = map.put("alpha", 20);
        assertEquals("Second put should return the old value", Integer.valueOf(10), previous2);
        assertEquals("Map must contain the updated value", Integer.valueOf(20), map.get("alpha"));

        // After an update of a key that is already in the "added" set,
        // the key should remain in the added map with its latest value.
        // No entry should appear in the changed map because the key is still
        // considered a brand‑new addition.
        added = map.getAdded();   // re‑fetch in case the implementation returns a new view
        changed = map.getChanged();

        assertTrue("Added map must still contain the key after update", added.containsKey("alpha"));
        assertEquals("Added map must reflect the latest value", Integer.valueOf(20), added.get("alpha"));
        assertTrue("Changed map must stay empty when updating an added key", changed.isEmpty());

        // -----------------------------------------------------------------
        // 3. Insert a second key and then remove it – net effect should be no change
        // -----------------------------------------------------------------
        map.put("beta", 30);
        map.remove("beta");

        // The key "beta" was added and then removed within the same tracking session,
        // therefore it should disappear from both added and removed maps.
        added = map.getAdded();
        removed = map.getRemoved();

        assertFalse("Added map must not contain a key that was added then removed", added.containsKey("beta"));
        assertFalse("Removed map must not contain a key that was added then removed", removed.containsKey("beta"));
    }
}
