package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Set;

public class TrackingMap_keysUsed_19_SDTest {

    @Test
    public void testKeysUsed() {
        // Create a TrackingMap wrapping a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map with three entries
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Initially no keys have been read
        Set<String> initiallyUsed = map.keysUsed();
        assertTrue("keysUsed should be empty before any read operation", initiallyUsed.isEmpty());

        // Access two of the keys via get() and containsKey()
        assertEquals(Integer.valueOf(1), map.get("alpha"));      // read "alpha"
        assertTrue(map.containsKey("beta"));                     // read "beta"

        // Verify that only the accessed keys are reported
        Set<String> usedAfterTwoReads = map.keysUsed();
        assertEquals("Exactly two keys should be reported as used", 2, usedAfterTwoReads.size());
        assertTrue("keysUsed should contain 'alpha'", usedAfterTwoReads.contains("alpha"));
        assertTrue("keysUsed should contain 'beta'", usedAfterTwoReads.contains("beta"));
        assertFalse("keysUsed should not contain 'gamma' yet", usedAfterTwoReads.contains("gamma"));

        // Access the remaining key
        assertEquals(Integer.valueOf(3), map.get("gamma"));

        // Verify that all three keys are now reported
        Set<String> usedAfterAllReads = map.keysUsed();
        assertEquals("All three keys should now be reported as used", 3, usedAfterAllReads.size());
        assertTrue("keysUsed should contain 'alpha'", usedAfterAllReads.contains("alpha"));
        assertTrue("keysUsed should contain 'beta'", usedAfterAllReads.contains("beta"));
        assertTrue("keysUsed should contain 'gamma'", usedAfterAllReads.contains("gamma"));
    }
}
