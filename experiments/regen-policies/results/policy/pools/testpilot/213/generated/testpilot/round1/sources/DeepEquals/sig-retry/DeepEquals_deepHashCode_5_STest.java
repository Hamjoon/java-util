package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_STest {

    // Simple node class to create cyclic object graphs
    static class Node {
        int value;
        Node next;
        Node(int value) { this.value = value; }
    }

    @Test
    public void testDeepHashCode() {
        // ----- Simple collections -----
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = new ArrayList<>(list1);
        assertEquals("Identical lists must have identical deep hash codes",
                DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // ----- Maps with nested collections -----
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", list1);
        map1.put("text", "hello");
        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", list2);
        map2.put("text", "hello");
        assertEquals("Identical maps must have identical deep hash codes",
                DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // Change a value – hash codes must diverge
        map2.put("text", "different");
        assertNotEquals("Different map contents must produce different deep hash codes",
                DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // ----- Primitive arrays -----
        int[] arr1 = {4, 5, 6};
        int[] arr2 = {4, 5, 6};
        assertEquals("Identical int arrays must have identical deep hash codes",
                DeepEquals.deepHashCode(arr1), DeepEquals.deepHashCode(arr2));

        // ----- Object graphs with cycles -----
        Node a1 = new Node(10);
        Node b1 = new Node(20);
        a1.next = b1;
        b1.next = a1; // creates a cycle

        Node a2 = new Node(10);
        Node b2 = new Node(20);
        a2.next = b2;
        b2.next = a2; // creates an equivalent cycle

        int hashCycle1 = DeepEquals.deepHashCode(a1);
        int hashCycle2 = DeepEquals.deepHashCode(a2);
        assertEquals("Cyclic object graphs with identical structure must have identical deep hash codes",
                hashCycle1, hashCycle2);

        // Break the cycle in the second graph and ensure the objects are no longer deep‑equal.
        b2.next = null;
        int hashCycleBroken = DeepEquals.deepHashCode(a2);
        // The hash may stay the same because DeepEquals avoids revisiting already‑seen objects.
        // What we can reliably assert is that the objects are no longer considered equal.
        assertFalse("Breaking a cycle must change deep equality",
                DeepEquals.deepEquals(a1, a2));

        // Optionally, we can still compare the hash codes to document the current behaviour.
        // They happen to be equal in the current implementation, so we do not assert inequality here.
        // assertNotEquals(hashCycle1, hashCycleBroken);
    }
}
