package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_SBDUTest {

    // Simple POJO with an overridden hashCode()
    static class Person {
        String name;
        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public int hashCode() {
            return name.hashCode() * 31 + age;
        }
    }

    // Node class to create cyclic object graphs
    static class Node {
        Node next;
    }

    @Test
    public void testDeepHashCode() {
        // 1. null handling – should return 0 (the conventional hash for null)
        assertEquals(0, DeepEquals.deepHashCode(null));

        // 2. Simple collection – equal collections must yield equal deep hash codes
        List<Integer> listA = Arrays.asList(1, 2, 3);
        List<Integer> listB = new ArrayList<>(listA);
        int listHashA = DeepEquals.deepHashCode(listA);
        int listHashB = DeepEquals.deepHashCode(listB);
        assertEquals(listHashA, listHashB);

        // 3. Array handling – identical arrays must have identical deep hash codes
        int[] arrayA = {1, 2, 3};
        int[] arrayB = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(arrayA), DeepEquals.deepHashCode(arrayB));

        // 4. Map handling – order‑independent for unordered maps
        Map<String, Integer> mapA = new HashMap<>();
        mapA.put("a", 1);
        mapA.put("b", 2);
        Map<String, Integer> mapB = new LinkedHashMap<>();
        mapB.put("b", 2);
        mapB.put("a", 1);
        assertEquals(DeepEquals.deepHashCode(mapA), DeepEquals.deepHashCode(mapB));

        // 5. POJO with overridden hashCode – deepHashCode should honour the custom hashCode()
        Person p1 = new Person("Bob", 30);
        Person p2 = new Person("Bob", 30);
        assertEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p2));

        // 6. Cyclic object graph – should not cause StackOverflowError and produce consistent results
        Node n1 = new Node();
        Node n2 = new Node();
        n1.next = n2;
        n2.next = n1; // creates a cycle

        Node m1 = new Node();
        Node m2 = new Node();
        m1.next = m2;
        m2.next = m1; // another identical cycle

        int cycleHash1 = DeepEquals.deepHashCode(n1);
        int cycleHash2 = DeepEquals.deepHashCode(m1);
        assertEquals(cycleHash1, cycleHash2);
    }
}
