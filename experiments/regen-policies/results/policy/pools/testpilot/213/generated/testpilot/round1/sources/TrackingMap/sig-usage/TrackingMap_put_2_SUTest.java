package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TrackingMap_put_2_SUTest {

    @Test
    public void testPut() {
        // Create a fresh TrackingMap
        TrackingMap<String, String> map = new TrackingMap<>();

        // 1) First insertion – should behave like a normal map and be recorded as an addition
        String previous = map.put("key", "value1");
        assertNull("First put should return null (no previous value)", previous);
        assertEquals("Map must contain the newly inserted value", "value1", map.get("key"));
        // added entries should contain the key
        assertThat("Added entries should contain the new key", map.getAdded().keySet(), hasItem("key"));
        // no updates or removals yet
        assertTrue("Updated entries should be empty after first insertion", map.getUpdated().isEmpty());
        assertTrue("Removed entries should be empty after first insertion", map.getRemoved().isEmpty());

        // 2) Re‑inserting the same key/value – should return the existing value and not create any new tracking entry
        previous = map.put("key", "value1");
        assertEquals("Re‑inserting same value should return the existing value", "value1", previous);
        assertEquals("Map must still contain the original value", "value1", map.get("key"));
        // tracking collections must remain unchanged
        assertThat("Added entries should still contain the key", map.getAdded().keySet(), hasItem("key"));
        assertTrue("Updated entries should still be empty when value does not change", map.getUpdated().isEmpty());

        // 3) Updating the key with a different value – should return the old value and be recorded as an update
        previous = map.put("key", "value2");
        assertEquals("Updating existing key should return the old value", "value1", previous);
        assertEquals("Map must contain the new value after update", "value2", map.get("key"));
        // The key should now be present in the updated collection (and no longer only in added)
        assertThat("Updated entries should contain the key after a value change", map.getUpdated().keySet(), hasItem("key"));
        // Depending on implementation, the key may still be in added if it was never committed; we only assert that it is tracked as updated
        // No removals should have occurred
        assertTrue("Removed entries should still be empty after update", map.getRemoved().isEmpty());
    }
}
