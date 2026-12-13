package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class DeepEquals_deepEquals_1_STest {

    // Simple POJO without an overridden equals() – DeepEquals should compare fields reflectively.
    static class Person {
        String name;
        int age;
        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testDeepEquals() {
        // null handling
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "not null"));
        assertFalse(DeepEquals.deepEquals("not null", null));

        // primitive wrappers and strings
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertFalse(DeepEquals.deepEquals(5, 6));
        assertTrue(DeepEquals.deepEquals("abc", "abc"));
        assertFalse(DeepEquals.deepEquals("abc", "def"));

        // simple arrays
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // nested arrays
        Object[] n1 = new Object[] { new int[]{1, 2}, "x", null };
        Object[] n2 = new Object[] { new int[]{1, 2}, "x", null };
        Object[] n3 = new Object[] { new int[]{1, 3}, "x", null };
        assertTrue(DeepEquals.deepEquals(n1, n2));
        assertFalse(DeepEquals.deepEquals(n1, n3));

        // collections
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = Arrays.asList(1, 2, 3);
        List<Integer> list3 = Arrays.asList(3, 2, 1);
        assertTrue(DeepEquals.deepEquals(list1, list2));
        assertFalse(DeepEquals.deepEquals(list1, list3)); // order matters for List

        // sets (order‑independent)
        Set<String> set1 = new HashSet<>(Arrays.asList("a", "b"));
        Set<String> set2 = new HashSet<>(Arrays.asList("b", "a"));
        Set<String> set3 = new HashSet<>(Arrays.asList("a", "c"));
        assertTrue(DeepEquals.deepEquals(set1, set2));
        assertFalse(DeepEquals.deepEquals(set1, set3));

        // maps
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("one", 1);
        map1.put("two", 2);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("two", 2);
        map2.put("one", 1);
        Map<String, Integer> map3 = new HashMap<>();
        map3.put("one", 1);
        map3.put("two", 3);
        assertTrue(DeepEquals.deepEquals(map1, map2));
        assertFalse(DeepEquals.deepEquals(map1, map3));

        // custom objects without equals()
        Person p1 = new Person("John", 30);
        Person p2 = new Person("John", 30);
        Person p3 = new Person("John", 31);
        assertTrue(DeepEquals.deepEquals(p1, p2));
        assertFalse(DeepEquals.deepEquals(p1, p3));

        // mixed structure
        Map<String, Object> complex1 = new HashMap<>();
        complex1.put("list", list1);
        complex1.put("person", p1);
        complex1.put("array", a1);
        Map<String, Object> complex2 = new HashMap<>();
        complex2.put("list", list2);
        complex2.put("person", p2);
        complex2.put("array", a2);
        assertTrue(DeepEquals.deepEquals(complex1, complex2));
    }
}
