package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_containsValue_12_STest {

    @Test
    public void testContainsValue() {
        // Create a TrackingMap and populate it with several entries
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Positive checks – values that are present
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain value 3", map.containsValue(3));

        // Negative check – value that is not present
        assertFalse("Map should not contain value 99", map.containsValue(99));

        // Null handling – add a null value and verify detection
        map.put("nullKey", null);
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Ensure that containsValue works with objects that rely on equals()
        class ValueWrapper {
            final int id;
            ValueWrapper(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof ValueWrapper)) return false;
                return ((ValueWrapper) o).id == this.id;
            }
            @Override public int hashCode() { return Integer.hashCode(id); }
        }

        TrackingMap<String, ValueWrapper> objMap = new TrackingMap<String, ValueWrapper>();
        ValueWrapper vw1 = new ValueWrapper(10);
        ValueWrapper vw2 = new ValueWrapper(20);
        objMap.put("a", vw1);
        objMap.put("b", vw2);

        // Direct reference – should be true
        assertTrue("Map should contain the exact ValueWrapper instance", objMap.containsValue(vw1));

        // Different instance but equal – should also be true
        ValueWrapper vw1Copy = new ValueWrapper(10);
        assertTrue("Map should contain an equal ValueWrapper instance", objMap.containsValue(vw1Copy));

        // Non‑existent value – should be false
        ValueWrapper vw3 = new ValueWrapper(30);
        assertFalse("Map should not contain a ValueWrapper that was never added", objMap.containsValue(vw3));
    }
}
