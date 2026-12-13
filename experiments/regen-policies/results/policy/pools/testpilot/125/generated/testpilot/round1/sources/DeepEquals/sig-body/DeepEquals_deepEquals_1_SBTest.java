package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link DeepEquals#deepEquals(Object, Object)}.
 */
public class DeepEquals_deepEquals_1_SBTest {

    @Test
    public void testDeepEquals() {
        // null handling
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "foo"));

        // primitive wrappers
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertFalse(DeepEquals.deepEquals(5, 6));

        // primitive arrays
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // nested collections
        List<Object> list1 = new ArrayList<>();
        list1.add("a");
        list1.add(Arrays.asList(1, 2));

        List<Object> list2 = new ArrayList<>();
        list2.add("a");
        list2.add(Arrays.asList(1, 2));

        assertTrue(DeepEquals.deepEquals(list1, list2));

        // maps with different insertion order
        Map<String, Integer> map1 = new LinkedHashMap<>();
        map1.put("x", 1);
        map1.put("y", 2);

        Map<String, Integer> map2 = new LinkedHashMap<>();
        map2.put("y", 2);
        map2.put("x", 1);

        assertTrue(DeepEquals.deepEquals(map1, map2));

        // simple POJOs – DeepEquals uses reflection on fields
        class Point {
            int x;
            int y;
            Point(int x, int y) { this.x = x; this.y = y; }
        }

        Point p1 = new Point(1, 2);
        Point p2 = new Point(1, 2);
        Point p3 = new Point(2, 1);

        assertTrue(DeepEquals.deepEquals(p1, p2));
        assertFalse(DeepEquals.deepEquals(p1, p3));
    }
}
