package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DeepEquals#deepEquals(Object, Object, Map)}.
 * The test creates objects with cyclic references to ensure that the
 * internal visited‑set handling works correctly and that the method
 * returns the expected result for both equal and non‑equal structures.
 */
public class DeepEquals_deepEquals_2_SBTest {

    /** Simple node class that can form cycles. */
    private static class Node {
        int value;
        Node next;

        Node(int value) {
            this.value = value;
        }
    }

    @Test
    public void testDeepEquals() {
        // Build first cyclic structure: 1 -> 2 -> 1
        Node a1 = new Node(1);
        Node a2 = new Node(2);
        a1.next = a2;
        a2.next = a1; // cycle

        // Build second cyclic structure with same values: 1 -> 2 -> 1
        Node b1 = new Node(1);
        Node b2 = new Node(2);
        b1.next = b2;
        b2.next = b1; // cycle

        // Build third cyclic structure that differs in a value: 1 -> 3 -> 1
        Node c1 = new Node(1);
        Node c2 = new Node(3);
        c1.next = c2;
        c2.next = c1; // cycle

        // Use a mutable map for options – DeepEquals may write into it.
        Map<String, Object> mutableOptions = new HashMap<>();

        // The two identical cycles must be reported as equal.
        assertTrue("Identical cyclic structures should be equal",
                DeepEquals.deepEquals(a1, b1, mutableOptions));

        // Structures that differ in a field must be reported as not equal.
        assertFalse("Cyclic structures with different values should not be equal",
                DeepEquals.deepEquals(a1, c1, mutableOptions));

        // Null handling – both null should be equal, one null should be not equal.
        assertTrue("Both nulls should be equal",
                DeepEquals.deepEquals(null, null, mutableOptions));
        assertFalse("Null vs non‑null should be not equal",
                DeepEquals.deepEquals(a1, null, mutableOptions));
    }
}
