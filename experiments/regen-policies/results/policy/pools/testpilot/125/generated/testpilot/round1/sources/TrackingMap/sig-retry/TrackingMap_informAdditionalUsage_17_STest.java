package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code informAdditionalUsage(Collection<K>)} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_17_STest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Create a TrackingMap and populate it with a couple of entries.
        // TrackingMap does not have a no‑arg constructor, so we supply an empty backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta",  2);

        // Access the private usage tracking field via reflection.
        Field usageField = TrackingMap.class.getDeclaredField("usage");
        usageField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Integer> usage = (Map<String, Integer>) usageField.get(map);

        // Initially the usage map should be empty.
        assertTrue("Usage map should start empty", usage.isEmpty());

        // Inform the map that key "alpha" was used elsewhere.
        map.informAdditionalUsage(Collections.singleton("alpha"));

        // After the first call the usage count for "alpha" should be 1.
        assertThat("Usage count for 'alpha' after first inform", usage.get("alpha"), Matchers.is(1));
        assertNull("No usage entry should exist for 'beta' yet", usage.get("beta"));

        // Call the method a second time with the same key.
        map.informAdditionalUsage(Collections.singleton("alpha"));

        // The usage count for "alpha" should now be incremented to 2.
        assertThat("Usage count for 'alpha' after second inform", usage.get("alpha"), Matchers.is(2));

        // Verify that informing with a key that is not present in the map still creates a usage entry.
        map.informAdditionalUsage(Collections.singleton("gamma"));
        assertThat("Usage count for unknown key 'gamma' should be 1", usage.get("gamma"), Matchers.is(1));
    }
}
