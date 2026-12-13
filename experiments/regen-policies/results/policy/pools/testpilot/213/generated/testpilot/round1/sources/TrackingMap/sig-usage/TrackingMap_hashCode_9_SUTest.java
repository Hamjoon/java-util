package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_hashCode_9_SUTest {

    @Test
    public void testHashCode() {
        // Prepare a regular HashMap with some entries
        Map<String, Integer> regular = new HashMap<>();
        regular.put("one", 1);
        regular.put("two", 2);

        // Prepare a TrackingMap with the same entries
        TrackingMap<String, Integer> tracking = new TrackingMap<>();
        tracking.put("one", 1);
        tracking.put("two", 2);

        // The hashCode of TrackingMap should equal the hashCode of an ordinary map with the same content
        assertEquals("HashCode should match underlying map", regular.hashCode(), tracking.hashCode());

        // Modify the TrackingMap – its hashCode must change accordingly
        tracking.put("three", 3);
        assertNotEquals("HashCode should change after modification", regular.hashCode(), tracking.hashCode());

        // A second TrackingMap with identical content should produce the same hashCode
        TrackingMap<String, Integer> tracking2 = new TrackingMap<>();
        tracking2.put("one", 1);
        tracking2.put("two", 2);
        tracking2.put("three", 3);
        assertEquals("Two TrackingMaps with same content should have same hashCode",
                     tracking.hashCode(), tracking2.hashCode());
    }
}
