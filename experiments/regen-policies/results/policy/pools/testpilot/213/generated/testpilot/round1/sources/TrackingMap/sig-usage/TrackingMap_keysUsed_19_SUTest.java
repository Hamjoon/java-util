package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class TrackingMap_keysUsed_19_SUTest {

    @Test
    public void testKeysUsed() {
        // Prepare a source map with three entries
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        // Wrap it with TrackingMap
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(source);

        // No keys have been accessed yet
        assertTrue("Initially keysUsed should be empty", trackingMap.keysUsed().isEmpty());

        // Access some keys via different map operations
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));          // get() accesses "a"
        assertTrue(trackingMap.containsKey("b"));                       // containsKey() accesses "b"

        // Retrieve the set of used keys
        Set<String> usedKeys = trackingMap.keysUsed();

        // Verify that only the accessed keys are reported
        assertThat("keysUsed should contain exactly 'a' and 'b'",
                usedKeys, Matchers.containsInAnyOrder("a", "b"));
        assertFalse("keysUsed should not contain 'c'", usedKeys.contains("c"));
    }
}
