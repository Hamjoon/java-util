package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_SBUTest {

    /** Simple self‑referencing class used to verify that deepHashCode can handle cycles. */
    private static class Node {
        Node next;
        String name;

        Node(String name) { this.name = name; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Node)) return false;
            Node node = (Node) o;
            return Objects.equals(name, node.name) && Objects.equals(next, node.next);
        }

        // NOTE: Do NOT override hashCode to delegate to DeepEquals.deepHashCode.
        // Doing so causes infinite recursion when DeepEquals detects a custom hashCode method.
        // The default Object.hashCode is sufficient for the purposes of this test.
    }

    @Test
    public void testDeepHashCode() {
        // --------------------------------------------------------------------
        // 1. Verify that two structurally equal complex objects produce the same hash.
        // --------------------------------------------------------------------
        List<Object> listA = new ArrayList<>();
        Map<String, Object> mapA = new HashMap<>();
        List<Integer> innerListA = Arrays.asList(1, 2, 3);
        mapA.put("numbers", innerListA);
        mapA.put("text", "hello");
        listA.add(mapA);
        listA.add("world");

        List<Object> listB = new ArrayList<>();
        Map<String, Object> mapB = new HashMap<>();
        List<Integer> innerListB = Arrays.asList(1, 2, 3);
        mapB.put("numbers", innerListB);
        mapB.put("text", "hello");
        listB.add(mapB);
        listB.add("world");

        int hashA = DeepEquals.deepHashCode(listA);
        int hashB = DeepEquals.deepHashCode(listB);
        assertEquals("Deep hash codes of equal structures must match", hashA, hashB);

        // --------------------------------------------------------------------
        // 2. Changing a leaf value must change the hash code.
        // --------------------------------------------------------------------
        mapB.put("text", "different");
        int hashBModified = DeepEquals.deepHashCode(listB);
        assertNotEquals("Hash codes must differ after a mutation", hashA, hashBModified);

        // --------------------------------------------------------------------
        // 3. Self‑referencing objects must not cause StackOverflow and must be stable.
        // --------------------------------------------------------------------
        Node self = new Node("self");
        self.next = self; // cycle

        int hashSelfFirst = DeepEquals.deepHashCode(self);
        int hashSelfSecond = DeepEquals.deepHashCode(self);
        assertEquals("Hash code of a cyclic object must be deterministic", hashSelfFirst, hashSelfSecond);

        // --------------------------------------------------------------------
        // 4. Two different cyclic graphs with the same shape and data must yield the same hash.
        // --------------------------------------------------------------------
        Node a = new Node("a");
        Node b = new Node("b");
        a.next = b;
        b.next = a; // a <-> b cycle

        Node aCopy = new Node("a");
        Node bCopy = new Node("b");
        aCopy.next = bCopy;
        bCopy.next = aCopy; // identical cycle

        int hashCycle1 = DeepEquals.deepHashCode(a);
        int hashCycle2 = DeepEquals.deepHashCode(aCopy);
        assertEquals("Identical cyclic structures must have identical deep hash codes", hashCycle1, hashCycle2);
    }
}
