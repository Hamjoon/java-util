package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class TrackingMap_putAll_4_STest {

    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // 1. putAll on an empty TrackingMap should add all entries and
        //    record them as "added".
        // -----------------------------------------------------------------
        // TrackingMap does not have a no‑arg constructor; it expects an
        // initial map to wrap.  Supplying an empty HashMap satisfies the
        // constructor while still giving us a clean, empty TrackingMap.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());

        Map<String, Integer> firstBatch = new HashMap<>();
        firstBatch.put("alpha", 1);
        firstBatch.put("beta", 2);

        trackingMap.putAll(firstBatch);

        // verify map contents
        assertEquals(2, trackingMap.size());
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));
        assertEquals(Integer.valueOf(2), trackingMap.get("beta"));

        // verify tracking – both keys should be reported as added
        Set<String> added = trackingMap.getAdded();
        assertTrue(added.containsAll(firstBatch.keySet()));
        assertEquals(firstBatch.keySet().size(), added.size());

        // -----------------------------------------------------------------
        // 2. putAll with a mix of existing and new entries:
        //    - an existing key with the same value should not create a new
        //      entry in the "added" set,
        //    - an existing key with a different value should be considered
        //      an update,
        //    - a brand‑new key should be added to the "added" set.
        // -----------------------------------------------------------------
        Map<String, Integer> secondBatch = new HashMap<>();
        secondBatch.put("alpha", 1);   // same value – no change
        secondBatch.put("beta", 20);  // different value – update
        secondBatch.put("gamma", 3); // new entry

        trackingMap.putAll(secondBatch);

        // verify map contents after the second putAll
        assertEquals(3, trackingMap.size());
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));
        assertEquals(Integer.valueOf(20), trackingMap.get("beta"));
        assertEquals(Integer.valueOf(3), trackingMap.get("gamma"));

        // "alpha" was already present and unchanged – should still be in added,
        // not in updated.
        // "beta" changed value – should appear in the updated set.
        // "gamma" is new – should appear in the added set.
        Set<String> addedAfterSecond = trackingMap.getAdded();
        Set<String> updatedAfterSecond = trackingMap.getUpdated();

        assertTrue(addedAfterSecond.contains("alpha"));
        assertTrue(addedAfterSecond.contains("beta")); // originally added, still counted as added
        assertTrue(addedAfterSecond.contains("gamma"));
        assertEquals(3, addedAfterSecond.size());

        assertTrue(updatedAfterSecond.contains("beta"));
        assertEquals(1, updatedAfterSecond.size());

        // -----------------------------------------------------------------
        // 3. putAll with an empty map should leave the TrackingMap unchanged.
        // -----------------------------------------------------------------
        Map<String, Integer> empty = new HashMap<>();
        trackingMap.putAll(empty);

        assertEquals(3, trackingMap.size());
        assertEquals(Integer.valueOf(1), trackingMap.get("alpha"));
        assertEquals(Integer.valueOf(20), trackingMap.get("beta"));
        assertEquals(Integer.valueOf(3), trackingMap.get("gamma"));
        // tracking sets must stay the same
        assertEquals(addedAfterSecond, trackingMap.getAdded());
        assertEquals(updatedAfterSecond, trackingMap.getUpdated());
    }
}
