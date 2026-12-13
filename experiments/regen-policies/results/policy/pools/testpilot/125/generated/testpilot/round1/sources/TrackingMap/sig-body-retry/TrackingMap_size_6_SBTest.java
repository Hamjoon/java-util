package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#size()}.
 */
public class TrackingMap_size_6_SBTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap and verify its initial size is zero.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertEquals("Initial size should be 0", 0, map.size());

        // Add two entries and verify the size reflects the number of entries.
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Size after adding two entries should be 2", 2, map.size());

        // Remove one entry and verify the size decreases accordingly.
        map.remove("one");
        assertEquals("Size after removing one entry should be 1", 1, map.size());

        // Clear the map and verify the size returns to zero.
        map.clear();
        assertEquals("Size after clear should be 0", 0, map.size());

        // Verify that size() matches the underlying internal map size via a mock.
        // This also demonstrates that size() simply forwards to internalMap.size().
        TrackingMap<String, Integer> spyMap = Mockito.spy(new TrackingMap<>(new HashMap<>()));
        spyMap.put("alpha", 10);
        spyMap.put("beta", 20);
        // Force internalMap size call through the spy.
        int reportedSize = spyMap.size();
        // The spy should have called size() exactly once on the real object.
        Mockito.verify(spyMap, Mockito.times(1)).size();
        assertThat("Spy-reported size should match expected", reportedSize, Matchers.is(2));
    }
}
