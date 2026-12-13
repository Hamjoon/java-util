package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_1_SBTest {

    @Test
    public void testDeepEquals() {
        // ----- Simple values -------------------------------------------------
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "a"));
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertFalse(DeepEquals.deepEquals(5, 6));

        // ----- Primitive arrays ------------------------------------------------
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // ----- Nested collections ---------------------------------------------
        List<Object> list1 = new ArrayList<>();
        list1.add("x");
        list1.add(Arrays.asList(1, 2));

        List<Object> list2 = new ArrayList<>();
        list2.add("x");
        list2.add(Arrays.asList(1, 2));

        assertTrue(DeepEquals.deepEquals(list1, list2));

        // ----- Maps -----------------------------------------------------------
        Map<String, Object> map1 = new HashMap<>();
        map1.put("a", 1);
        map1.put("b", list1);

        Map<String, Object> map2 = new HashMap<>();
        map2.put("b", list2);
        map2.put("a", 1);

        assertTrue(DeepEquals.deepEquals(map1, map2));

        // ----- Custom POJOs ----------------------------------------------------
        class Point {
            int x, y;
            Point(int x, int y) { this.x = x; this.y = y; }
        }

        Point p1 = new Point(1, 2);
        Point p2 = new Point(1, 2);
        Point p3 = new Point(2, 1);

        assertTrue(DeepEquals.deepEquals(p1, p2));
        assertFalse(DeepEquals.deepEquals(p1, p3));

        // ----- Cyclic references -----------------------------------------------
        class Node {
            String name;
            Node next;
            Node(String name) { this.name = name; }
        }

        Node n1 = new Node("first");
        Node n2 = new Node("first");
        n1.next = n1; // self‑cycle
        n2.next = n2;
        assertTrue(DeepEquals.deepEquals(n1, n2));

        // Different cycles should not be equal
        Node n3 = new Node("first");
        Node n4 = new Node("first");
        n3.next = new Node("second");
        n4.next = new Node("different");
        assertFalse(DeepEquals.deepEquals(n3, n4));
    }
}
