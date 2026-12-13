package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // TrackingMap does not have a no‑arg constructor, so we wrap an empty HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map with a few entries, including a null key.
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 0);

        // Positive cases – keys that are present should return true.
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Map should contain a null key", map.containsKey(null));

        // Negative case – a key that was never added should return false.
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));
    }
}
