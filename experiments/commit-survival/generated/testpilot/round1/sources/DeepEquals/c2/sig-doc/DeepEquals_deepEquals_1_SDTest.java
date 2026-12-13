package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_deepEquals_1_SDTest {

    /** Simple node class without an overridden equals() to force field‑by‑field comparison. */
    private static class Node {
        String name;
        Node next;

        Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testDeepEquals() {
        // Build first cyclic graph: A -> B -> A
        Node aRoot = new Node("root");
        Node aChild = new Node("child");
        aRoot.next = aChild;
        aChild.next = aRoot; // cycle

        // Build second cyclic graph with identical structure and values
        Node bRoot = new Node("root");
        Node bChild = new Node("child");
        bRoot.next = bChild;
        bChild.next = bRoot; // cycle

        // Positive case – the two graphs are deeply equal despite being different instances
        assertTrue("Cyclic graphs with identical field values should be equal",
                DeepEquals.deepEquals(aRoot, bRoot));

        // Change a field deep inside the graph and verify inequality
        bChild.name = "different";
        assertFalse("Graphs differing in a nested field should not be equal",
                DeepEquals.deepEquals(aRoot, bRoot));

        // Verify that primitive arrays are compared correctly
        int[] arr1 = {1, 2, 3};
        int[] arr2 = {1, 2, 3};
        int[] arr3 = {1, 2, 4};

        assertTrue("Identical int arrays should be equal", DeepEquals.deepEquals(arr1, arr2));
        assertFalse("Different int arrays should not be equal", DeepEquals.deepEquals(arr1, arr3));

        // Verify that collections are compared element‑by‑element
        java.util.List<String> list1 = java.util.Arrays.asList("a", "b", "c");
        java.util.List<String> list2 = java.util.Arrays.asList("a", "b", "c");
        java.util.List<String> list3 = java.util.Arrays.asList("a", "b", "d");

        assertTrue("Identical lists should be equal", DeepEquals.deepEquals(list1, list2));
        assertFalse("Lists differing in an element should not be equal", DeepEquals.deepEquals(list1, list3));
    }
}
