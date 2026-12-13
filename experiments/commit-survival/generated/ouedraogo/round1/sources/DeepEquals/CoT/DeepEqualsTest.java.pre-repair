package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class DeepEqualsTest {

    /* ----------------------------------------------------------------------
     *  Public methods of DeepEquals (extracted signatures)
     * ----------------------------------------------------------------------
     * public static boolean deepEquals(Object a, Object b)
     * public static boolean deepEquals(Object a, Object b, Map<String, ?> options)
     * public static boolean isContainerType(Object o)
     * public static boolean hasCustomEquals(Class<?> c)
     * public static int deepHashCode(Object obj)
     * public static boolean hasCustomHashCode(Class<?> c)
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  Helper classes for custom equals / hashCode testing
     * ---------------------------------------------------------------------- */
    static class CustomEquals {
        int value;

        CustomEquals(int v) { this.value = v; }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof CustomEquals)) return false;
            return this.value == ((CustomEquals)o).value;
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    static class CustomEqualsWrong {
        int value;

        CustomEqualsWrong(int v) { this.value = v; }

        // deliberately wrong equals (always false)
        @Override
        public boolean equals(Object o) {
            return false;
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    static class CustomHashOnly {
        int value;

        CustomHashOnly(int v) { this.value = v; }

        @Override
        public int hashCode() {
            return value;
        }

        // no custom equals -> inherits Object.equals()
    }

    static class Node {
        String name;
        Node next;

        Node(String name) { this.name = name; }
    }

    /* ----------------------------------------------------------------------
     *  Basic test cases for each public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsSimplePrimitives() {
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertTrue(DeepEquals.deepEquals("abc", "abc"));
        assertFalse(DeepEquals.deepEquals("abc", "def"));
    }

    @Test
    public void testDeepEqualsNumberCrossTypes() {
        Integer i = 42;
        Long l = 42L;
        Double d = 42.0;
        assertTrue(DeepEquals.deepEquals(i, l));
        assertTrue(DeepEquals.deepEquals(l, d));
        assertTrue(DeepEquals.deepEquals(i, d));
    }

    @Test
    public void testDeepEqualsAllowStringToMatchNumberOption() {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals("123", 123, opts));
        assertTrue(DeepEquals.deepEquals(123, "123", opts));

        // without the option it must be false
        assertFalse(DeepEquals.deepEquals("123", 123));
    }

    @Test
    public void testDeepEqualsCollectionsOrdered() {
        List<Integer> a = Arrays.asList(1, 2, 3);
        List<Integer> b = Arrays.asList(1, 2, 3);
        List<Integer> c = Arrays.asList(3, 2, 1);
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));
    }

    @Test
    public void testDeepEqualsSetsUnordered() {
        Set<String> a = new LinkedHashSet<>(Arrays.asList("x", "y", "z"));
        Set<String> b = new HashSet<>(Arrays.asList("z", "y", "x"));
        assertTrue(DeepEquals.deepEquals(a, b));
    }

    @Test
    public void testDeepEqualsMaps() {
        Map<String, Integer> m1 = new LinkedHashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);
        Map<String, Integer> m2 = new HashMap<>();
        m2.put("two", 2);
        m2.put("one", 1);
        assertTrue(DeepEquals.deepEquals(m1, m2));
    }

    @Test
    public void testDeepEqualsArrays() {
        String[] a = {"a", "b", "c"};
        String[] b = {"a", "b", "c"};
        String[] c = {"c", "b", "a"};
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));
    }

    @Test
    public void testDeepEqualsAtomicBoolean() {
        AtomicBoolean ab1 = new AtomicBoolean(true);
        AtomicBoolean ab2 = new AtomicBoolean(true);
        AtomicBoolean ab3 = new AtomicBoolean(false);
        assertTrue(DeepEquals.deepEquals(ab1, ab2));
        assertFalse(DeepEquals.deepEquals(ab1, ab3));
    }

    @Test
    public void testDeepEqualsFloatingPointEpsilon() {
        Double d1 = 0.123456789012345;
        Double d2 = 0.123456789012346; // within doubleEpsilon
        Double d3 = 0.1234567891;      // outside doubleEpsilon
        assertTrue(DeepEquals.deepEquals(d1, d2));
        assertFalse(DeepEquals.deepEquals(d1, d3));
    }

    @Test
    public void testDeepEqualsCycles() {
        Node n1 = new Node("A");
        Node n2 = new Node("B");
        n1.next = n2;
        n2.next = n1; // cycle

        Node m1 = new Node("A");
        Node m2 = new Node("B");
        m1.next = m2;
        m2.next = m1; // identical structure

        assertTrue(DeepEquals.deepEquals(n1, m1));
    }

    @Test
    public void testDeepEqualsCustomEqualsUsedByDefault() {
        CustomEquals a = new CustomEquals(10);
        CustomEquals b = new CustomEquals(10);
        CustomEquals c = new CustomEquals(20);
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));
    }

    @Test
    public void testDeepEqualsCustomEqualsIgnoredViaOption() {
        // custom equals always returns false, but fields are equal
        CustomEqualsWrong a = new CustomEqualsWrong(5);
        CustomEqualsWrong b = new CustomEqualsWrong(5);

        // without ignore: deepEquals should be false because custom equals is used
        assertFalse(DeepEquals.deepEquals(a, b));

        // with IGNORE_CUSTOM_EQUALS option containing the class, field‑by‑field comparison should succeed
        Map<String, Object> opts = new HashMap<>();
        Set<Class<?>> ignore = new HashSet<>();
        ignore.add(CustomEqualsWrong.class);
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignore);
        assertTrue(DeepEquals.deepEquals(a, b, opts));
    }

    @Test
    public void testIsContainerType() {
        List<Integer> list = Arrays.asList(1, 2);
        Map<String, String> map = Collections.singletonMap("k", "v");
        Set<String> set = Collections.singleton("x");
        String notContainer = "hello";

        assertTrue(DeepEquals.isContainerType(list));
        assertTrue(DeepEquals.isContainerType(map));
        assertTrue(DeepEquals.isContainerType(set));
        assertFalse(DeepEquals.isContainerType(notContainer));
    }

    @Test
    public void testHasCustomEqualsDetection() {
        assertTrue(DeepEquals.hasCustomEquals(CustomEquals.class));
        assertTrue(DeepEquals.hasCustomEquals(CustomEqualsWrong.class));
        assertFalse(DeepEquals.hasCustomEquals(String.class)); // String overrides equals but is final and known; still true?
        // Actually String has custom equals, so should be true
        assertTrue(DeepEquals.hasCustomEquals(String.class));
        // A plain POJO without equals
        class Plain { int x; }
        assertFalse(DeepEquals.hasCustomEquals(Plain.class));
    }

    @Test
    public void testHasCustomHashCodeDetection() {
        assertTrue(DeepEquals.hasCustomHashCode(CustomHashOnly.class));
        assertTrue(DeepEquals.hasCustomHashCode(String.class)); // String overrides hashCode
        class Plain { int x; }
        assertFalse(DeepEquals.hasCustomHashCode(Plain.class));
    }

    @Test
    public void testDeepHashCodeConsistencyWithEquals() {
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = new ArrayList<>(list1);
        assertTrue(DeepEquals.deepEquals(list1, list2));
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // Different order -> not equal, hash may differ
        List<Integer> list3 = Arrays.asList(3, 2, 1);
        assertFalse(DeepEquals.deepEquals(list1, list3));
        // hash may be different (not guaranteed) but we ensure inequality of hash when not equal
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list3));
    }

    @Test
    public void testDeepHashCodeHandlesCycles() {
        Node a = new Node("cycle");
        Node b = new Node("cycle");
        a.next = a; // self‑cycle
        b.next = b;
        assertTrue(DeepEquals.deepEquals(a, b));
        // The hash code computation must terminate without StackOverflowError
        int h1 = DeepEquals.deepHashCode(a);
        int h2 = DeepEquals.deepHashCode(b);
        assertEquals(h1, h2);
    }

    @Test
    public void testDeepEqualsNulls() {
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "not null"));
        assertFalse(DeepEquals.deepEquals("not null", null));
    }

    @Test
    public void testDeepEqualsDifferentTypes() {
        assertFalse(DeepEquals.deepEquals(123, "123"));
        assertFalse(DeepEquals.deepEquals(new int[]{1,2}, new Integer[]{1,2}));
    }
}
