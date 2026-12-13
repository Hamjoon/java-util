package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_SDTest {

    /** Simple POJO with its own hashCode implementation. */
    static class Custom {
        final int id;
        final String name;

        Custom(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public int hashCode() {
            // deliberately ignore 'name' to prove DeepEquals uses this method directly
            return id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Custom)) return false;
            Custom c = (Custom) o;
            return id == c.id && Objects.equals(name, c.name);
        }
    }

    /** Node class to build a cyclic graph. */
    static class Node {
        String value;
        Node next;

        Node(String value) {
            this.value = value;
        }
    }

    @Test
    public void testDeepHashCode() {
        // 1. Same simple collections must yield identical deep hash codes
        List<Integer> listA = Arrays.asList(1, 2, 3, 4);
        List<Integer> listB = new ArrayList<>(listA);
        assertEquals(DeepEquals.deepHashCode(listA), DeepEquals.deepHashCode(listB));

        // 2. Different collections must yield different deep hash codes
        List<Integer> listC = Arrays.asList(1, 2, 3, 5);
        assertNotEquals(DeepEquals.deepHashCode(listA), DeepEquals.deepHashCode(listC));

        // 3. Maps with identical entries produce the same deep hash code
        Map<String, Integer> mapA = new HashMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        Map<String, Integer> mapB = new LinkedHashMap<>();
        mapB.put("two", 2);
        mapB.put("one", 1);
        assertEquals(DeepEquals.deepHashCode(mapA), DeepEquals.deepHashCode(mapB));

        // 4. Objects that define their own hashCode are used directly (no deep traversal)
        Custom custom1 = new Custom(42, "alpha");
        Custom custom2 = new Custom(42, "beta"); // same id, different name
        assertEquals(custom1.hashCode(), DeepEquals.deepHashCode(custom1));
        assertEquals(custom2.hashCode(), DeepEquals.deepHashCode(custom2));
        // Because DeepEquals stops at the custom hashCode, both objects give the same deep hash
        assertEquals(DeepEquals.deepHashCode(custom1), DeepEquals.deepHashCode(custom2));

        // 5. Cyclic object graphs must be handled without StackOverflowError and be deterministic
        Node a = new Node("A");
        Node b = new Node("B");
        Node c = new Node("C");
        a.next = b;
        b.next = c;
        c.next = a; // creates a cycle A -> B -> C -> A

        Node aPrime = new Node("A");
        Node bPrime = new Node("B");
        Node cPrime = new Node("C");
        aPrime.next = bPrime;
        bPrime.next = cPrime;
        cPrime.next = aPrime; // same structure, different instances

        int hashA = DeepEquals.deepHashCode(a);
        int hashB = DeepEquals.deepHashCode(b);
        int hashC = DeepEquals.deepHashCode(c);
        int hashAPrime = DeepEquals.deepHashCode(aPrime);

        // All entry points of the same cyclic graph must produce the same hash
        assertEquals(hashA, hashB);
        assertEquals(hashB, hashC);
        assertEquals(hashA, hashAPrime);
    }
}
