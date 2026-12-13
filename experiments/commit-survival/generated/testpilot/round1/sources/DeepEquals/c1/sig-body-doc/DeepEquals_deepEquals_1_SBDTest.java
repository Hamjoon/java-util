package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_deepEquals_1_SBDTest {

    /** Simple linked‑list node used for deep‑equality testing. */
    static class Node {
        int value;
        Node next;
        Node(int value) { this.value = value; }
    }

    @Test
    public void testDeepEquals() {
        // ----- Acyclic graphs, same structure -----
        Node a1 = new Node(1);
        Node a2 = new Node(2);
        Node a3 = new Node(3);
        a1.next = a2;
        a2.next = a3;

        Node b1 = new Node(1);
        Node b2 = new Node(2);
        Node b3 = new Node(3);
        b1.next = b2;
        b2.next = b3;

        // Different instances but identical field values → true
        assertTrue(DeepEquals.deepEquals(a1, b1));

        // ----- Modify a field → should become false -----
        b2.value = 99;
        assertFalse(DeepEquals.deepEquals(a1, b1));

        // Restore original value
        b2.value = 2;

        // ----- Introduce identical cycles in both graphs -----
        a3.next = a1; // a1 → a2 → a3 → a1
        b3.next = b1; // b1 → b2 → b3 → b1
        assertTrue(DeepEquals.deepEquals(a1, b1));

        // ----- Break the cycle in one graph → should be false -----
        b3.next = null;
        assertFalse(DeepEquals.deepEquals(a1, b1));
    }
}
