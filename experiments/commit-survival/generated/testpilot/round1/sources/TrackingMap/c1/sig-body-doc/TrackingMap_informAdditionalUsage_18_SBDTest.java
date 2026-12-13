package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_18_SBDTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Create first TrackingMap and read a key from it
        TrackingMap<String, Integer> primary = new TrackingMap<>(new HashMap<>());
        primary.put("alpha", 1);
        // Access the key to register it as "read"
        primary.get("alpha");

        // Create second TrackingMap and read a different key from it
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.put("beta", 2);
        additional.get("beta");

        // Use reflection to obtain the private readKeys sets
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> primaryReadKeys = (Set<String>) readKeysField.get(primary);
        @SuppressWarnings("unchecked")
        Set<String> additionalReadKeys = (Set<String>) readKeysField.get(additional);

        // Verify initial state before merging
        assertEquals(1, primaryReadKeys.size());
        assertTrue(primaryReadKeys.contains("alpha"));
        assertEquals(1, additionalReadKeys.size());
        assertTrue(additionalReadKeys.contains("beta"));

        // Merge the additional usage into the primary map
        primary.informAdditionalUsage(additional);

        // After merging, primary should contain both keys, additional unchanged
        assertEquals(2, primaryReadKeys.size());
        assertTrue(primaryReadKeys.contains("alpha"));
        assertTrue(primaryReadKeys.contains("beta"));

        // Ensure the additional map's readKeys set is still unchanged
        assertEquals(1, additionalReadKeys.size());
        assertTrue(additionalReadKeys.contains("beta"));
    }
}
