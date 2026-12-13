package com.cedarsoftware.util;

import org.junit.Test;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class DeepEqualsTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes to test custom equals / hashCode detection               */
    /* ---------------------------------------------------------------------- */
    static class NoOverrides {
        int x = 5;
    }

    static class CustomEquals {
        int id;

        CustomEquals(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof CustomEquals)) return false;
            return ((CustomEquals) o).id == this.id;
        }
    }

    static class CustomHash {
        int id;

        CustomHash(int id) { this.id = id; }

        @Override
        public int hashCode() {
            return id * 31;
        }
    }

    static class CustomBoth {
        int id;

        CustomBoth(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof CustomBoth)) return false;
            return ((CustomBoth) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return id * 17;
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 1. deepEquals(Object, Object)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsSimplePrimitives() {
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertFalse(DeepEquals.deepEquals(5, 6));
        assertTrue(DeepEquals.deepEquals("abc", "abc"));
        assertFalse(DeepEquals.deepEquals("abc", "def"));
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "not null"));
    }

    @Test
    public void testDeepEqualsNumbersWithDifferentTypes() {
        assertTrue(DeepEquals.deepEquals(5, 5L));               // int vs long
        assertTrue(DeepEquals.deepEquals(5.0f, 5.0d));           // float vs double (within epsilon)
        assertTrue(DeepEquals.deepEquals(new BigDecimal("1.23"), 1.23));
        assertFalse(DeepEquals.deepEquals(0.1f, 0.100001f));    // outside float epsilon
    }

    @Test
    public void testDeepEqualsAtomicBoolean() {
        assertTrue(DeepEquals.deepEquals(new AtomicBoolean(true), new AtomicBoolean(true)));
        assertFalse(DeepEquals.deepEquals(new AtomicBoolean(true), new AtomicBoolean(false)));
    }

    @Test
    public void testDeepEqualsArrays() {
        int[] a1 = {1,2,3};
        int[] a2 = {1,2,3};
        int[] a3 = {1,2,4};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        String[] s1 = {"a","b"};
        String[] s2 = {"a","b"};
        String[] s3 = {"b","a"};
        assertTrue(DeepEquals.deepEquals(s1, s2));
        assertFalse(DeepEquals.deepEquals(s1, s3));
    }

    @Test
    public void testDeepEqualsCollectionsOrdered() {
        List<Integer> l1 = Arrays.asList(1,2,3);
        List<Integer> l2 = Arrays.asList(1,2,3);
        List<Integer> l3 = Arrays.asList(3,2,1);
        assertTrue(DeepEquals.deepEquals(l1, l2));
        assertFalse(DeepEquals.deepEquals(l1, l3));
    }

    @Test
    public void testDeepEqualsSetsUnordered() {
        Set<String> s1 = new HashSet<>(Arrays.asList("a","b","c"));
        Set<String> s2 = new HashSet<>(Arrays.asList("c","b","a"));
        Set<String> s3 = new HashSet<>(Arrays.asList("a","b"));
        assertTrue(DeepEquals.deepEquals(s1, s2));
        assertFalse(DeepEquals.deepEquals(s1, s3));
    }

    @Test
    public void testDeepEqualsMaps() {
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("x", 1);
        m1.put("y", 2);

        Map<String, Integer> m2 = new LinkedHashMap<>();
        m2.put("y", 2);
        m2.put("x", 1);

        Map<String, Integer> m3 = new HashMap<>();
        m3.put("x", 1);
        m3.put("y", 3);

        assertTrue(DeepEquals.deepEquals(m1, m2));
        assertFalse(DeepEquals.deepEquals(m1, m3));
    }

    @Test
    public void testDeepEqualsWithCycles() {
        // Create two cyclic linked lists: A->B->C->A
        class Node {
            String value;
            Node next;
            Node(String v) { this.value = v; }
        }

        Node a1 = new Node("A");
        Node b1 = new Node("B");
        Node c1 = new Node("C");
        a1.next = b1; b1.next = c1; c1.next = a1;

        Node a2 = new Node("A");
        Node b2 = new Node("B");
        Node c2 = new Node("C");
        a2.next = b2; b2.next = c2; c2.next = a2;

        assertTrue(DeepEquals.deepEquals(a1, a2));
    }

    @Test
    public void testDeepEqualsCustomEqualsUsedByDefault() {
        CustomEquals ce1 = new CustomEquals(10);
        CustomEquals ce2 = new CustomEquals(10);
        CustomEquals ce3 = new CustomEquals(11);
        assertTrue(DeepEquals.deepEquals(ce1, ce2));
        assertFalse(DeepEquals.deepEquals(ce1, ce3));
    }

    @Test
    public void testDeepEqualsIgnoreCustomEqualsOption() {
        CustomEquals ce1 = new CustomEquals(10);
        CustomEquals ce2 = new CustomEquals(10);
        Set<Class<?>> ignore = new HashSet<>();
        ignore.add(CustomEquals.class);
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignore);
        // With custom equals ignored, fields are compared (both have same field value)
        assertTrue(DeepEquals.deepEquals(ce1, ce2, opts));

        // Change internal state to make field values differ
        ce2.id = 11;
        assertFalse(DeepEquals.deepEquals(ce1, ce2, opts));
    }

    @Test
    public void testDeepEqualsAllowStringToMatchNumberOption() {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.TRUE);
        assertTrue(DeepEquals.deepEquals("123", 123, opts));
        assertTrue(DeepEquals.deepEquals(45.6, "45.6", opts));
        assertFalse(DeepEquals.deepEquals("12a", 12, opts));
    }

    /* ---------------------------------------------------------------------- */
    /* 2. deepEquals(Object, Object, Map) – edge cases                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsWithMismatchedTypesAndOptions() {
        Map<String, Object> empty = new HashMap<>();
        // Number vs non-number without option – should be false
        assertFalse(DeepEquals.deepEquals("123", 123, empty));

        // Number vs non-number with option – true only if string convertible
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.TRUE);
        assertTrue(DeepEquals.deepEquals("123", 123, opts));
    }

    @Test
    public void testDeepEqualsCollectionsWithNullElements() {
        List<String> l1 = Arrays.asList("a", null, "c");
        List<String> l2 = Arrays.asList("a", null, "c");
        List<String> l3 = Arrays.asList("a", "b", "c");
        assertTrue(DeepEquals.deepEquals(l1, l2));
        assertFalse(DeepEquals.deepEquals(l1, l3));
    }

    /* ---------------------------------------------------------------------- */
    /* 3. isContainerType(Object)                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsContainerType() {
        assertTrue(DeepEquals.isContainerType(new ArrayList<>()));
        assertTrue(DeepEquals.isContainerType(new HashMap<>()));
        assertFalse(DeepEquals.isContainerType("string"));
        assertFalse(DeepEquals.isContainerType(42));
        assertFalse(DeepEquals.isContainerType(null));
    }

    /* ---------------------------------------------------------------------- */
    /* 4. hasCustomEquals(Class<?>)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHasCustomEquals() {
        assertFalse(DeepEquals.hasCustomEquals(NoOverrides.class));
        assertTrue(DeepEquals.hasCustomEquals(CustomEquals.class));
        assertTrue(DeepEquals.hasCustomEquals(CustomBoth.class));
    }

    /* ---------------------------------------------------------------------- */
    /* 5. hasCustomHashCode(Class<?>)                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHasCustomHashCode() {
        assertFalse(DeepEquals.hasCustomHashCode(NoOverrides.class));
        assertTrue(DeepEquals.hasCustomHashCode(CustomHash.class));
        assertTrue(DeepEquals.hasCustomHashCode(CustomBoth.class));
    }

    /* ---------------------------------------------------------------------- */
    /* 6. deepHashCode(Object) – deterministic and consistent with deepEquals   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeepHashCodeSimpleValues() {
        assertEquals(DeepEquals.deepHashCode(5), DeepEquals.deepHashCode(5));
        assertEquals(DeepEquals.deepHashCode("test"), DeepEquals.deepHashCode("test"));
        assertEquals(DeepEquals.deepHashCode(null), DeepEquals.deepHashCode(null));
    }

    @Test
    public void testDeepHashCodeCollectionsAndMaps() {
        List<Integer> list1 = Arrays.asList(1,2,3);
        List<Integer> list2 = Arrays.asList(1,2,3);
        List<Integer> list3 = Arrays.asList(3,2,1);
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list3));

        Map<String, Integer> map1 = new HashMap<>();
        map1.put("a", 1);
        map1.put("b", 2);
        Map<String, Integer> map2 = new LinkedHashMap<>();
        map2.put("b", 2);
        map2.put("a", 1);
        assertEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));
    }

    @Test
    public void testDeepHashCodeWithCustomEqualsAndHash() {
        CustomBoth cb1 = new CustomBoth(7);
        CustomBoth cb2 = new CustomBoth(7);
        assertTrue(DeepEquals.deepEquals(cb1, cb2));
        assertEquals(DeepEquals.deepHashCode(cb1), DeepEquals.deepHashCode(cb2));
    }

    @Test
    public void testDeepHashCodeFloatingPointPrecision() {
        double d1 = 0.12345678901;
        double d2 = 0.12345678902; // differ by less than epsilon used in hashDouble
        assertEquals(DeepEquals.deepHashCode(d1), DeepEquals.deepHashCode(d2));

        float f1 = 1.2345f;
        float f2 = 1.23451f; // differ beyond float epsilon
        assertNotEquals(DeepEquals.deepHashCode(f1), DeepEquals.deepHashCode(f2));
    }

    /* ---------------------------------------------------------------------- */
    /* 7. Edge Cases – null handling, empty collections, large structures      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsEmptyCollections() {
        assertTrue(DeepEquals.deepEquals(new ArrayList<>(), new LinkedList<>()));
        assertTrue(DeepEquals.deepEquals(new HashSet<>(), new HashSet<>()));
        assertTrue(DeepEquals.deepEquals(new HashMap<>(), new HashMap<>()));
    }

    @Test
    public void testDeepEqualsLargeNestedStructure() {
        Map<String, Object> inner = new HashMap<>();
        inner.put("num", 123);
        inner.put("list", Arrays.asList("x","y"));

        Map<String, Object> outer1 = new HashMap<>();
        outer1.put("inner", inner);
        outer1.put("flag", true);

        Map<String, Object> outer2 = new HashMap<>();
        outer2.put("inner", new HashMap<>(inner));
        outer2.put("flag", true);

        assertTrue(DeepEquals.deepEquals(outer1, outer2));
        assertEquals(DeepEquals.deepHashCode(outer1), DeepEquals.deepHashCode(outer2));
    }

    @Test
    public void testDeepEqualsArrayOfPrimitivesVsWrapperArray() {
        int[] primitives = {1,2,3};
        Integer[] wrappers = {1,2,3};
        // Different array component types – should be false
        assertFalse(DeepEquals.deepEquals(primitives, wrappers));
    }

    @Test
    public void testDeepEqualsWithDifferentClassTypesSameContent() {
        // Two different collection implementations with same content
        List<String> arrayList = new ArrayList<>(Arrays.asList("a","b"));
        List<String> linkedList = new LinkedList<>(Arrays.asList("a","b"));
        assertTrue(DeepEquals.deepEquals(arrayList, linkedList));
    }
}
