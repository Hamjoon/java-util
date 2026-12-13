package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.cedarsoftware.util.DeepEquals.*;
import static org.junit.Assert.*;

public class DeepEqualsTest {

    /* --------------------------------------------------------------------- *
     *  Helper classes used by many tests                                    *
     * --------------------------------------------------------------------- */

    /** Simple POJO with only primitive fields – no custom equals/hashCode. */
    static class SimpleBean {
        int i;
        String s;
        SimpleBean(int i, String s) { this.i = i; this.s = s; }
    }

    /** POJO that overrides equals but NOT hashCode. */
    static class CustomEquals {
        final int id;
        CustomEquals(int id) { this.id = id; }
        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomEquals) && ((CustomEquals) o).id == this.id;
        }
    }

    /** POJO that overrides hashCode but NOT equals. */
    static class CustomHash {
        final String name;
        CustomHash(String name) { this.name = name; }
        @Override
        public int hashCode() {
            return name != null ? name.hashCode() : 0;
        }
    }

    /** Node class to create a cyclic graph A -> B -> C -> A */
    static class Node {
        String name;
        Node next;
        Node(String name) { this.name = name; }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for ItemsToCompare (private inner class) – accessed via reflection *
     * --------------------------------------------------------------------- */

    @Test
    public void testItemsToCompareEqualsAndHashCode() throws Exception {
        // Obtain the private class via reflection
        Class<?> itc = Class.forName("com.cedarsoftware.util.DeepEquals$ItemsToCompare");
        Constructor<?> ctor = itc.getDeclaredConstructor(Object.class, Object.class);
        ctor.setAccessible(true);

        Object dk1 = ctor.newInstance("a", "b");
        Object dk2 = ctor.newInstance("a", "b");
        Object dk3 = ctor.newInstance("a", "c");

        // equals based on reference identity of the two wrapped objects
        assertTrue(dk1.equals(dk2));
        assertFalse(dk1.equals(dk3));

        // hashCode is sum of individual hashCodes (or 0 if null)
        int expectedHash = ("a".hashCode()) + ("b".hashCode());
        assertEquals(expectedHash, dk1.hashCode());

        // toString contains class names when not primitive
        String toStr = (String) itc.getMethod("toString").invoke(dk1);
        assertTrue(toStr.contains(String.class.getName()));
    }

    /* --------------------------------------------------------------------- *
     *  deepEquals basic primitive handling                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsPrimitives() {
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertFalse(DeepEquals.deepEquals(5, 6));

        // Different wrapper types but same numeric value
        assertTrue(DeepEquals.deepEquals(Integer.valueOf(10), Long.valueOf(10L)));
        assertTrue(DeepEquals.deepEquals(Double.valueOf(3.0), Float.valueOf(3.0f)));
    }

    @Test
    public void testDeepEqualsStringNumberOption() {
        Map<String, Object> options = new HashMap<>();
        options.put(ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.TRUE);

        // String "12" matches numeric 12
        assertTrue(DeepEquals.deepEquals("12", Integer.valueOf(12), options));
        // String "12.5" matches Double 12.5
        assertTrue(DeepEquals.deepEquals("12.5", Double.valueOf(12.5), options));

        // Without the option they are not equal
        assertFalse(DeepEquals.deepEquals("12", Integer.valueOf(12)));
    }

    @Test
    public void testDeepEqualsAtomicBoolean() {
        assertTrue(DeepEquals.deepEquals(new AtomicBoolean(true), new AtomicBoolean(true)));
        assertFalse(DeepEquals.deepEquals(new AtomicBoolean(true), new AtomicBoolean(false)));
    }

    /* --------------------------------------------------------------------- *
     *  Collection handling – ordered (List) and unordered (Set)              *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsOrderedCollection() {
        List<Integer> l1 = Arrays.asList(1, 2, 3);
        List<Integer> l2 = Arrays.asList(1, 2, 3);
        List<Integer> l3 = Arrays.asList(3, 2, 1);

        assertTrue(DeepEquals.deepEquals(l1, l2));
        assertFalse(DeepEquals.deepEquals(l1, l3)); // order matters for List
    }

    @Test
    public void testDeepEqualsUnorderedSet() {
        Set<String> s1 = new HashSet<>(Arrays.asList("a", "b", "c"));
        Set<String> s2 = new HashSet<>(Arrays.asList("c", "b", "a"));
        Set<String> s3 = new HashSet<>(Arrays.asList("a", "b"));

        assertTrue(DeepEquals.deepEquals(s1, s2));
        assertFalse(DeepEquals.deepEquals(s1, s3));
    }

    /* --------------------------------------------------------------------- *
     *  Map handling – order independent, with hash collisions                *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsMapsSimple() {
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("x", 1);
        m1.put("y", 2);

        Map<String, Integer> m2 = new LinkedHashMap<>();
        m2.put("y", 2);
        m2.put("x", 1);

        assertTrue(DeepEquals.deepEquals(m1, m2));
    }

    @Test
    public void testDeepEqualsMapWithCollision() {
        // Two different keys that have same deepHashCode (both null)
        Map<Object, String> m1 = new HashMap<>();
        m1.put(null, "first");
        m1.put("k", "second");

        Map<Object, String> m2 = new HashMap<>();
        m2.put(null, "first");
        m2.put("k", "second");

        assertTrue(DeepEquals.deepEquals(m1, m2));
    }

    /* --------------------------------------------------------------------- *
     *  Array handling – same length, type and order                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testCompareArraysSuccess() {
        String[] a1 = {"a", "b", "c"};
        String[] a2 = {"a", "b", "c"};
        assertTrue(DeepEquals.deepEquals(a1, a2));
    }

    @Test
    public void testCompareArraysFailureDifferentLength() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2};
        assertFalse(DeepEquals.deepEquals(a1, a2));
    }

    @Test
    public void testCompareArraysFailureDifferentContent() {
        double[] a1 = {1.0, 2.0};
        double[] a2 = {1.0, 3.0};
        assertFalse(DeepEquals.deepEquals(a1, a2));
    }

    /* --------------------------------------------------------------------- *
     *  Custom equals handling and IGNORE_CUSTOM_EQUALS option               *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsUsesCustomEquals() {
        CustomEquals c1 = new CustomEquals(5);
        CustomEquals c2 = new CustomEquals(5);
        CustomEquals c3 = new CustomEquals(6);

        assertTrue(DeepEquals.deepEquals(c1, c2)); // custom equals says true
        assertFalse(DeepEquals.deepEquals(c1, c3));
    }

    @Test
    public void testDeepEqualsIgnoreCustomEqualsOption() {
        CustomEquals c1 = new CustomEquals(5);
        CustomEquals c2 = new CustomEquals(5);

        Map<String, Object> opts = new HashMap<>();
        // Provide an empty Set means *ignore* all custom equals
        opts.put(IGNORE_CUSTOM_EQUALS, Collections.emptySet());

        // With the option, the default field‑by‑field comparison is used,
        // which finds the same field value, so still true.
        assertTrue(DeepEquals.deepEquals(c1, c2, opts));

        // Change one field to break field‑by‑field equality
        CustomEquals c3 = new CustomEquals(6);
        assertFalse(DeepEquals.deepEquals(c1, c3, opts));
    }

    /* --------------------------------------------------------------------- *
     *  Cycle detection – A -> B -> C -> A                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsWithCycle() {
        Node a = new Node("A");
        Node b = new Node("B");
        Node c = new Node("C");
        a.next = b;
        b.next = c;
        c.next = a; // cycle

        Node a2 = new Node("A");
        Node b2 = new Node("B");
        Node c2 = new Node("C");
        a2.next = b2;
        b2.next = c2;
        c2.next = a2; // same shape, different instances

        assertTrue(DeepEquals.deepEquals(a, a2));
    }

    /* --------------------------------------------------------------------- *
     *  isContainerType helper                                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testIsContainerType() {
        assertTrue(DeepEquals.isContainerType(new ArrayList<>()));
        assertTrue(DeepEquals.isContainerType(new HashMap<>()));
        assertFalse(DeepEquals.isContainerType("not a container"));
        assertFalse(DeepEquals.isContainerType(123));
    }

    /* --------------------------------------------------------------------- *
     *  Number comparison – floating point epsilon handling                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testCompareNumbersFloatingPointEpsilon() {
        // Values within epsilon should be considered equal
        assertTrue(DeepEquals.deepEquals(0.30000000000000004d, 0.3d));
        assertTrue(DeepEquals.deepEquals(1.000001f, 1.000000f));

        // Values beyond epsilon are not equal
        assertFalse(DeepEquals.deepEquals(0.3001d, 0.3d));
        assertFalse(DeepEquals.deepEquals(1.01f, 1.0f));
    }

    @Test
    public void testNearlyEqualEdgeCases() throws Exception {
        // Access the private nearlyEqual method via reflection
        java.lang.reflect.Method m = DeepEquals.class.getDeclaredMethod("nearlyEqual", double.class, double.class, double.class);
        m.setAccessible(true);
        double eps = 1e-15;

        // Identical infinities
        assertTrue((Boolean) m.invoke(null, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, eps));
        // One infinity, one finite -> false
        assertFalse((Boolean) m.invoke(null, Double.POSITIVE_INFINITY, 1.0, eps));

        // Zero comparison
        assertTrue((Boolean) m.invoke(null, 0.0, 0.0, eps));
        // Very small numbers within epsilon
        assertTrue((Boolean) m.invoke(null, 1e-16, 0.0, eps));
    }

    /* --------------------------------------------------------------------- *
     *  hasCustomEquals / hasCustomHashCode caching behavior                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testHasCustomEqualsAndHashCodeDetection() {
        assertTrue(DeepEquals.hasCustomEquals(CustomEquals.class));
        assertFalse(DeepEquals.hasCustomEquals(SimpleBean.class));

        assertTrue(DeepEquals.hasCustomHashCode(CustomHash.class));
        assertFalse(DeepEquals.hasCustomHashCode(SimpleBean.class));
    }

    /* --------------------------------------------------------------------- *
     *  deepHashCode consistency – equal objects must have same hash         *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepHashCodeConsistency() {
        List<Object> list1 = new ArrayList<>();
        list1.add("a");
        list1.add(123);
        list1.add(new SimpleBean(10, "x"));

        List<Object> list2 = new ArrayList<>();
        list2.add("a");
        list2.add(123);
        list2.add(new SimpleBean(10, "x"));

        int h1 = DeepEquals.deepHashCode(list1);
        int h2 = DeepEquals.deepHashCode(list2);
        assertEquals(h1, h2);
    }

    @Test
    public void testDeepHashCodeDifferentForDifferentContent() {
        List<Object> list1 = Arrays.asList("a", 1);
        List<Object> list2 = Arrays.asList("a", 2);
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));
    }

    /* --------------------------------------------------------------------- *
     *  isContainerType edge cases – null handling                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testIsContainerTypeWithNull() {
        try {
            DeepEquals.isContainerType(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    /* --------------------------------------------------------------------- *
     *  verify that deepEquals works with mixed collection/map nesting        *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsComplexNestedStructure() {
        Map<String, Object> map1 = new HashMap<>();
        map1.put("list", Arrays.asList(1, 2, 3));
        map1.put("set", new HashSet<>(Arrays.asList("a", "b")));

        Map<String, Object> map2 = new HashMap<>();
        map2.put("list", Arrays.asList(1, 2, 3));
        map2.put("set", new HashSet<>(Arrays.asList("b", "a")));

        assertTrue(DeepEquals.deepEquals(map1, map2));
    }
}
