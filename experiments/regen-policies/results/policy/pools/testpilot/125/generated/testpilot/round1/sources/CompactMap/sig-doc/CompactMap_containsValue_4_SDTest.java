package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_4_SDTest {

    @Test
    public void testContainsValue() {
        // Create a CompactMap and populate it with several entries,
        // including a null value to verify null handling.
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Positive cases: the map should report that it contains the values we added.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Negative case: a value that was never added must not be reported as present.
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Remove an entry and verify that the value is no longer reported.
        map.remove("one");
        assertFalse("After removal, map should not contain value 1", map.containsValue(1));

        // Verify that containsValue works with objects that rely on equals().
        // Use a custom wrapper that defines equality based on its internal int.
        class IntWrapper {
            final int v;
            IntWrapper(int v) { this.v = v; }
            @Override public boolean equals(Object o) {
                return (o instanceof IntWrapper) && ((IntWrapper) o).v == this.v;
            }
            @Override public int hashCode() { return Integer.hashCode(v); }
        }

        CompactMap<String, IntWrapper> objMap = new CompactMap<>();
        objMap.put("a", new IntWrapper(10));
        objMap.put("b", new IntWrapper(20));

        // The map should recognise a different instance with the same logical value.
        assertTrue("Map should contain an IntWrapper equal to new IntWrapper(10)",
                objMap.containsValue(new IntWrapper(10)));
        assertFalse("Map should not contain an IntWrapper equal to new IntWrapper(30)",
                objMap.containsValue(new IntWrapper(30)));
    }
}
