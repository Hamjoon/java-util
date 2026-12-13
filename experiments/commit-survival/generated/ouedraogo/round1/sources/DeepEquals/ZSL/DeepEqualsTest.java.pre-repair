package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class DeepEqualsTest {

    /* -------------------------------------------------------
     * Helper classes used in the tests
     * -----------------------------------------------------*/

    /** Class without custom equals/hashCode – fields are compared reflectively */
    public static class SimpleNoEquals {
        private int id;
        private String name;

        public SimpleNoEquals(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** Class with custom equals and hashCode based on a single field */
    public static class WithCustomEquals {
        private final String key;

        public WithCustomEquals(String key) {
            this.key = key;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof WithCustomEquals)) return false;
            WithCustomEquals that = (WithCustomEquals) o;
            return Objects.equals(key, that.key);
        }

        @Override
        public int hashCode() {
            return Objects.hash(key);
        }
    }

    /** Class with custom equals that deliberately mismatches the field values */
    public static class WithBadEquals {
        private final int value;

        public WithBadEquals(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            // always false – forces DeepEquals to fall back to field comparison when ignored
            return false;
        }
    }

    /* -------------------------------------------------------
     * Tests for primitive and simple object handling
     * -----------------------------------------------------*/

    @Test
    public void testSimpleObjectsEqual() {
        SimpleNoEquals a = new SimpleNoEquals(1, "alpha");
        SimpleNoEquals b = new SimpleNoEquals(1, "alpha");
        assertTrue(DeepEquals.deepEquals(a, b));
    }

    @Test
    public void testSimpleObjectsNotEqual() {
        SimpleNoEquals a = new SimpleNoEquals(1, "alpha");
        SimpleNoEquals b = new SimpleNoEquals(2, "beta");
        assertFalse(DeepEquals.deepEquals(a, b));
    }

    @Test
    public void testCustomEqualsUsedByDefault() {
        WithCustomEquals a = new WithCustomEquals("key");
        WithCustomEquals b = new WithCustomEquals("key");
        assertTrue(DeepEquals.deepEquals(a, b));
    }

    @Test
    public void testCustomEqualsIgnoredViaOption() {
        WithCustomEquals a = new WithCustomEquals("key1");
        WithCustomEquals b = new WithCustomEquals("key2");
        Set<Class<?>> ignore = new HashSet<>();
        ignore.add(WithCustomEquals.class);
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignore);
        // fields differ, so deepEquals should be false when custom equals is ignored
        assertFalse(DeepEquals.deepEquals(a, b, opts));
    }

    @Test
    public void testCustomEqualsIgnoredButFieldsMatch() {
        WithCustomEquals a = new WithCustomEquals("same");
        WithCustomEquals b = new WithCustomEquals("same");
        Set<Class<?>> ignore = new HashSet<>();
        ignore.add(WithCustomEquals.class);
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignore);
        // fields are identical, deepEquals must be true even though custom equals is ignored
        assertTrue(DeepEquals.deepEquals(a, b, opts));
    }

    @Test
    public void testHasCustomEqualsDetection() {
        assertTrue(DeepEquals.hasCustomEquals(WithCustomEquals.class));
        assertFalse(DeepEquals.hasCustomEquals(SimpleNoEquals.class));
    }

    @Test
    public void testHasCustomHashCodeDetection() {
        assertTrue(DeepEquals.hasCustomHashCode(WithCustomEquals.class));
        assertFalse(DeepEquals.hasCustomHashCode(SimpleNoEquals.class));
    }

    /* -------------------------------------------------------
     * Number comparison tests (including epsilon handling)
     * -----------------------------------------------------*/

    @Test
    public void testIntegerAndLongEquality() {
        Integer i = 42;
        Long l = 42L;
        assertTrue(DeepEquals.deepEquals(i, l));
    }

    @Test
    public void testFloatDoubleWithinEpsilon() {
        Float f = 1.000001f;
        Double d = 1.000001d;
        assertTrue(DeepEquals.deepEquals(f, d));
    }

    @Test
    public void testFloatDoubleBeyondEpsilon() {
        Float f = 1.0f;
        Double d = 1.1d;
        assertFalse(DeepEquals.deepEquals(f, d));
    }

    @Test
    public void testStringNumberMatchingEnabled() {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals("123", 123, opts));
        assertTrue(DeepEquals.deepEquals("123.45", 123.45, opts));
    }

    @Test
    public void testStringNumberMatchingDisabled() {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, false);
        assertFalse(DeepEquals.deepEquals("123", 123, opts));
    }

    @Test
    public void testAtomicBooleanComparison() {
        AtomicBoolean a = new AtomicBoolean(true);
        AtomicBoolean b = new AtomicBoolean(true);
        AtomicBoolean c = new AtomicBoolean(false);
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));
    }

    /* -------------------------------------------------------
     * Collection, Set, Map and Array handling tests
     * -----------------------------------------------------*/

    @Test
    public void testOrderedListEquality() {
        List<String> l1 = Arrays.asList("a", "b", "c");
        List<String> l2 = Arrays.asList("a", "b", "c");
        assertTrue(DeepEquals.deepEquals(l1, l2));
    }

    @Test
    public void testOrderedListInequalityDueToOrder() {
        List<String> l1 = Arrays.asList("a", "b", "c");
        List<String> l2 = Arrays.asList("c", "b", "a");
        assertFalse(DeepEquals.deepEquals(l1, l2));
    }

    @Test
    public void testUnorderedSetEquality() {
        Set<Integer> s1 = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> s2 = new HashSet<>(Arrays.asList(3, 2, 1));
        assertTrue(DeepEquals.deepEquals(s1, s2));
    }

    @Test
    public void testUnorderedSetInequality() {
        Set<Integer> s1 = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> s2 = new HashSet<>(Arrays.asList(1, 2, 4));
        assertFalse(DeepEquals.deepEquals(s1, s2));
    }

    @Test
    public void testMapEquality() {
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("x", 1);
        m1.put("y", 2);
        Map<String, Integer> m2 = new LinkedHashMap<>();
        m2.put("y", 2);
        m2.put("x", 1);
        assertTrue(DeepEquals.deepEquals(m1, m2));
    }

    @Test
    public void testMapInequalityDifferentValues() {
        Map<String, Integer> m1 = Collections.singletonMap("x", 1);
        Map<String, Integer> m2 = Collections.singletonMap("x", 2);
        assertFalse(DeepEquals.deepEquals(m1, m2));
    }

    @Test
    public void testArrayEquality() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        assertTrue(DeepEquals.deepEquals(a1, a2));
    }

    @Test
    public void testArrayInequalityDifferentLength() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3, 4};
        assertFalse(DeepEquals.deepEquals(a1, a2));
    }

    @Test
    public void testArrayOfObjectsEquality() {
        String[] s1 = {"a", "b"};
        String[] s2 = {"a", "b"};
        assertTrue(DeepEquals.deepEquals(s1, s2));
    }

    @Test
    public void testArrayOfObjectsInequality() {
        String[] s1 = {"a", "b"};
        String[] s2 = {"b", "a"};
        assertFalse(DeepEquals.deepEquals(s1, s2));
    }

    /* -------------------------------------------------------
     * Cycle detection test
     * -----------------------------------------------------*/

    public static class Node {
        Node next;
        int value;

        public Node(int value) {
            this.value = value;
        }
    }

    @Test
    public void testCyclicGraphEquality() {
        Node a1 = new Node(1);
        Node a2 = new Node(2);
        a1.next = a2;
        a2.next = a1; // cycle

        Node b1 = new Node(1);
        Node b2 = new Node(2);
        b1.next = b2;
        b2.next = b1; // same shape

        assertTrue(DeepEquals.deepEquals(a1, b1));
    }

    @Test
    public void testCyclicGraphInequality() {
        Node a1 = new Node(1);
        Node a2 = new Node(2);
        a1.next = a2;
        a2.next = a1; // cycle

        Node b1 = new Node(1);
        Node b2 = new Node(3); // different value
        b1.next = b2;
        b2.next = b1;

        assertFalse(DeepEquals.deepEquals(a1, b1));
    }

    /* -------------------------------------------------------
     * deepHashCode tests
     * -----------------------------------------------------*/

    @Test
    public void testDeepHashCodeConsistentForEqualObjects() {
        SimpleNoEquals a = new SimpleNoEquals(10, "test");
        SimpleNoEquals b = new SimpleNoEquals(10, "test");
        int hashA = DeepEquals.deepHashCode(a);
        int hashB = DeepEquals.deepHashCode(b);
        assertEquals(hashA, hashB);
    }

    @Test
    public void testDeepHashCodeUsesCustomHashWhenPresent() {
        WithCustomEquals a = new WithCustomEquals("alpha");
        WithCustomEquals b = new WithCustomEquals("alpha");
        int hashA = DeepEquals.deepHashCode(a);
        int hashB = DeepEquals.deepHashCode(b);
        // Since WithCustomEquals overrides hashCode, both hashes must be equal to that implementation
        assertEquals(a.hashCode(), hashA);
        assertEquals(b.hashCode(), hashB);
        assertEquals(hashA, hashB);
    }

    @Test
    public void testDeepHashCodeForCollectionsOrderSensitive() {
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = Arrays.asList(3, 2, 1);
        int h1 = DeepEquals.deepHashCode(list1);
        int h2 = DeepEquals.deepHashCode(list2);
        assertNotEquals(h1, h2);
    }

    @Test
    public void testDeepHashCodeForSetsOrderInsensitive() {
        Set<String> s1 = new HashSet<>(Arrays.asList("a", "b", "c"));
        Set<String> s2 = new HashSet<>(Arrays.asList("c", "b", "a"));
        int h1 = DeepEquals.deepHashCode(s1);
        int h2 = DeepEquals.deepHashCode(s2);
        // For sets, order does not affect the hash because elements are added individually
        assertEquals(h1, h2);
    }

    /* -------------------------------------------------------
     * Utility method tests
     * -----------------------------------------------------*/

    @Test
    public void testIsContainerType() {
        assertTrue(DeepEquals.isContainerType(new ArrayList<>()));
        assertTrue(DeepEquals.isContainerType(new HashMap<>()));
        assertFalse(DeepEquals.isContainerType("string"));
        assertFalse(DeepEquals.isContainerType(123));
    }

    @Test
    public void testNullHandling() {
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, new Object()));
        assertFalse(DeepEquals.deepEquals(new Object(), null));
    }

    /* -------------------------------------------------------
     * ItemsToCompare behavior (equals, hashCode, toString)
     * -----------------------------------------------------*/

    @Test
    public void testItemsToCompareEqualityAndHashCode() throws Exception {
        // Use reflection to instantiate the private static class
        Class<?> inner = Class.forName("com.cedarsoftware.util.DeepEquals$ItemsToCompare");
        java.lang.reflect.Constructor<?> ctor = inner.getDeclaredConstructor(Object.class, Object.class);
        ctor.setAccessible(true);
        Object i1 = ctor.newInstance("a", "b");
        Object i2 = ctor.newInstance("a", "b");
        Object i3 = ctor.newInstance("b", "a");

        // equals based on identity (==)
        assertTrue(i1.equals(i1));
        assertFalse(i1.equals(i2)); // different instances
        assertFalse(i1.equals(i3));

        // hashCode uses underlying objects' hashCodes
        int expectedHash = ("a".hashCode()) + ("b".hashCode());
        assertEquals(expectedHash, i1.hashCode());

        // toString should contain class names
        String s = i1.toString();
        assertTrue(s.contains("java.lang.String"));
    }
}
