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
 * Tests the {@code putAll} method of {@link TrackingMap}.
 */
public class TrackingMap_putAll_4_STest {

    @Test
    public void testPutAll() {
        // Arrange – create an empty TrackingMap and a source map with two entries
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 10);
        source.put("beta", 20);

        // Act – put all entries from the source map into the TrackingMap
        trackingMap.putAll(source);

        // Assert – the map now contains both entries with the correct values
        assertEquals("Map should contain exactly two entries", 2, trackingMap.size());
        assertEquals(Integer.valueOf(10), trackingMap.get("alpha"));
        assertEquals(Integer.valueOf(20), trackingMap.get("beta"));

        // The TrackingMap should have recorded both keys as added
        Set<String> added = trackingMap.getAdded();
        assertNotNull("Added set must not be null", added);
        assertThat("Added keys should be alpha and beta", added,
                Matchers.containsInAnyOrder("alpha", "beta"));

        // No keys should be reported as removed or updated after a fresh putAll
        assertTrue("Removed set should be empty", trackingMap.getRemoved().isEmpty());
        assertTrue("Updated set should be empty", trackingMap.getUpdated().isEmpty());
    }
}
