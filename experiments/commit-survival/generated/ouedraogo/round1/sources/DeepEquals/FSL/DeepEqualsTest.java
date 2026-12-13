package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class DeepEqualsTest {

    // ----------------------------------------------------------------------
    // Helper classes used in tests
    // ----------------------------------------------------------------------
    private static class Node {
        Node next;
        int value;

        Node(int value) {
            this.value = value;
        }
    }

    private static class WithCustomEquals {
        int id;

        WithCustomEquals(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            // deliberately incorrect – always returns false
            return false;
        }

        @Override
        public int hashCode() {
            return id;
        }
    }

    // ----------------------------------------------------------------------
    // DeepEquals – primitive / number handling
    // ----------------------------------------------------------------------
    @Test
    public void testDeepEqualsNumbersAndPrimitives() {
        // int vs long – same value
        assertTrue(DeepEquals.deepEquals(42, 42L));

        // double vs float – within default epsilon
        assertTrue(DeepEquals.deepEquals(0.123456789d, 0.1234567f));

        // double vs float – outside epsilon
        assertFalse(DeepEquals.deepEquals(0.123456789d, 0.123f));

        // Number vs String – default false
        assertFalse(DeepEquals.deepEquals("123", 123));

        // Number vs String – allowed via options
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals("123", 123, opts));
        assertTrue(DeepEquals.deepEquals(456, "456", opts));

        // Number vs String – still false when string not numeric
        assertFalse(DeepEquals.deepEquals("abc", 123, opts));
    }

    // ----------------------------------------------------------------------
    // DeepEquals – AtomicBoolean handling
    // ----------------------------------------------------------------------
    @Test
    public void testDeepEqualsAtomicBoolean() {
        AtomicBoolean a1 = new AtomicBoolean(true);
        AtomicBoolean a2 = new AtomicBoolean(true);
        AtomicBoolean a3 = new AtomicBoolean(false);

        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));
    }

    // ----------------------------------------------------------------------
    // DeepEquals – ordered collections (List)
    // ----------------------------------------------------------------------
    @Test
    public void testDeepEqualsOrderedCollections() {
        List<Integer> l1 = Arrays.asList(1, 2, 3);
        List<Integer> l2 = Arrays.asList(1, 2, 3);
        List<Integer> l3 = Arrays.asList(3, 2, 1);

        assertTrue(DeepEquals.deepEquals(l1, l2));
        assertFalse(DeepEquals.deepEquals(l1, l3));
    }

    // ----------------------------------------------------------------------
    // DeepEquals – unordered collections (Set)
    // ----------------------------------------------------------------------
    @Test
    public void testDeepEqualsUnorderedCollections() {
        Set<String> s1 = new HashSet<>(Arrays.asList("a", "b", "c"));
        Set<String> s2 = new HashSet<>(Arrays.asList("c", "b", "a"));
        Set<String> s3 = new HashSet<>(Arrays.asList("a", "b"));

        assertTrue(DeepEquals.deepEquals(s1, s2));
        assertFalse(DeepEquals.deepEquals(s1, s3));
    }

    // ----------------------------------------------------------------------
    // DeepEquals – Map handling
    // ----------------------------------------------------------------------
    @Test
    public void testDeepEqualsMaps() {
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);

        Map<String, Integer> m2 = new LinkedHashMap<>();
        m2.put("two", 2);
        m2.put("one", 1);

        Map<String, Integer> m3 = new HashMap<>();
        m3.put("one", 1);
        m3.put("two", 3); // different value

        assertTrue(DeepEquals.deepEquals(m1, m2));
        assertFalse(DeepEquals.deepEquals(m1, m3));
    }

    // ----------------------------------------------------------------------
    // DeepEquals – array handling
    // ----------------------------------------------------------------------
    @Test
    public void testDeepEqualsArrays() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {3, 2, 1};

        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        String[] s1 = {"x", "y"};
        String[] s2 = {"x", "y"};
        assertTrue(DeepEquals.deepEquals(s1, s2));
    }

    // ----------------------------------------------------------------------
    // DeepEquals – cyclic object graphs
    // ----------------------------------------------------------------------
    @Test
    public void testDeepEqualsCycles() {
        Node n1 = new Node(1);
        Node n2 = new Node(2);
        n1.next = n2;
        n2.next = n1; // cycle

        Node m1 = new Node(1);
        Node m2 = new Node(2);
        m1.next = m2;
        m2.next = m1; // same shape

        assertTrue(DeepEquals.deepEquals(n1, m1));

        // break the cycle on one side
        Node p1 = new Node(1);
        Node p2 = new Node(2);
        p1.next = p2;
        p2.next = null;

        assertFalse(DeepEquals.deepEquals(n1, p1));
    }

    // ----------------------------------------------------------------------
    // isContainerType utility
    // ----------------------------------------------------------------------
    @Test
    public void testIsContainerType() {
        assertTrue(DeepEquals.isContainerType(new ArrayList<>()));
        assertTrue(DeepEquals.isContainerType(new HashSet<>()));
        assertTrue(DeepEquals.isContainerType(new HashMap<>()));

        assertFalse(DeepEquals.isContainerType("not a container"));
        assertFalse(DeepEquals.isContainerType(123));
    }

    // ----------------------------------------------------------------------
    // hasCustomEquals / hasCustomHashCode detection
    // ----------------------------------------------------------------------
    @Test
    public void testHasCustomEqualsAndHashCode() {
        // String overrides equals and hashCode
        assertTrue(DeepEquals.hasCustomEquals(String.class));
        assertTrue(DeepEquals.hasCustomHashCode(String.class));

        // Object does not
        assertFalse(DeepEquals.hasCustomEquals(Object.class));
        assertFalse(DeepEquals.hasCustomHashCode(Object.class));

        // Our own class without overrides
        assertFalse(DeepEquals.hasCustomEquals(WithCustomEquals.class));
        // WithCustomEquals overrides equals but not hashCode (hashCode is overridden, actually we overrode hashCode)
        assertTrue(DeepEquals.hasCustomEquals(WithCustomEquals.class));
        assertTrue(DeepEquals.hasCustomHashCode(WithCustomEquals.class));
    }

    // ----------------------------------------------------------------------
    // Options – ignore custom equals
    // ----------------------------------------------------------------------
    @Test
    public void testIgnoreCustomEqualsOption() {
        WithCustomEquals a = new WithCustomEquals(10);
        WithCustomEquals b = new WithCustomEquals(10);

        // Default uses the faulty equals → false
        assertFalse(DeepEquals.deepEquals(a, b));

        // Provide IGNORE_CUSTOM_EQUALS with an empty Set → custom equals ignored
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());
        assertTrue(DeepEquals.deepEquals(a, b, opts));

        // Provide a Set that does NOT contain the class → still uses custom equals
        Set<Class<?>> ignoreSet = new HashSet<>();
        ignoreSet.add(String.class); // unrelated class
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignoreSet);
        assertFalse(DeepEquals.deepEquals(a, b, opts));
    }

    // ----------------------------------------------------------------------
    // ItemsToCompare – equals, hashCode, toString via reflection
    // ----------------------------------------------------------------------
    @Test
    public void testItemsToCompareEqualsHashCodeToString() throws Exception {
        Class<?> innerClass = Class.forName("com.cedarsoftware.util.DeepEquals$ItemsToCompare");
        Constructor<?> ctor = innerClass.getDeclaredConstructor(Object.class, Object.class);
        ctor.setAccessible(true);

        Object obj1 = "first";
        Object obj2 = "second";

        Object itc1 = ctor.newInstance(obj1, obj2);
        Object itc2 = ctor.newInstance(obj1, obj2);
        Object itc3 = ctor.newInstance(obj2, obj1);

        // equals based on identity of contained objects
        assertTrue(itc1.equals(itc2));
        assertFalse(itc1.equals(itc3));

        // hashCode is sum of component hashCodes
        Method hashMethod = innerClass.getMethod("hashCode");
        int expectedHash = (obj1 != null ? obj1.hashCode() : 0) + (obj2 != null ? obj2.hashCode() : 0);
        assertEquals(expectedHash, hashMethod.invoke(itc1));

        // toString – class names for non‑primitive components
        Method toStringMethod = innerClass.getMethod("toString");
        String txt = (String) toStringMethod.invoke(itc1);
        assertTrue(txt.contains("java.lang.String"));
        assertTrue(txt.contains("java.lang.String"));
    }

    // ----------------------------------------------------------------------
    // deepHashCode – deterministic hashing
    // ----------------------------------------------------------------------
    @Test
    public void testDeepHashCodeDeterminism() {
        List<Object> list1 = new ArrayList<>();
        list1.add(1);
        list1.add("a");
        list1.add(Arrays.asList(2, 3));

        List<Object> list2 = new ArrayList<>();
        list2.add(1);
        list2.add("a");
        list2.add(Arrays.asList(2, 3));

        int h1 = DeepEquals.deepHashCode(list1);
        int h2 = DeepEquals.deepHashCode(list2);
        assertEquals(h1, h2);

        // change a nested value → hash changes
        ((List<?>) list2.get(2)).set(0, 99);
        int h3 = DeepEquals.deepHashCode(list2);
        assertNotEquals(h1, h3);
    }

    // ----------------------------------------------------------------------
    // deepHashCode – handling of floating point epsilon
    // ----------------------------------------------------------------------
    @Test
    public void testDeepHashCodeFloatingPointNormalization() {
        Double d1 = 0.1234567890123;
        Double d2 = 0.1234567890124; // difference smaller than epsilon used in hash

        int h1 = DeepEquals.deepHashCode(d1);
        int h2 = DeepEquals.deepHashCode(d2);

        // Because hashDouble normalises to 10 decimal places, these two should hash equal
        assertEquals(h1, h2);
    }

    // ----------------------------------------------------------------------
    // deepEquals – string vs number with ALLOW_STRINGS_TO_MATCH_NUMBERS option
    // ----------------------------------------------------------------------
    @Test
    public void testAllowStringNumberMatchingOption() {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);

        assertTrue(DeepEquals.deepEquals("123.45", new BigDecimal("123.45"), opts));
        assertTrue(DeepEquals.deepEquals(new BigDecimal("99.99"), "99.99", opts));

        // without the option it must be false
        assertFalse(DeepEquals.deepEquals("123.45", new BigDecimal("123.45")));
    }

    // ----------------------------------------------------------------------
    // deepEquals – null handling and same‑instance shortcut
    // ----------------------------------------------------------------------
    @Test
    public void testDeepEqualsNullsAndIdentity() {
        Object o = new Object();
        assertTrue(DeepEquals.deepEquals(o, o)); // same instance

        assertFalse(DeepEquals.deepEquals(null, o));
        assertFalse(DeepEquals.deepEquals(o, null));
        assertTrue(DeepEquals.deepEquals(null, null));
    }
}
