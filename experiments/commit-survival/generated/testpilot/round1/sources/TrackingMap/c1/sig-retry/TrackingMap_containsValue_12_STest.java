package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_containsValue_12_STest {

    @Test
    public void testContainsValue() {
        // Simple primitive values, including null
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullVal", null);

        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Custom objects to verify equals() handling
        class Key {}
        class Value {
            final int id;
            Value(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof Value)) return false;
                return ((Value) o).id == this.id;
            }
            @Override public int hashCode() { return Integer.hashCode(id); }
        }

        TrackingMap<Key, Value> objMap = new TrackingMap<>(new HashMap<>());
        Value stored = new Value(10);
        objMap.put(new Key(), stored);

        // A different instance that is equal according to Value.equals()
        assertTrue("Map should contain an equal Value instance (id=10)",
                objMap.containsValue(new Value(10)));

        // A value that is not equal
        assertFalse("Map should not contain a Value with a different id (id=20)",
                objMap.containsValue(new Value(20)));
    }
}
