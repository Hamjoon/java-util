package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_deepEquals_1_STest {

    /** Simple POJO used for deep‑equality testing. */
    static class Point {
        int x;
        int y;
        Point(int x, int y) { this.x = x; this.y = y; }
    }

    @Test
    public void testDeepEquals() {
        // ----- null handling -------------------------------------------------
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "foo"));

        // ----- primitive wrappers --------------------------------------------
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertFalse(DeepEquals.deepEquals(5, 6));

        // ----- arrays ---------------------------------------------------------
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // ----- nested arrays --------------------------------------------------
        Object[] n1 = {new int[]{1, 2}, "bar"};
        Object[] n2 = {new int[]{1, 2}, "bar"};
        assertTrue(DeepEquals.deepEquals(n1, n2));

        // ----- collections ----------------------------------------------------
        java.util.List<String> list1 = java.util.Arrays.asList("a", "b", "c");
        java.util.List<String> list2 = java.util.Arrays.asList("a", "b", "c");
        java.util.List<String> list3 = java.util.Arrays.asList("a", "c", "b");
        assertTrue(DeepEquals.deepEquals(list1, list2));
        assertFalse(DeepEquals.deepEquals(list1, list3));

        // ----- maps -----------------------------------------------------------
        java.util.Map<String, Integer> map1 = new java.util.HashMap<>();
        map1.put("one", 1);
        map1.put("two", 2);
        java.util.Map<String, Integer> map2 = new java.util.HashMap<>();
        map2.put("one", 1);
        map2.put("two", 2);
        java.util.Map<String, Integer> map3 = new java.util.HashMap<>();
        map3.put("one", 1);
        map3.put("two", 3);
        assertTrue(DeepEquals.deepEquals(map1, map2));
        assertFalse(DeepEquals.deepEquals(map1, map3));

        // ----- custom objects -------------------------------------------------
        Point p1 = new Point(5, 10);
        Point p2 = new Point(5, 10);
        Point p3 = new Point(5, 11);
        assertTrue(DeepEquals.deepEquals(p1, p2));
        assertFalse(DeepEquals.deepEquals(p1, p3));

        // ----- cyclic structures ---------------------------------------------
        java.util.List<Object> cyc1 = new java.util.ArrayList<>();
        java.util.List<Object> cyc2 = new java.util.ArrayList<>();
        cyc1.add(cyc1); // self‑reference
        cyc2.add(cyc2);
        assertTrue(DeepEquals.deepEquals(cyc1, cyc2));
    }
}
