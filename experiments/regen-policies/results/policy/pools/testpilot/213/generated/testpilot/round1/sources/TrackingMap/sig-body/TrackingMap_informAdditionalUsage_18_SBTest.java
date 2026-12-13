package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 * The method should copy all read‑key entries from the supplied {@code TrackingMap}
 * into the current instance's internal {@code readKeys} collection.
 */
public class TrackingMap_informAdditionalUsage_18_SBTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Create two independent TrackingMap instances.
        TrackingMap<String, Integer> primary = new TrackingMap<>(new HashMap<>());
        TrackingMap<String, Integer> secondary = new TrackingMap<>(new HashMap<>());

        // Populate both maps with distinct entries.
        primary.put("alpha", 1);
        primary.put("beta", 2);
        secondary.put("gamma", 3);

        // Access a key in the primary map – this should register the key in its readKeys set.
        assertEquals(Integer.valueOf(1), primary.get("alpha"));

        // Verify (via reflection) that the primary map has recorded the read key.
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> primaryReadKeys = (Set<String>) readKeysField.get(primary);
        assertTrue("Primary map should have recorded the read key 'alpha'", primaryReadKeys.contains("alpha"));
        assertEquals(1, primaryReadKeys.size());

        // Verify that the secondary map has *no* read keys before the inform call.
        @SuppressWarnings("unchecked")
        Set<String> secondaryReadKeysBefore = (Set<String>) readKeysField.get(secondary);
        assertTrue("Secondary map should start with an empty read‑keys set", secondaryReadKeysBefore.isEmpty());

        // Invoke the method under test.
        secondary.informAdditionalUsage(primary);

        // After the call, the secondary map's readKeys set should contain the key(s) from the primary map.
        @SuppressWarnings("unchecked")
        Set<String> secondaryReadKeysAfter = (Set<String>) readKeysField.get(secondary);
        assertTrue("Secondary map should now contain the transferred read key 'alpha'",
                secondaryReadKeysAfter.contains("alpha"));
        assertEquals("Secondary map's read‑keys set should have exactly one element after transfer",
                1, secondaryReadKeysAfter.size());
    }
}
