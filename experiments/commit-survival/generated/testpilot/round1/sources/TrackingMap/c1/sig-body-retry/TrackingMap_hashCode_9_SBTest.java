package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class TrackingMap_hashCode_9_SBTest {

    @Test
    public void testHashCode() {
        // Empty map – hashCode should match that of an empty HashMap (which is 0)
        TrackingMap<String, Integer> tm = new TrackingMap<String, Integer>();
        assertEquals(0, tm.hashCode());

        // Populate the map and compare against a plain HashMap with the same entries
        tm.put("alpha", 1);
        tm.put("beta", 2);
        Map<String, Integer> reference = new HashMap<>();
        reference.put("alpha", 1);
        reference.put("beta", 2);
        assertEquals(reference.hashCode(), tm.hashCode());

        // Change the map and verify the hashCode updates accordingly
        tm.remove("alpha");
        reference.remove("alpha");
        assertEquals(reference.hashCode(), tm.hashCode());

        // Add another entry and re‑check
        tm.put("gamma", 3);
        reference.put("gamma", 3);
        assertEquals(reference.hashCode(), tm.hashCode());
    }
}
