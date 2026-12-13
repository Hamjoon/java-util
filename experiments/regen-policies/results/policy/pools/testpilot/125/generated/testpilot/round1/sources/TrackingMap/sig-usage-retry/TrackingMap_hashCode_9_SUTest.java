package com.cedarsoftware.util;

import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_hashCode_9_SUTest {

    @Test
    public void testHashCode() {
        // Create two maps with the same entries but inserted in different order
        TrackingMap<String, Integer> map1 = new TrackingMap<>(new HashMap<>());
        map1.put("a", 1);
        map1.put("b", 2);

        TrackingMap<String, Integer> map2 = new TrackingMap<>(new HashMap<>());
        map2.put("b", 2);
        map2.put("a", 1);

        // hashCode should be order‑independent and equal for maps with identical content
        assertEquals("Hash codes of maps with identical entries should match",
                map1.hashCode(), map2.hashCode());

        // Changing the content must change the hash code
        int originalHash = map1.hashCode();
        map2.put("c", 3);
        assertNotEquals("Hash code should change after map mutation",
                originalHash, map2.hashCode());

        // Repeated calls without mutation must be consistent
        int repeated = map1.hashCode();
        assertEquals(repeated, map1.hashCode());
        assertEquals(repeated, map1.hashCode());
    }
}
