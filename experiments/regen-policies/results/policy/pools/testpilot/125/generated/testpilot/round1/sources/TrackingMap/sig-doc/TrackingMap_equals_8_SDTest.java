package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_equals_8_SDTest {

    @Test
    public void testEquals() {
        // Same instance should be equal
        TrackingMap<String, Integer> mapA = new TrackingMap<>();
        mapA.put("x", 10);
        mapA.put("y", 20);
        assertTrue("Map should be equal to itself", mapA.equals(mapA));

        // Different instance with same entries should be equal
        TrackingMap<String, Integer> mapB = new TrackingMap<>();
        mapB.put("x", 10);
        mapB.put("y", 20);
        assertTrue("Maps with identical contents should be equal", mapA.equals(mapB));
        assertTrue("Equality should be symmetric", mapB.equals(mapA));

        // Different instance with different entries should not be equal
        TrackingMap<String, Integer> mapC = new TrackingMap<>();
        mapC.put("x", 10);
        mapC.put("y", 99); // different value
        assertFalse("Maps with different values should not be equal", mapA.equals(mapC));

        // Different size should not be equal
        TrackingMap<String, Integer> mapD = new TrackingMap<>();
        mapD.put("x", 10);
        assertFalse("Maps with different sizes should not be equal", mapA.equals(mapD));

        // Null should not be equal
        assertFalse("Map should not be equal to null", mapA.equals(null));

        // Object of another type should not be equal
        Object other = new Object();
        assertFalse("Map should not be equal to an unrelated object", mapA.equals(other));

        // After mutating mapB, equality should reflect the change
        mapB.put("z", 30);
        assertFalse("Maps should not be equal after one is mutated", mapA.equals(mapB));
    }
}
