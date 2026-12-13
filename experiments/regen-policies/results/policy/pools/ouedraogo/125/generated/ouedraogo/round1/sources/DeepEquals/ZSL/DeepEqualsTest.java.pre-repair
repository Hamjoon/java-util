package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class DeepEqualsTest {

    /** Simple POJO with a custom equals implementation (based only on the name). */
    static class Person {
        String name;
        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            // custom equals ignores the age field
            return Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    /** Simple POJO without a custom equals (relies on Object.equals). */
    static class SimpleBean {
        String a;
        int b;

        SimpleBean(String a, int b) {
            this.a = a;
            this.b = b;
        }
    }

    /** Node class used to build circular references. */
    static class Node {
        String value;
        Node next;

        Node(String value) {
            this.value = value;
        }
    }

    @Test
    public void testPrimitiveAndWrapperEquality() {
        assertTrue(DeepEquals.deepEquals(10, 10));
        assertTrue(DeepEquals.deepEquals(Integer.valueOf(10), Integer.valueOf(10)));

        assertFalse(DeepEquals.deepEquals(10, 11));
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(10, 11, opts);
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("value mismatch"));
    }

    @Test
    public void testStringNumberMatchingOption() {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals("123", 123, opts));

        // without the option it must be false
        assertFalse(DeepEquals.deepEquals("123", 123));
    }

    @Test
    public void testOrderedCollectionEqualityAndDiff() {
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = Arrays.asList(1, 2, 3);
        assertTrue(DeepEquals.deepEquals(list1, list2));

        List<Integer> list3 = Arrays.asList(1, 3, 2); // order different
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(list1, list3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("collection element mismatch"));
    }

    @Test
    public void testUnorderedCollectionEqualityAndDiff() {
        Set<String> set1 = new HashSet<>(Arrays.asList("a", "b", "c"));
        Set<String> set2 = new HashSet<>(Arrays.asList("c", "b", "a"));
        assertTrue(DeepEquals.deepEquals(set1, set2));

        Set<String> set3 = new HashSet<>(Arrays.asList("a", "b"));
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(set1, set3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("missing collection element"));
    }

    @Test
    public void testMapEqualityAndDiff() {
        Map<String, Integer> m1 = new LinkedHashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);

        Map<String, Integer> m2 = new LinkedHashMap<>();
        m2.put("one", 1);
        m2.put("two", 2);
        assertTrue(DeepEquals.deepEquals(m1, m2));

        Map<String, Integer> m3 = new LinkedHashMap<>();
        m3.put("one", 1);
        m3.put("two", 3); // different value
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("map value mismatch"));
    }

    @Test
    public void testArrayEqualityAndDiff() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        assertTrue(DeepEquals.deepEquals(a1, a2));

        int[] a3 = {1, 2, 4};
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a1, a3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("array element mismatch"));
    }

    @Test
    public void testCustomEqualsIgnored() {
        Person p1 = new Person("Alice", 30);
        Person p2 = new Person("Alice", 40); // same name, different age

        // Default behavior: custom equals is used, so they are considered equal
        assertTrue(DeepEquals.deepEquals(p1, p2));

        // Ignore custom equals for Person.class
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.singleton(Person.class));
        assertFalse(DeepEquals.deepEquals(p1, p2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("field value mismatch"));
        assertTrue(diff.contains(".age"));
    }

    @Test
    public void testIgnoreAllCustomEquals() {
        Person p1 = new Person("Bob", 25);
        Person p2 = new Person("Bob", 35);

        // Empty set means ignore all custom equals
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());
        assertFalse(DeepEquals.deepEquals(p1, p2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains(".age"));
    }

    @Test
    public void testHasCustomEqualsDetection() {
        assertTrue(DeepEquals.hasCustomEquals(Person.class));
        assertFalse(DeepEquals.hasCustomEquals(SimpleBean.class));
    }

    @Test
    public void testCircularReferenceEquality() {
        Node n1 = new Node("root");
        Node n2 = new Node("child");
        n1.next = n2;
        n2.next = n1; // circular back to root

        Node m1 = new Node("root");
        Node m2 = new Node("child");
        m1.next = m2;
        m2.next = m1; // same shape

        assertTrue(DeepEquals.deepEquals(n1, m1));
    }

    @Test
    public void testCircularReferenceDiff() {
        Node n1 = new Node("root");
        Node n2 = new Node("child");
        n1.next = n2;
        n2.next = n1;

        Node m1 = new Node("root");
        Node m2 = new Node("different"); // different value
        m1.next = m2;
        m2.next = m1;

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(n1, m1, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("field value mismatch"));
        assertTrue(diff.contains(".value"));
    }

    @Test
    public void testDeepHashCodeConsistency() {
        List<String> list1 = Arrays.asList("x", "y", "z");
        List<String> list2 = Arrays.asList("x", "y", "z");
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // Different content => different hash (not guaranteed but highly likely)
        List<String> list3 = Arrays.asList("x", "y", "a");
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list3));
    }

    @Test
    public void testNumberComparisonWithPrecision() {
        double d1 = 0.1 + 0.2; // 0.30000000000000004
        double d2 = 0.3;
        assertTrue(DeepEquals.deepEquals(d1, d2));

        // Very large BigDecimal versus double (outside double range) must be false
        BigDecimal big = new BigDecimal("1E400");
        assertFalse(DeepEquals.deepEquals(big, Double.MAX_VALUE));
    }

    @Test
    public void testComplexObjectFormattingInDiff() {
        SimpleBean b1 = new SimpleBean("foo", 1);
        SimpleBean b2 = new SimpleBean("foo", 2);
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(b1, b2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        // The diff should reference the field 'b' and show the expected/found values
        assertTrue(diff.contains(".b"));
        assertTrue(diff.contains("Expected: 1"));
        assertTrue(diff.contains("Found: 2"));
    }

    @Test
    public void testURIAndURLSimpleEquality() throws Exception {
        URI uri1 = new URI("http://example.com");
        URI uri2 = new URI("http://example.com");
        assertTrue(DeepEquals.deepEquals(uri1, uri2));

        URL url1 = new URL("http://example.com");
        URL url2 = new URL("http://example.com");
        assertTrue(DeepEquals.deepEquals(url1, url2));
    }

    @Test
    public void testAtomicBooleanEquality() {
        AtomicBoolean ab1 = new AtomicBoolean(true);
        AtomicBoolean ab2 = new AtomicBoolean(true);
        AtomicBoolean ab3 = new AtomicBoolean(false);
        assertTrue(DeepEquals.deepEquals(ab1, ab2));
        assertFalse(DeepEquals.deepEquals(ab1, ab3));
    }
}
