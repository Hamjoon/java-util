package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_1_SDTest {

    /** Simple node class to create cyclic object graphs. */
    private static class Node {
        int value;
        Node next;

        Node(int value) {
            this.value = value;
        }
    }

    @Test
    public void testDeepEquals() {
        // ---------- 1. Simple deep equality on primitives and collections ----------
        List<Integer> listA = Arrays.asList(1, 2, 3);
        List<Integer> listB = new ArrayList<>(listA);
        assertTrue("Identical lists should be deep equal", DeepEquals.deepEquals(listA, listB));

        Map<String, Object> mapA = new HashMap<>();
        mapA.put("numbers", listA);
        mapA.put("flag", true);

        Map<String, Object> mapB = new HashMap<>();
        mapB.put("numbers", listB);
        mapB.put("flag", true);
        assertTrue("Identical maps (with nested collections) should be deep equal",
                DeepEquals.deepEquals(mapA, mapB));

        // Change a nested value – deepEquals must now be false
        mapB.put("flag", false);
        assertFalse("Maps differing in a nested value must not be deep equal",
                DeepEquals.deepEquals(mapA, mapB));

        // ---------- 2. Cyclic object graphs ----------
        // Build first cycle: a -> b -> c -> a
        Node a1 = new Node(10);
        Node b1 = new Node(20);
        Node c1 = new Node(30);
        a1.next = b1;
        b1.next = c1;
        c1.next = a1; // close the cycle

        // Build second cycle with same values: x -> y -> z -> x
        Node a2 = new Node(10);
        Node b2 = new Node(20);
        Node c2 = new Node(30);
        a2.next = b2;
        b2.next = c2;
        c2.next = a2; // close the cycle

        assertTrue("Two separate but identical cyclic graphs should be deep equal",
                DeepEquals.deepEquals(a1, a2));

        // Break equality by altering a field deep inside the cycle
        c2.value = 99;
        assertFalse("Cyclic graphs differing in a deep field must not be deep equal",
                DeepEquals.deepEquals(a1, a2));

        // ---------- 3. Null handling ----------
        assertTrue("Both nulls should be deep equal", DeepEquals.deepEquals(null, null));
        assertFalse("Null vs non‑null should not be deep equal", DeepEquals.deepEquals(null, a1));
        assertFalse("Non‑null vs null should not be deep equal", DeepEquals.deepEquals(a1, null));
    }
}
