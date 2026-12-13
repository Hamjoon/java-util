package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_contains_3_STest {

    @Test
    public void testContains() {
        // Basic String values
        CompactSet<String> set = new CompactSet<>();
        set.add("apple");
        set.add("banana");

        // Positive matches
        assertTrue("Set should contain 'apple'", set.contains("apple"));
        assertTrue("Set should contain 'banana'", set.contains("banana"));

        // Negative matches
        assertFalse("Set should not contain 'cherry'", set.contains("cherry"));
        assertFalse("Set should not contain null before it is added", set.contains(null));

        // Null handling
        set.add(null);
        assertTrue("Set should contain null after it is added", set.contains(null));

        // Custom object with proper equals/hashCode
        class Point {
            final int x, y;
            Point(int x, int y) { this.x = x; this.y = y; }
            @Override public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof Point)) return false;
                Point p = (Point) o;
                return x == p.x && y == p.y;
            }
            @Override public int hashCode() {
                return 31 * x + y;
            }
        }

        CompactSet<Point> pointSet = new CompactSet<>();
        Point p1 = new Point(1, 2);
        pointSet.add(p1);

        // Same logical point but different instance
        Point p2 = new Point(1, 2);
        assertTrue("Set should contain an equal Point instance", pointSet.contains(p2));

        // Different point
        Point p3 = new Point(2, 3);
        assertFalse("Set should not contain a different Point", pointSet.contains(p3));
    }
}
