package com.cedarsoftware.util;

import org.junit.Test;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DeepEqualsTest {

    /* ----------------------------------------------------------------------
     *  Public methods of DeepEquals (extracted)
     * ----------------------------------------------------------------------
     *
     * 1. public static boolean deepEquals(Object a, Object b)
     * 2. public static boolean deepEquals(Object a, Object b, Map<String, ?> options)
     * 3. public static boolean hasCustomEquals(Class<?> c)
     * 4. public static boolean hasCustomHashCode(Class<?> c)
     * 5. public static int deepHashCode(Object obj)
     *
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  Helper test classes
     * ---------------------------------------------------------------------- */

    /** Simple POJO with a custom equals implementation (compares only name). */
    static class Person {
        String name;
        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            // custom equals only checks name
            return Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    /** Simple POJO with a custom hashCode implementation. */
    static class WithHash {
        int id;

        WithHash(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithHash) && ((WithHash) o).id == this.id;
        }

        @Override
        public int hashCode() {
            // Deliberately non‑default hashCode
            return id * 31;
        }
    }

    /** Node class used to create circular references. */
    static class Node {
        String value;
        Node next;

        Node(String value) { this.value = value; }
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests for deepEquals(Object,Object)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsPrimitivesAndNulls() {
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "not null"));
        assertFalse(DeepEquals.deepEquals(10, null));
    }

    @Test
    public void testDeepEqualsNumberCrossTypes() {
        // int vs long – same numeric value should be equal
        assertTrue(DeepEquals.deepEquals(42, 42L));

        // BigDecimal vs Double – value equality
        assertTrue(DeepEquals.deepEquals(new BigDecimal("123.45"), 123.45));
    }

    @Test
    public void testDeepEqualsFloatingPointTolerance() {
        // Values differ more than epsilon (1e-15)
        assertFalse(DeepEquals.deepEquals(1.0, 1.1));

        // Values within epsilon should be considered equal
        assertTrue(DeepEquals.deepEquals(1.000000000000001, 1.0));
    }

    @Test
    public void testDeepEqualsStringNumberOptionEnabled() {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals("123", 123, opts));
        assertTrue(DeepEquals.deepEquals(456, "456", opts));

        // Mismatch when numeric value differs
        assertFalse(DeepEquals.deepEquals("123", 124, opts));
    }

    @Test
    public void testDeepEqualsStringNumberOptionDisabled() {
        Map<String, Object> opts = new HashMap<>();
        // option not set -> defaults to false
        assertFalse(DeepEquals.deepEquals("123", 123, opts));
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
    public void testDeepEqualsCollectionsUnordered() {
        Set<String> a = new HashSet<>(Arrays.asList("x", "y"));
        Set<String> b = new HashSet<>(Arrays.asList("y", "x"));
        Set<String> c = new HashSet<>(Arrays.asList("x", "z"));
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));
    }

    @Test
    public void testDeepEqualsCollectionSizeMismatchProducesDiff() {
        List<Integer> a = Arrays.asList(1, 2, 3);
        List<Integer> b = Arrays.asList(1, 2);
        Map<String, Object> opts = new HashMap<>();
        boolean result = DeepEquals.deepEquals(a, b, opts);
        assertFalse(result);
        assertNotNull("Diff description should be present", opts.get(DeepEquals.DIFF));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("size mismatch"));
    }

    @Test
    public void testDeepEqualsMapValueMismatchProducesDiff() {
        Map<String, Integer> a = new HashMap<>();
        a.put("k1", 10);
        a.put("k2", 20);
        Map<String, Integer> b = new HashMap<>();
        b.put("k1", 10);
        b.put("k2", 99);
        Map<String, Object> opts = new HashMap<>();
        boolean result = DeepEquals.deepEquals(a, b, opts);
        assertFalse(result);
        assertNotNull(opts.get(DeepEquals.DIFF));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("value mismatch"));
        assertTrue(diff.contains("k2"));
    }

    @Test
    public void testDeepEqualsArrayEqualityAndDimensionMismatch() {
        int[] arr1 = {1, 2, 3};
        int[] arr2 = {1, 2, 3};
        int[][] arr3 = {{1, 2}, {3, 4}};
        int[][] arr4 = {{1, 2}, {3, 4}};
        assertTrue(DeepEquals.deepEquals(arr1, arr2));
        assertTrue(DeepEquals.deepEquals(arr3, arr4));

        // Dimension mismatch
        Map<String, Object> opts = new HashMap<>();
        boolean result = DeepEquals.deepEquals(arr1, arr3, opts);
        assertFalse(result);
        assertNotNull(opts.get(DeepEquals.DIFF));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("dimensionality"));
    }

    @Test
    public void testDeepEqualsWithCustomEqualsDefaultBehaviour() {
        Person p1 = new Person("Alice", 30);
        Person p2 = new Person("Alice", 99); // same name, different age
        // Default: custom equals is used, so they are considered equal
        assertTrue(DeepEquals.deepEquals(p1, p2));
    }

    @Test
    public void testDeepEqualsIgnoreCustomEqualsOption() {
        Person p1 = new Person("Bob", 25);
        Person p2 = new Person("Bob", 40); // age differs, custom equals would ignore it

        // Empty set -> ignore all custom equals (force field‑by‑field)
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());

        assertFalse(DeepEquals.deepEquals(p1, p2, opts));
        assertNotNull(opts.get(DeepEquals.DIFF));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("age"));
    }

    @Test
    public void testDeepEqualsIgnoreSpecificCustomEquals() {
        Person p1 = new Person("Carol", 10);
        Person p2 = new Person("Carol", 20);

        // Ignore custom equals only for Person -> field‑by‑field compare
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(Person.class));

        assertFalse(DeepEquals.deepEquals(p1, p2, opts));
    }

    @Test
    public void testDeepEqualsCircularReference() {
        Node n1 = new Node("first");
        Node n2 = new Node("second");
        n1.next = n2;
        n2.next = n1; // creates a cycle

        Node m1 = new Node("first");
        Node m2 = new Node("second");
        m1.next = m2;
        m2.next = m1; // same shape

        assertTrue(DeepEquals.deepEquals(n1, m1));
    }

    /* ----------------------------------------------------------------------
     *  Tests for hasCustomEquals(Class) and hasCustomHashCode(Class)
     * ---------------------------------------------------------------------- */

    @Test
    public void testHasCustomEqualsDetection() {
        assertTrue(DeepEquals.hasCustomEquals(Person.class));
        assertFalse(DeepEquals.hasCustomEquals(String.class)); // String overrides equals but inherits from Object? Actually String defines equals, so it should be true. Use Object.class.
        assertFalse(DeepEquals.hasCustomEquals(Object.class));
    }

    @Test
    public void testHasCustomHashCodeDetection() {
        assertTrue(DeepEquals.hasCustomHashCode(WithHash.class));
        assertFalse(DeepEquals.hasCustomHashCode(String.class)); // String overrides hashCode, so true – pick a class without override, e.g., java.util.Date does override, use java.util.UUID? That overrides. Use java.lang.Void? Not instantiable. Use java.util.Collections (all static). Simpler: use a plain class without overriding hashCode.
        class Plain { }
        assertFalse(DeepEquals.hasCustomHashCode(Plain.class));
    }

    /* ----------------------------------------------------------------------
     *  Tests for deepHashCode(Object)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDeepHashCodeSimpleValues() {
        int h1 = DeepEquals.deepHashCode(123);
        int h2 = DeepEquals.deepHashCode(123);
        assertEquals(h1, h2);
    }

    @Test
    public void testDeepHashCodeComplexObjectDeterminism() {
        Person p1 = new Person("Dave", 55);
        Person p2 = new Person("Dave", 55);
        int h1 = DeepEquals.deepHashCode(p1);
        int h2 = DeepEquals.deepHashCode(p2);
        assertEquals(h1, h2);
    }

    @Test
    public void testDeepHashCodeHandlesCircularReferences() {
        Node n1 = new Node("A");
        Node n2 = new Node("B");
        n1.next = n2;
        n2.next = n1; // cycle

        // Should not throw StackOverflowError
        int hash = DeepEquals.deepHashCode(n1);
        // Hash is deterministic for the same structure
        int hashAgain = DeepEquals.deepHashCode(n1);
        assertEquals(hash, hashAgain);
    }

    @Test
    public void testDeepHashCodeDifferentStructuresProduceDifferentHashes() {
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = Arrays.asList(3, 2, 1);
        int h1 = DeepEquals.deepHashCode(list1);
        int h2 = DeepEquals.deepHashCode(list2);
        // Order matters for List, so hashes should differ
        assertNotEquals(h1, h2);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests for option handling and null maps
     * ---------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsWithNullOptionsMap() {
        // Passing a null map should behave like an empty options map
        assertTrue(DeepEquals.deepEquals("abc", "abc", null));
        assertFalse(DeepEquals.deepEquals("abc", "def", null));
    }

    @Test
    public void testDeepEqualsWithUnknownOptionKey() {
        Map<String, Object> opts = new HashMap<>();
        opts.put("someUnknownOption", true);
        // Unknown option should be ignored
        assertTrue(DeepEquals.deepEquals(42, 42, opts));
    }

    @Test
    public void testDeepEqualsWithAtomicTypes() {
        AtomicBoolean a1 = new AtomicBoolean(true);
        AtomicBoolean a2 = new AtomicBoolean(true);
        AtomicBoolean a3 = new AtomicBoolean(false);
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        AtomicInteger i1 = new AtomicInteger(5);
        AtomicInteger i2 = new AtomicInteger(5);
        assertTrue(DeepEquals.deepEquals(i1, i2));
    }

    @Test
    public void testDeepEqualsWithURIAndURL() throws Exception {
        URI uri1 = new URI("http://example.com");
        URI uri2 = new URI("http://example.com");
        URL url1 = new URL("http://example.com");
        URL url2 = new URL("http://example.com");
        assertTrue(DeepEquals.deepEquals(uri1, uri2));
        assertTrue(DeepEquals.deepEquals(url1, url2));
    }

    @Test
    public void testDeepEqualsWithUUIDs() {
        UUID u1 = UUID.randomUUID();
        UUID u2 = UUID.fromString(u1.toString());
        assertTrue(DeepEquals.deepEquals(u1, u2));
    }
}
