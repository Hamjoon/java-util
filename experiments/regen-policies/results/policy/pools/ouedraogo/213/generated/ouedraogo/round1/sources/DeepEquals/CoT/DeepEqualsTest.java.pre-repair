package com.cedarsoftware.util;

import org.junit.Test;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class DeepEqualsTest {

    /* --------------------------------------------------------------------- *
     *  1.  Public method signatures extracted from DeepEquals
     * --------------------------------------------------------------------- *
     *
     *  public static boolean deepEquals(Object a, Object b)
     *  public static boolean deepEquals(Object a, Object b, Map<String, ?> options)
     *  public static boolean hasCustomEquals(Class<?> c)
     *  public static boolean hasCustomHashCode(Class<?> c)
     *  public static int deepHashCode(Object obj)
     *
     */

    /* --------------------------------------------------------------------- *
     *  Helper classes for testing custom equals / hashCode and circular refs
     * --------------------------------------------------------------------- */

    /** Simple POJO with a custom equals implementation. */
    static class Person {
        String name;
        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        /** Custom equals compares only the name, ignoring age. */
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    /** Simple POJO with no custom equals / hashCode (inherits from Object). */
    static class SimpleBean {
        int id;
        String data;

        SimpleBean(int id, String data) {
            this.id = id;
            this.data = data;
        }
    }

    /** Node class that can reference itself – used to test circular references. */
    static class Node {
        String label;
        Node next;

        Node(String label) {
            this.label = label;
        }
    }

    /* --------------------------------------------------------------------- *
     *  2. Basic functionality tests for deepEquals(Object, Object)
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsPrimitivesAndStrings() {
        assertTrue(DeepEquals.deepEquals(42, 42));
        assertTrue(DeepEquals.deepEquals("hello", "hello"));
        assertFalse(DeepEquals.deepEquals(42, 43));
        assertFalse(DeepEquals.deepEquals("hello", "world"));
    }

    @Test
    public void testDeepEqualsNullHandling() {
        assertTrue(DeepEquals.deepEquals(null, null));

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(null, "notNull", opts));
        assertEquals("[value mismatch] ▶ null", opts.get(DeepEquals.DIFF));

        opts.clear();
        assertFalse(DeepEquals.deepEquals("notNull", null, opts));
        assertEquals("[value mismatch] ▶ null", opts.get(DeepEquals.DIFF));
    }

    @Test
    public void testDeepEqualsDifferentTypes() {
        // Different runtime types without special option – should be false
        assertFalse(DeepEquals.deepEquals(10, "10"));

        // Enable string‑to‑number matching
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals(10, "10", opts));
        assertTrue(DeepEquals.deepEquals("10.5", 10.5, opts));
        assertFalse(DeepEquals.deepEquals("10.5", 10.6, opts));
    }

    /* --------------------------------------------------------------------- *
     *  3. Tests for custom equals handling (ignore / use)
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsUsesCustomEqualsWhenNotIgnored() {
        Person p1 = new Person("Alice", 30);
        Person p2 = new Person("Alice", 40); // age differs, but custom equals ignores age

        // Default: custom equals is used → objects are considered equal
        assertTrue(DeepEquals.deepEquals(p1, p2));

        // Force field‑by‑field comparison by ignoring all custom equals
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet()); // ignore all
        assertFalse(DeepEquals.deepEquals(p1, p2, opts));
        assertEquals("[field value mismatch] ▶ Person {name: \"Alice\", age: 30} ▶ .age", opts.get(DeepEquals.DIFF));
    }

    @Test
    public void testDeepEqualsIgnoresSpecificCustomEquals() {
        Person p1 = new Person("Bob", 25);
        Person p2 = new Person("Bob", 35);

        // Ignore only Person.class custom equals – forces field comparison
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(Person.class));
        assertFalse(DeepEquals.deepEquals(p1, p2, opts));
        assertEquals("[field value mismatch] ▶ Person {name: \"Bob\", age: 25} ▶ .age", opts.get(DeepEquals.DIFF));
    }

    /* --------------------------------------------------------------------- *
     *  4. Tests for hasCustomEquals / hasCustomHashCode
     * --------------------------------------------------------------------- */

    @Test
    public void testHasCustomEqualsDetection() {
        // Object has no custom equals
        assertFalse(DeepEquals.hasCustomEquals(Object.class));

        // String overrides equals
        assertTrue(DeepEquals.hasCustomEquals(String.class));

        // Our Person class overrides equals
        assertTrue(DeepEquals.hasCustomEquals(Person.class));

        // SimpleBean does not override equals
        assertFalse(DeepEquals.hasCustomEquals(SimpleBean.class));
    }

    @Test
    public void testHasCustomHashCodeDetection() {
        // Object has no custom hashCode
        assertFalse(DeepEquals.hasCustomHashCode(Object.class));

        // String overrides hashCode
        assertTrue(DeepEquals.hasCustomHashCode(String.class));

        // Person overrides hashCode
        assertTrue(DeepEquals.hasCustomHashCode(Person.class));

        // SimpleBean does not override hashCode
        assertFalse(DeepEquals.hasCustomHashCode(SimpleBean.class));
    }

    /* --------------------------------------------------------------------- *
     *  5. deepHashCode tests – consistency with deepEquals
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepHashCodeConsistentForEqualObjects() {
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = Arrays.asList(1, 2, 3);
        assertTrue(DeepEquals.deepEquals(list1, list2));
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // Different content → different hash (not guaranteed but highly likely)
        List<Integer> list3 = Arrays.asList(1, 2, 4);
        assertFalse(DeepEquals.deepEquals(list1, list3));
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list3));
    }

    @Test
    public void testDeepHashCodeHandlesCircularReferences() {
        Node a1 = new Node("A");
        Node b1 = new Node("B");
        a1.next = b1;
        b1.next = a1; // circular

        Node a2 = new Node("A");
        Node b2 = new Node("B");
        a2.next = b2;
        b2.next = a2; // circular

        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertEquals(DeepEquals.deepHashCode(a1), DeepEquals.deepHashCode(a2));
    }

    /* --------------------------------------------------------------------- *
     *  6. Array comparison edge cases
     * --------------------------------------------------------------------- */

    @Test
    public void testArrayDimensionMismatch() {
        int[] oneDim = {1, 2, 3};
        int[][] twoDim = {{1, 2}, {3, 4}};
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(oneDim, twoDim, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("array dimensionality mismatch"));
    }

    @Test
    public void testArrayComponentTypeMismatch() {
        int[] ints = {1, 2, 3};
        long[] longs = {1L, 2L, 3L};
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(ints, longs, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("array component type mismatch"));
    }

    @Test
    public void testArrayLengthMismatch() {
        int[] a = {1, 2, 3};
        int[] b = {1, 2, 3, 4};
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a, b, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("array length mismatch"));
    }

    @Test
    public void testArrayElementMismatch() {
        String[] a = {"one", "two"};
        String[] b = {"one", "three"};
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a, b, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("array element mismatch"));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains(".[1]"));
    }

    /* --------------------------------------------------------------------- *
     *  7. Collection comparison edge cases
     * --------------------------------------------------------------------- */

    @Test
    public void testOrderedCollectionSizeMismatch() {
        List<String> l1 = Arrays.asList("a", "b");
        List<String> l2 = Collections.singletonList("a");
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(l1, l2, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("collection size mismatch"));
    }

    @Test
    public void testOrderedCollectionElementMismatch() {
        List<String> l1 = Arrays.asList("x", "y");
        List<String> l2 = Arrays.asList("x", "z");
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(l1, l2, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("collection element mismatch"));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains(".[1]"));
    }

    @Test
    public void testUnorderedCollectionMissingElement() {
        Set<Integer> s1 = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> s2 = new HashSet<>(Arrays.asList(1, 2));
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(s1, s2, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("missing collection element"));
    }

    /* --------------------------------------------------------------------- *
     *  8. Map comparison edge cases
     * --------------------------------------------------------------------- */

    @Test
    public void testMapSizeMismatch() {
        Map<String, Integer> m1 = Map.of("a", 1, "b", 2);
        Map<String, Integer> m2 = Map.of("a", 1);
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m2, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("map size mismatch"));
    }

    @Test
    public void testMapMissingKey() {
        Map<String, String> m1 = Map.of("k1", "v1", "k2", "v2");
        Map<String, String> m2 = Map.of("k1", "v1");
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m2, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("missing map key"));
    }

    @Test
    public void testMapValueMismatch() {
        Map<String, Integer> m1 = Map.of("x", 10);
        Map<String, Integer> m2 = Map.of("x", 20);
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m2, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("map value mismatch"));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("《\"x\" ⇨ 10》"));
    }

    /* --------------------------------------------------------------------- *
     *  9. AtomicBoolean handling
     * --------------------------------------------------------------------- */

    @Test
    public void testAtomicBooleanComparison() {
        AtomicBoolean a1 = new AtomicBoolean(true);
        AtomicBoolean a2 = new AtomicBoolean(true);
        AtomicBoolean a3 = new AtomicBoolean(false);
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));
    }

    /* --------------------------------------------------------------------- *
     * 10. Floating‑point epsilon handling
     * --------------------------------------------------------------------- */

    @Test
    public void testFloatingPointNearlyEqual() {
        double d1 = 0.1 + 0.2; // 0.30000000000000004
        double d2 = 0.3;
        assertTrue(DeepEquals.deepEquals(d1, d2));

        // Very small difference beyond epsilon should be false
        double d3 = 1e-16;
        double d4 = 0.0;
        assertFalse(DeepEquals.deepEquals(d3, d4));
    }

    /* --------------------------------------------------------------------- *
     * 11. Complex object with nested fields
     * --------------------------------------------------------------------- */

    @Test
    public void testNestedObjectDeepComparison() {
        Person p1 = new Person("Carol", 28);
        Person p2 = new Person("Carol", 28);
        assertTrue(DeepEquals.deepEquals(p1, p2));

        // Change nested field (age) – with custom equals ignored
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet()); // ignore custom equals
        Person p3 = new Person("Carol", 35);
        assertFalse(DeepEquals.deepEquals(p1, p3, opts));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains(".age"));
    }

    /* --------------------------------------------------------------------- *
     * 12. URL / URI handling (simple type conversion supported)
     * --------------------------------------------------------------------- */

    @Test
    public void testUrlAndUriEquality() throws Exception {
        URL u1 = new URL("http://example.com");
        URL u2 = new URL("http://example.com");
        URI uri1 = new URI("http://example.com");
        URI uri2 = new URI("http://example.com");

        assertTrue(DeepEquals.deepEquals(u1, u2));
        assertTrue(DeepEquals.deepEquals(uri1, uri2));
        assertFalse(DeepEquals.deepEquals(u1, uri1));
    }

    /* --------------------------------------------------------------------- *
     * 13. Verify that generateBreadcrumb produces a non‑null string for a diff
     * --------------------------------------------------------------------- */

    @Test
    public void testDiffMessageIsGenerated() {
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(1, 2, opts);
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.startsWith("[value mismatch]"));
    }

    /* --------------------------------------------------------------------- *
     * 14. Verify that deepEquals respects the recursive call handling
     * --------------------------------------------------------------------- */

    @Test
    public void testRecursiveCallOptionDoesNotLeakState() {
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(1, 2, opts);
        // After the call the internal formattingStack should be cleared – we can
        // safely invoke another deepEquals without side‑effects.
        assertTrue(DeepEquals.deepEquals("a", "a"));
    }
}
