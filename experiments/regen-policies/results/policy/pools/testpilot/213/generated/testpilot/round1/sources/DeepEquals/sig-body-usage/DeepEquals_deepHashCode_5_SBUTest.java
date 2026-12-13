package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_SBUTest {

    // simple POJO used for deep hash testing
    private static class Person {
        String name;
        int age;
        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    // node with a back‑reference to create a cycle
    private static class Node {
        int value;
        Node next;
        Node(int value) {
            this.value = value;
        }
    }

    @Test
    public void testDeepHashCode() {
        // null handling – DeepEquals returns 0 for null (consistent with Objects.hashCode)
        assertEquals(0, DeepEquals.deepHashCode(null));

        // primitive wrapper – identical values must yield identical hash codes
        assertEquals(DeepEquals.deepHashCode(42), DeepEquals.deepHashCode(Integer.valueOf(42)));

        // primitive array – content based hashing
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(a1), DeepEquals.deepHashCode(a2));

        // collection – order matters for List, but not for Set
        List<String> list1 = Arrays.asList("alpha", "beta");
        List<String> list2 = new ArrayList<>();
        list2.add("alpha");
        list2.add("beta");
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        Set<String> set1 = new LinkedHashSet<>(Arrays.asList("x", "y"));
        Set<String> set2 = new HashSet<>(Arrays.asList("y", "x"));
        assertEquals(DeepEquals.deepHashCode(set1), DeepEquals.deepHashCode(set2));

        // map – order‑independent for keys/values
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("one", 1);
        map1.put("two", 2);
        Map<String, Integer> map2 = new LinkedHashMap<>();
        map2.put("two", 2);
        map2.put("one", 1);
        assertEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // custom POJO – fields are examined recursively
        Person p1 = new Person("John", 30);
        Person p2 = new Person("John", 30);
        Person p3 = new Person("John", 31);
        assertEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p2));
        assertNotEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p3));

        // cyclic object graph – must not cause StackOverflowError and must be deterministic
        Node n1 = new Node(1);
        Node n2 = new Node(2);
        n1.next = n2;
        n2.next = n1; // creates a cycle
        int cycleHash = DeepEquals.deepHashCode(n1);
        // recompute to ensure the same result is produced each time
        assertEquals(cycleHash, DeepEquals.deepHashCode(n1));
    }
}
