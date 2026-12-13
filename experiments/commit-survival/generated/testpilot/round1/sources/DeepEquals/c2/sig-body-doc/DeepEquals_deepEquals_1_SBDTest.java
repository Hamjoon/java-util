package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_1_SBDTest {

    /** Simple node class that does NOT override equals() to force DeepEquals field‑by‑field comparison. */
    private static class Node {
        int id;
        Node next;

        Node(int id) { this.id = id; }
    }

    @Test
    public void testDeepEquals() {
        // ----- 1. Simple equal primitive wrappers -----
        Integer i1 = 42;
        Integer i2 = 42;
        assertTrue("Wrapper integers with same value should be deep equal", DeepEquals.deepEquals(i1, i2));

        // ----- 2. Different primitive wrappers -----
        Integer i3 = 43;
        assertFalse("Wrapper integers with different values should not be deep equal", DeepEquals.deepEquals(i1, i3));

        // ----- 3. Collections with same content (order matters for List) -----
        List<String> listA = Arrays.asList("a", "b", "c");
        List<String> listB = new ArrayList<>(listA);
        assertTrue("Two lists with identical elements should be deep equal", DeepEquals.deepEquals(listA, listB));

        // ----- 4. Maps with same entries -----
        Map<String, Integer> mapA = new HashMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        Map<String, Integer> mapB = new HashMap<>();
        mapB.put("two", 2);
        mapB.put("one", 1);
        assertTrue("Two maps with same key/value pairs should be deep equal", DeepEquals.deepEquals(mapA, mapB));

        // ----- 5. Cyclic object graphs that are logically identical -----
        // Graph 1: a1 -> b1 -> c1 -> a1
        Node a1 = new Node(1);
        Node b1 = new Node(2);
        Node c1 = new Node(3);
        a1.next = b1;
        b1.next = c1;
        c1.next = a1; // cycle

        // Graph 2: a2 -> b2 -> c2 -> a2 (same ids)
        Node a2 = new Node(1);
        Node b2 = new Node(2);
        Node c2 = new Node(3);
        a2.next = b2;
        b2.next = c2;
        c2.next = a2; // cycle

        assertTrue("Two cyclic graphs with identical field values should be deep equal", DeepEquals.deepEquals(a1, a2));

        // ----- 6. Cyclic object graphs that differ in a field -----
        Node a3 = new Node(1);
        Node b3 = new Node(99); // different id
        Node c3 = new Node(3);
        a3.next = b3;
        b3.next = c3;
        c3.next = a3;

        assertFalse("Cyclic graphs differing in a field should not be deep equal", DeepEquals.deepEquals(a1, a3));

        // ----- 7. Arrays (including multi‑dimensional) -----
        int[][] arr1 = {{1,2},{3,4}};
        int[][] arr2 = {{1,2},{3,4}};
        assertTrue("Identical multi‑dimensional primitive arrays should be deep equal", DeepEquals.deepEquals(arr1, arr2));

        int[][] arr3 = {{1,2},{4,3}};
        assertFalse("Different multi‑dimensional primitive arrays should not be deep equal", DeepEquals.deepEquals(arr1, arr3));

        // ----- 8. Mixed types (List containing a Node) -----
        List<Object> mixedA = Arrays.asList("x", a1);
        List<Object> mixedB = Arrays.asList("x", a2);
        assertTrue("Lists containing equivalent cyclic objects should be deep equal", DeepEquals.deepEquals(mixedA, mixedB));

        // ----- 9. Null handling -----
        assertTrue("Both nulls should be deep equal", DeepEquals.deepEquals(null, null));
        assertFalse("Null vs non‑null should not be deep equal", DeepEquals.deepEquals(null, i1));
    }
}
