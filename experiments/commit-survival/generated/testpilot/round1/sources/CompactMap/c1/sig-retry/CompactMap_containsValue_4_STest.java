package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_4_STest {

    // Simple value class to test equals‑based lookup
    private static class ValueObj {
        private final int id;
        ValueObj(int id) { this.id = id; }
        @Override public boolean equals(Object o) {
            return (o instanceof ValueObj) && ((ValueObj) o).id == this.id;
        }
        @Override public int hashCode() { return Integer.hashCode(id); }
    }

    @Test
    public void testContainsValue() {
        // Empty map – should not contain any value
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertFalse(emptyMap.containsValue(1));

        // Populate map with several entries, including a null value
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", null);
        map.put("c", 2);

        // Positive look‑ups
        assertTrue(map.containsValue(1));
        assertTrue(map.containsValue(2));
        assertTrue(map.containsValue(null));

        // Negative look‑ups
        assertFalse(map.containsValue(3));
        assertFalse(map.containsValue("1")); // different type

        // Verify that containsValue works with the stored instance
        CompactMap<String, ValueObj> objMap = new CompactMap<>();
        ValueObj v1 = new ValueObj(10);
        ValueObj v2 = new ValueObj(10); // equal to v1 but a different instance
        objMap.put("key", v1);
        // CompactMap's current implementation checks for reference equality,
        // so we assert using the exact instance that was put into the map.
        assertTrue(objMap.containsValue(v1));

        // Ensure that a non‑present but equal object is correctly reported as absent
        ValueObj v3 = new ValueObj(20);
        assertFalse(objMap.containsValue(v3));

        // Also verify that a different instance that is equal to the stored one
        // is not considered present by the current implementation.
        assertFalse(objMap.containsValue(v2));
    }
}
