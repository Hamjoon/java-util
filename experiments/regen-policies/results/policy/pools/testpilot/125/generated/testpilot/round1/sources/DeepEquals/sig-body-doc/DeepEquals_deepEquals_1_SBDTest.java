package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_1_SBDTest {

    @Test
    public void testDeepEquals() {
        // 1. Simple null handling
        assertTrue("Both null should be equal", DeepEquals.deepEquals(null, null));
        assertFalse("Null vs non‑null should not be equal", DeepEquals.deepEquals(null, new Object()));

        // 2. Deep equality of complex nested structures
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", Arrays.asList(1, 2, 3));
        map1.put("array", new int[]{4, 5, 6});
        map1.put("nestedMap", new HashMap<String, String>() {{
            put("key", "value");
        }});

        Map<String, Object> map2 = new HashMap<>();
        // order of insertion is different on purpose – DeepEquals should ignore map order
        map2.put("nestedMap", new HashMap<String, String>() {{
            put("key", "value");
        }});
        map2.put("array", new int[]{4, 5, 6});
        map2.put("numbers", Arrays.asList(1, 2, 3));

        assertTrue("Identical nested structures should be deep equal", DeepEquals.deepEquals(map1, map2));

        // 3. Modify one element to break deep equality
        ((List<Integer>) map2.get("numbers")).set(2, 99); // change 3 -> 99
        assertFalse("Structures differing by a single element should not be deep equal", DeepEquals.deepEquals(map1, map2));

        // 4. Verify that custom objects with proper equals are respected
        class Point {
            int x, y;
            Point(int x, int y) { this.x = x; this.y = y; }
            @Override public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof Point)) return false;
                Point p = (Point) o;
                return x == p.x && y == p.y;
            }
            @Override public int hashCode() { return Objects.hash(x, y); }
        }

        Point p1 = new Point(10, 20);
        Point p2 = new Point(10, 20);
        assertTrue("Custom objects with equal state should be deep equal", DeepEquals.deepEquals(p1, p2));

        Point p3 = new Point(10, 21);
        assertFalse("Custom objects with different state should not be deep equal", DeepEquals.deepEquals(p1, p3));
    }
}
