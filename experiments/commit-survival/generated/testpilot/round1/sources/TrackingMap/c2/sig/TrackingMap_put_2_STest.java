package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code put(K,V)} method of {@link TrackingMap}.
 */
public class TrackingMap_put_2_STest {

    @Test
    public void testPut() {
        // Arrange – create a TrackingMap backed by a plain HashMap
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        // Act – put a new entry
        Integer firstReturn = tm.put("alpha", 1);

        // Assert – first put returns null (no previous value) and the entry is recorded as added
        assertNull("First put should return null for a new key", firstReturn);
        assertEquals("Value should be stored after first put", Integer.valueOf(1), tm.get("alpha"));
        assertTrue("Added map should contain the new key", tm.getAdded().containsKey("alpha"));
        assertTrue("Updated map should be empty after first put", tm.getUpdated().isEmpty());
        assertTrue("Removed map should be empty after first put", tm.getRemoved().isEmpty());

        // Act – put the same key with a different value
        Integer secondReturn = tm.put("alpha", 2);

        // Assert – second put returns the previous value and the entry is recorded as updated
        assertEquals("Second put should return the previous value", Integer.valueOf(1), secondReturn);
        assertEquals("Value should be updated after second put", Integer.valueOf(2), tm.get("alpha"));
        assertTrue("Updated map should contain the key after a value change", tm.getUpdated().containsKey("alpha"));
        // The key remains in the added map because it was added in this tracking session
        assertTrue("Added map should still contain the key after an update", tm.getAdded().containsKey("alpha"));
        assertTrue("Removed map should still be empty", tm.getRemoved().isEmpty());
    }
}
