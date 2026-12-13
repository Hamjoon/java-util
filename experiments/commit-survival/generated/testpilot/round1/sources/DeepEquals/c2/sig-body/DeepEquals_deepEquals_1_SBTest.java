package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_1_SBTest {

    /** Simple POJO used for cyclic reference testing */
    static class Node {
        int id;
        Node next;

        Node(int id) {
            this.id = id;
        }
    }

    @Test
    public void testDeepEquals() {
        // ---------- Simple primitive and wrapper equality ----------
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertTrue(DeepEquals.deepEquals(Integer.valueOf(7), Integer.valueOf(7)));
        assertFalse(DeepEquals.deepEquals(5, 6));

        // ---------- Array equality ----------
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // ---------- Collection equality ----------
        List<String> list1 = Arrays.asList("a", "b", "c");
        List<String> list2 = Arrays.asList("a", "b", "c");
        List<String> list3 = Arrays.asList("a", "c", "b");
        assertTrue(DeepEquals.deepEquals(list1, list2));
        // order matters for List
        assertFalse(DeepEquals.deepEquals(list1, list3));

        // ---------- Map equality ----------
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("one", 1);
        map1.put("two", 2);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("two", 2);
        map2.put("one", 1);
        Map<String, Integer> map3 = new HashMap<>();
        map3.put("one", 1);
        map3.put("two", 3);
        assertTrue(DeepEquals.deepEquals(map1, map2));
        assertFalse(DeepEquals.deepEquals(map1, map3));

        // ---------- Cyclic object graph ----------
        Node n1 = new Node(1);
        Node n2 = new Node(2);
        n1.next = n2;
        n2.next = n1; // creates a cycle 1->2->1

        Node m1 = new Node(1);
        Node m2 = new Node(2);
        m1.next = m2;
        m2.next = m1; // identical cycle

        Node p1 = new Node(1);
        Node p2 = new Node(3); // different id
        p1.next = p2;
        p2.next = p1;

        assertTrue(DeepEquals.deepEquals(n1, m1));
        assertFalse(DeepEquals.deepEquals(n1, p1));

        // ---------- Mixed structure (array inside collection inside map) ----------
        Map<String, Object> complex1 = new HashMap<>();
        complex1.put("numbers", new int[]{1, 2, 3});
        complex1.put("list", Arrays.asList("x", "y"));
        Map<String, Object> complex2 = new HashMap<>();
        complex2.put("list", Arrays.asList("x", "y"));
        complex2.put("numbers", new int[]{1, 2, 3});
        assertTrue(DeepEquals.deepEquals(complex1, complex2));

        // Change one inner element
        complex2.put("numbers", new int[]{1, 2, 4});
        assertFalse(DeepEquals.deepEquals(complex1, complex2));
    }
}
