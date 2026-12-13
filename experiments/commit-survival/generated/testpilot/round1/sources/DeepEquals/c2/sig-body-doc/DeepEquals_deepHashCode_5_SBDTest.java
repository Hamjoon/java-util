package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_SBDTest {

    /** Simple node class to create a cyclic graph. */
    private static class Node {
        int value;
        Node next;
        Node(int v) { this.value = v; }
    }

    /** Class that overrides hashCode (and equals) with a deterministic value. */
    private static class Custom {
        final int id;
        Custom(int id) { this.id = id; }

        @Override public int hashCode() { return 42; }

        @Override public boolean equals(Object o) {
            return o instanceof Custom && ((Custom) o).id == this.id;
        }
    }

    @Test
    public void testDeepHashCode() {
        // 1. Simple collections with identical content but different instances
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = new ArrayList<>(list1);
        assertEquals("Lists with same content must have same deep hash code",
                DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", list1);
        map1.put("text", "hello");

        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", list2);
        map2.put("text", new String("hello")); // different String instance
        assertEquals("Maps with same logical content must have same deep hash code",
                DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // 2. Cyclic object graph – should not overflow and must be deterministic
        Node a = new Node(10);
        Node b = new Node(20);
        a.next = b;
        b.next = a; // creates a cycle A -> B -> A

        Node aCopy = new Node(10);
        Node bCopy = new Node(20);
        aCopy.next = bCopy;
        bCopy.next = aCopy; // same structure, different instances

        int hashA = DeepEquals.deepHashCode(a);
        int hashACopy = DeepEquals.deepHashCode(aCopy);
        assertEquals("Cyclic structures with identical shape must yield same deep hash code",
                hashA, hashACopy);

        // 3. Object that provides its own hashCode – DeepEquals should use it directly
        Custom custom1 = new Custom(5);
        Custom custom2 = new Custom(99); // different logical state but same overridden hashCode
        assertEquals("Deep hash code should delegate to object's own hashCode when overridden",
                42, DeepEquals.deepHashCode(custom1));
        assertEquals("Deep hash code should delegate to object's own hashCode when overridden",
                42, DeepEquals.deepHashCode(custom2));

        // 4. Verify that deepHashCode is stable across multiple invocations
        int first = DeepEquals.deepHashCode(map1);
        int second = DeepEquals.deepHashCode(map1);
        assertEquals("Deep hash code must be deterministic across calls", first, second);
    }
}
