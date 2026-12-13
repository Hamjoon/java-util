package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class DeepEqualsTest {

    /* --------------------------------------------------------------
     *  Public API of DeepEquals (extracted for reference)
     * --------------------------------------------------------------
     *  public static boolean deepEquals(Object a, Object b)
     *  public static boolean deepEquals(Object a, Object b, Map<String, ?> options)
     *  public static boolean hasCustomEquals(Class<?> c)
     *  public static boolean hasCustomHashCode(Class<?> c)
     *  public static int deepHashCode(Object obj)
     * -------------------------------------------------------------- */

    /* --------------------------------------------------------------
     *  Helper classes used in several tests
     * -------------------------------------------------------------- */

    /** A class that overrides equals() and hashCode(). */
    static class Person {
        String name;
        int age;

        Person(String name, int age) { this.name = name; this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    /** A class without custom equals() or hashCode(). */
    static class SimpleBean {
        int id;
        String value;

        SimpleBean(int id, String value) { this.id = id; this.value = value; }
    }

    /** Two objects that reference each other – used to test circular‑reference handling. */
    static class Node {
        String name;
        Node next;

        Node(String name) { this.name = name; }
    }

    /* --------------------------------------------------------------
     *  Basic tests for deepEquals(Object, Object)
     * -------------------------------------------------------------- */

    @Test
    public void testDeepEqualsBothNull() {
        assertTrue(DeepEquals.deepEquals(null, null));
    }

    @Test
    public void testDeepEqualsOneNull() {
        Map<String, Object> options = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(null, "not null", options));
        assertEquals("[value mismatch] ▶ null", ((String) options.get(DeepEquals.DIFF)).trim());
    }

    @Test
    public void testDeepEqualsSimplePrimitives() {
        assertTrue(DeepEquals.deepEquals(42, 42));
        assertFalse(DeepEquals.deepEquals(42, 43));
        assertTrue(DeepEquals.deepEquals("hello", "hello"));
        assertFalse(DeepEquals.deepEquals("hello", "world"));
    }

    @Test
    public void testDeepEqualsFloatingPointTolerance() {
        double a = 0.1 + 0.2; // ≈ 0.30000000000000004
        double b = 0.3;
        assertTrue(DeepEquals.deepEquals(a, b)); // tolerance should make them equal
    }

    @Test
    public void testDeepEqualsStringNumberMatchingOption() {
        // default: strings are NOT compared to numbers
        assertFalse(DeepEquals.deepEquals("10", 10));

        // enable the option
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals("10", 10, opts));
    }

    /* --------------------------------------------------------------
     *  Collection / Map / Array handling
     * -------------------------------------------------------------- */

    @Test
    public void testDeepEqualsOrderedList() {
        List<Integer> l1 = Arrays.asList(1, 2, 3);
        List<Integer> l2 = Arrays.asList(1, 2, 3);
        List<Integer> l3 = Arrays.asList(3, 2, 1);

        assertTrue(DeepEquals.deepEquals(l1, l2));
        assertFalse(DeepEquals.deepEquals(l1, l3));
    }

    @Test
    public void testDeepEqualsUnorderedSet() {
        Set<String> s1 = new HashSet<>(Arrays.asList("a", "b", "c"));
        Set<String> s2 = new HashSet<>(Arrays.asList("c", "b", "a"));
        Set<String> s3 = new HashSet<>(Arrays.asList("a", "b"));

        assertTrue(DeepEquals.deepEquals(s1, s2));
        assertFalse(DeepEquals.deepEquals(s1, s3));
    }

    @Test
    public void testDeepEqualsMap() {
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("x", 1);
        m1.put("y", 2);

        Map<String, Integer> m2 = new HashMap<>();
        m2.put("y", 2);
        m2.put("x", 1);

        Map<String, Integer> m3 = new HashMap<>();
        m3.put("x", 1);
        m3.put("y", 3); // different value

        assertTrue(DeepEquals.deepEquals(m1, m2));
        assertFalse(DeepEquals.deepEquals(m1, m3));
    }

    @Test
    public void testDeepEqualsArrays() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {3, 2, 1};

        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // Multi‑dimensional array
        int[][] m1 = {{1, 2}, {3, 4}};
        int[][] m2 = {{1, 2}, {3, 4}};
        int[][] m3 = {{1, 2}, {4, 3}};
        assertTrue(DeepEquals.deepEquals(m1, m2));
        assertFalse(DeepEquals.deepEquals(m1, m3));
    }

    @Test
    public void testDeepEqualsArrayComponentTypeMismatch() {
        int[] ints = {1, 2};
        long[] longs = {1L, 2L};

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(ints, longs, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("array component type mismatch"));
    }

    /* --------------------------------------------------------------
     *  Custom equals handling (ignore vs use)
     * -------------------------------------------------------------- */

    @Test
    public void testDeepEqualsUsesCustomEqualsByDefault() {
        Person p1 = new Person("John", 30);
        Person p2 = new Person("John", 31); // different age

        assertFalse(DeepEquals.deepEquals(p1, p2));
    }

    @Test
    public void testDeepEqualsIgnoreAllCustomEquals() {
        Person p1 = new Person("John", 30);
        Person p2 = new Person("John", 31);

        Map<String, Object> opts = new HashMap<>();
        // Empty set means *ignore* all custom equals implementations
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());

        // With custom equals ignored, deepEquals falls back to field‑by‑field comparison,
        // which will detect the age difference and still return false, but we can also
        // verify that the diff path points to the field.
        assertFalse(DeepEquals.deepEquals(p1, p2, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("field value mismatch"));
    }

    @Test
    public void testDeepEqualsIgnoreSpecificCustomEquals() {
        Person p1 = new Person("John", 30);
        Person p2 = new Person("John", 30);

        Map<String, Object> opts = new HashMap<>();
        // Ignore custom equals only for Person class
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(Person.class));

        // Since we ignore Person's custom equals, deepEquals will compare fields.
        // They are identical, so the result is true.
        assertTrue(DeepEquals.deepEquals(p1, p2, opts));
    }

    /* --------------------------------------------------------------
     *  hasCustomEquals / hasCustomHashCode
     * -------------------------------------------------------------- */

    @Test
    public void testHasCustomEquals() {
        assertTrue(DeepEquals.hasCustomEquals(Person.class));
        assertFalse(DeepEquals.hasCustomEquals(SimpleBean.class));
        assertFalse(DeepEquals.hasCustomEquals(String.class)); // String overrides equals but is a final core type; still considered custom
    }

    @Test
    public void testHasCustomHashCode() {
        assertTrue(DeepEquals.hasCustomHashCode(Person.class));
        assertFalse(DeepEquals.hasCustomHashCode(SimpleBean.class));
    }

    /* --------------------------------------------------------------
     *  deepHashCode consistency
     * -------------------------------------------------------------- */

    @Test
    public void testDeepHashCodeSimpleEquality() {
        List<Integer> l1 = Arrays.asList(1, 2, 3);
        List<Integer> l2 = Arrays.asList(1, 2, 3);
        assertEquals(DeepEquals.deepHashCode(l1), DeepEquals.deepHashCode(l2));
    }

    @Test
    public void testDeepHashCodeDifferentContent() {
        List<Integer> l1 = Arrays.asList(1, 2, 3);
        List<Integer> l2 = Arrays.asList(3, 2, 1);
        assertNotEquals(DeepEquals.deepHashCode(l1), DeepEquals.deepHashCode(l2));
    }

    @Test
    public void testDeepHashCodeNull() {
        assertEquals(0, DeepEquals.deepHashCode(null));
    }

    @Test
    public void testDeepHashCodeWithCustomHashCode() {
        Person p1 = new Person("Alice", 25);
        Person p2 = new Person("Alice", 25);
        assertEquals(p1.hashCode(), DeepEquals.deepHashCode(p1));
        assertEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p2));
    }

    /* --------------------------------------------------------------
     *  Circular reference handling – must not overflow
     * -------------------------------------------------------------- */

    @Test
    public void testDeepEqualsCircularReference() {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a; // creates a cycle

        Node aCopy = new Node("A");
        Node bCopy = new Node("B");
        aCopy.next = bCopy;
        bCopy.next = aCopy;

        assertTrue(DeepEquals.deepEquals(a, aCopy));
    }

    /* --------------------------------------------------------------
     *  Edge case: malformed options map (wrong type for IGNORE_CUSTOM_EQUALS)
     * -------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testDeepEqualsBadOptionType() {
        Map<String, Object> badOpts = new HashMap<>();
        // Put a String where a Collection<Class<?>> is expected
        badOpts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, "not a collection");
        DeepEquals.deepEquals("x", "x", badOpts);
    }

    /* --------------------------------------------------------------
     *  Verify that the diff description contains expected details
     * -------------------------------------------------------------- */

    @Test
    public void testDiffMessageForCollectionSizeMismatch() {
        List<Integer> shortList = Arrays.asList(1, 2);
        List<Integer> longList  = Arrays.asList(1, 2, 3);

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(shortList, longList, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("collection size mismatch"));
        assertTrue(diff.contains("Expected size: 2"));
        assertTrue(diff.contains("Found size: 3"));
    }

    @Test
    public void testDiffMessageForMapMissingKey() {
        Map<String, Integer> m1 = Map.of("a", 1, "b", 2);
        Map<String, Integer> m2 = Map.of("a", 1); // missing "b"

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("missing map key"));
        assertTrue(diff.contains("《\"b\" ⇨"));
    }

    @Test
    public void testDiffMessageForArrayLengthMismatch() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2};

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a1, a2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("array length mismatch"));
        assertTrue(diff.contains("Expected length: 3"));
        assertTrue(diff.contains("Found length: 2"));
    }

    /* --------------------------------------------------------------
     *  Additional sanity checks for URI/URL handling (simple types)
     * -------------------------------------------------------------- */

    @Test
    public void testDeepEqualsSimpleTypesUriAndUrl() throws Exception {
        URI u1 = new URI("http://example.com");
        URI u2 = new URI("http://example.com");
        assertTrue(DeepEquals.deepEquals(u1, u2));

        java.net.URL url1 = new java.net.URL("http://example.com");
        java.net.URL url2 = new java.net.URL("http://example.com");
        assertTrue(DeepEquals.deepEquals(url1, url2));
    }

    @Test
    public void testDeepEqualsBigDecimalPrecision() {
        BigDecimal bd1 = new BigDecimal("1.0000000000000001");
        BigDecimal bd2 = new BigDecimal("1.0000000000000002");
        // Not equal – precision is exact for BigDecimal
        assertFalse(DeepEquals.deepEquals(bd1, bd2));
    }
}
