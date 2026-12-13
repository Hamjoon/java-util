package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DeepEquals#deepEquals(Object, Object, Map)}.
 * The test verifies that deep equality works for nested collections
 * and for user‑defined objects, and that a difference in any field
 * causes the method to return {@code false}.
 */
public class DeepEquals_deepEquals_2_SBTest {

    /** Simple POJO used for deep‑equality testing. */
    private static class Person {
        private final String name;
        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testDeepEquals() {
        // -----------------------------------------------------------------
        // 1. Equality of two maps with identical content but different order.
        // -----------------------------------------------------------------
        Map<String, Object> options = new HashMap<>(); // empty options map

        Map<String, String> mapA = new HashMap<>();
        mapA.put("first", "1");
        mapA.put("second", "2");

        Map<String, String> mapB = new HashMap<>();
        mapB.put("second", "2");
        mapB.put("first", "1");

        assertTrue("Maps with same entries should be deep‑equal",
                DeepEquals.deepEquals(mapA, mapB, options));

        // -----------------------------------------------------------------
        // 2. Inequality when a map contains an extra entry.
        // -----------------------------------------------------------------
        mapB.put("third", "3");
        assertFalse("Maps differing by an extra entry must not be deep‑equal",
                DeepEquals.deepEquals(mapA, mapB, options));

        // -----------------------------------------------------------------
        // 3. Equality of two user‑defined objects with identical fields.
        // -----------------------------------------------------------------
        Person p1 = new Person("Alice", 30);
        Person p2 = new Person("Alice", 30);
        assertTrue("Identical Person instances should be deep‑equal",
                DeepEquals.deepEquals(p1, p2, options));

        // -----------------------------------------------------------------
        // 4. Inequality when a field differs.
        // -----------------------------------------------------------------
        Person p3 = new Person("Alice", 31); // age differs
        assertFalse("Persons differing by a field must not be deep‑equal",
                DeepEquals.deepEquals(p1, p3, options));
    }
}
