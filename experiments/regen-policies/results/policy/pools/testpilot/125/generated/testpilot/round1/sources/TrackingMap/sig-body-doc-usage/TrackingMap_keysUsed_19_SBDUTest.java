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
 * Tests the {@link TrackingMap#keysUsed()} method.
 */
public class TrackingMap_keysUsed_19_SBDUTest {

    @Test
    public void testKeysUsed() {
        // Arrange: create a source map with three entries
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);
        source.put("gamma", 3);

        // Wrap the source map with a TrackingMap
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(source);

        // Act: access two of the keys via get() and containsKey()
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));      // access via get
        assertTrue(trackingMap.containsKey("beta"));                    // access via containsKey

        // Do NOT access "gamma"

        // Retrieve the set of used keys
        Set<String> usedKeys = trackingMap.keysUsed();

        // Assert: the set contains exactly the accessed keys
        assertThat("Used keys should contain only the accessed keys",
                usedKeys, Matchers.containsInAnyOrder("alpha", "beta"));

        // Additional sanity checks
        assertEquals("Exactly two keys should be reported as used", 2, usedKeys.size());
        assertFalse("Unaccessed key should not be reported", usedKeys.contains("gamma"));
    }
}
