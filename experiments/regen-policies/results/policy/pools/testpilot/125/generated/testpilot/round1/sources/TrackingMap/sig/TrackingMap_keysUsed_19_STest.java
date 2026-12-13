package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code keysUsed()} method of {@link TrackingMap}.
 */
public class TrackingMap_keysUsed_19_STest {

    @Test
    public void testKeysUsed() {
        // Arrange: create a TrackingMap with three entries.
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);
        trackingMap.put("alpha", 1);
        trackingMap.put("beta", 2);
        trackingMap.put("gamma", 3);

        // No keys have been accessed yet, so keysUsed() should be empty.
        assertTrue("keysUsed should be empty before any access", trackingMap.keysUsed().isEmpty());

        // Act: access two of the keys via different map operations.
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));      // get() marks "alpha" as used
        assertTrue(trackingMap.containsKey("beta"));                    // containsKey() marks "beta" as used
        // "gamma" is never accessed.

        // Assert: keysUsed() now contains exactly the accessed keys.
        Set<String> usedKeys = trackingMap.keysUsed();
        assertEquals("Exactly two keys should be reported as used", 2, usedKeys.size());
        assertThat("Used keys should be alpha and beta (order independent)",
                usedKeys, Matchers.containsInAnyOrder("alpha", "beta"));
        assertFalse("Unused key gamma should not appear in keysUsed()", usedKeys.contains("gamma"));
    }
}
