package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_SBTest {

    /** Simple POJO used for deep hash code testing */
    static class Person {
        String name;
        int age;
        List<String> tags;

        Person(String name, int age, List<String> tags) {
            this.name = name;
            this.age = age;
            this.tags = tags;
        }
    }

    /** Simple node class that can form a cycle */
    static class Node {
        String id;
        Node next;

        Node(String id) {
            this.id = id;
        }
    }

    @Test
    public void testDeepHashCode() {
        // 1. null should produce a deterministic hash (0 in DeepEquals implementation)
        assertEquals(0, DeepEquals.deepHashCode(null));

        // 2. Primitive wrappers and strings – hash based on their own hashCode()
        assertEquals(Integer.valueOf(42).hashCode(), DeepEquals.deepHashCode(Integer.valueOf(42)));
        assertEquals("hello".hashCode(), DeepEquals.deepHashCode("hello"));

        // 3. Arrays – content based hash
        int[] intArray = {1, 2, 3};
        int[] intArrayCopy = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(intArray), DeepEquals.deepHashCode(intArrayCopy));
        assertNotEquals(DeepEquals.deepHashCode(intArray), DeepEquals.deepHashCode(new int[]{3, 2, 1}));

        // 4. Collections – order matters for List, not for Set
        List<String> listA = Arrays.asList("a", "b", "c");
        List<String> listB = Arrays.asList("a", "b", "c");
        List<String> listC = Arrays.asList("c", "b", "a");
        assertEquals(DeepEquals.deepHashCode(listA), DeepEquals.deepHashCode(listB));
        assertNotEquals(DeepEquals.deepHashCode(listA), DeepEquals.deepHashCode(listC));

        Set<Integer> setA = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> setB = new HashSet<>(Arrays.asList(3, 2, 1));
        assertEquals(DeepEquals.deepHashCode(setA), DeepEquals.deepHashCode(setB));

        // 5. Maps – key/value pairs considered
        Map<String, Integer> mapA = new HashMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        Map<String, Integer> mapB = new HashMap<>();
        mapB.put("two", 2);
        mapB.put("one", 1);
        assertEquals(DeepEquals.deepHashCode(mapA), DeepEquals.deepHashCode(mapB));

        // 6. Custom objects – fields are traversed
        Person p1 = new Person("Alice", 30, Arrays.asList("dev", "java"));
        Person p2 = new Person("Alice", 30, Arrays.asList("dev", "java"));
        Person p3 = new Person("Bob", 25, Arrays.asList("dev"));
        assertEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p2));
        assertNotEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p3));

        // 7. Cyclic structures – should not throw StackOverflowError and produce a deterministic hash
        Node n1 = new Node("node1");
        Node n2 = new Node("node2");
        n1.next = n2;
        n2.next = n1; // creates a cycle

        // Compute hash twice to ensure deterministic result and no exception
        int hashFirst = DeepEquals.deepHashCode(n1);
        int hashSecond = DeepEquals.deepHashCode(n1);
        assertEquals(hashFirst, hashSecond);

        // A different cyclic structure should (most likely) have a different hash
        Node m1 = new Node("node1");
        Node m2 = new Node("nodeX");
        m1.next = m2;
        m2.next = m1;
        assertNotEquals(hashFirst, DeepEquals.deepHashCode(m1));
    }
}
