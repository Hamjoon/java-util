package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_1_STest {

    // Simple POJO used for deep‑equality testing
    static class Person {
        String name;
        int age;
        Person friend; // to test nested objects

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testDeepEquals() {
        // ----- null handling -------------------------------------------------
        assertTrue("Both null should be equal", DeepEquals.deepEquals(null, null));
        assertFalse("Null vs non‑null should not be equal", DeepEquals.deepEquals(null, new Object()));
        assertFalse("Non‑null vs null should not be equal", DeepEquals.deepEquals(new Object(), null));

        // ----- primitive arrays -------------------------------------------------
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};

        assertTrue("Identical int[] arrays must be deep equal", DeepEquals.deepEquals(a1, a2));
        assertFalse("Different int[] arrays must not be deep equal", DeepEquals.deepEquals(a1, a3));

        // ----- collections -------------------------------------------------
        List<String> list1 = Arrays.asList("alpha", "beta");
        List<String> list2 = Arrays.asList("alpha", "beta");
        List<String> list3 = Arrays.asList("alpha", "gamma");

        assertTrue("Identical lists must be deep equal", DeepEquals.deepEquals(list1, list2));
        assertFalse("Different lists must not be deep equal", DeepEquals.deepEquals(list1, list3));

        // ----- maps with nested structures ------------------------------------
        Map<String, Object> innerMap1 = new HashMap<>();
        innerMap1.put("innerKey", "innerValue");

        Map<String, Object> innerMap2 = new HashMap<>();
        innerMap2.put("innerKey", "innerValue");

        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", a1);
        map1.put("list", list1);
        map1.put("inner", innerMap1);

        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", a2);
        map2.put("list", list2);
        map2.put("inner", innerMap2);

        assertTrue("Complex maps with identical content must be deep equal", DeepEquals.deepEquals(map1, map2));

        // mutate one nested element and verify inequality
        ((int[]) map2.get("numbers"))[2] = 99;
        assertFalse("Maps differing in a nested array element must not be deep equal", DeepEquals.deepEquals(map1, map2));

        // restore and change a different nested element
        ((int[]) map2.get("numbers"))[2] = 3;
        ((Map<String, Object>) map2.get("inner")).put("innerKey", "different");
        assertFalse("Maps differing in a nested map entry must not be deep equal", DeepEquals.deepEquals(map1, map2));

        // ----- custom POJOs ----------------------------------------------------
        Person p1 = new Person("John", 30);
        Person p2 = new Person("John", 30);
        Person p3 = new Person("John", 31);
        Person p4 = new Person("Jane", 30);

        // add a friend to test deeper nesting
        p1.friend = new Person("Mike", 25);
        p2.friend = new Person("Mike", 25);
        p3.friend = new Person("Mike", 25);
        p4.friend = new Person("Mike", 25);

        assertTrue("Identical POJOs (including nested friend) must be deep equal", DeepEquals.deepEquals(p1, p2));
        assertFalse("POJOs differing in a primitive field must not be deep equal", DeepEquals.deepEquals(p1, p3));
        assertFalse("POJOs differing in a String field must not be deep equal", DeepEquals.deepEquals(p1, p4));

        // change nested friend age
        p2.friend.age = 26;
        assertFalse("POJOs differing in a nested object's field must not be deep equal", DeepEquals.deepEquals(p1, p2));
    }
}
