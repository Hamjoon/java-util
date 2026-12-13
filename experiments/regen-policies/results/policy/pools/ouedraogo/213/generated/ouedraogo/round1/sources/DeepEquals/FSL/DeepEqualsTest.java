package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class DeepEqualsTest {

    /* ---------------------------------------------------------
     *  Helper classes used in the tests
     * ------------------------------------------------------- */
    // Simple POJO without custom equals / hashCode
    static class SimplePojo {
        int a;
        String b;

        SimplePojo(int a, String b) {
            this.a = a;
            this.b = b;
        }
    }

    // POJO with a custom equals implementation (field based)
    static class CustomEquals {
        int id;
        String name;

        CustomEquals(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof CustomEquals)) return false;
            CustomEquals other = (CustomEquals) o;
            return this.id == other.id && Objects.equals(this.name, other.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }
    }

    // POJO with a custom hashCode implementation only
    static class CustomHash {
        int id;

        CustomHash(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return id * 31;
        }
    }

    // Node class for circular reference testing
    static class Node {
        String name;
        Node next;

        Node(String name) {
            this.name = name;
        }
    }

    /* ---------------------------------------------------------
     *  Basic primitive / simple type equality
     * ------------------------------------------------------- */
    @Test
    public void testSimpleTypesEquality() {
        // Integer vs Integer
        assertTrue(DeepEquals.deepEquals(5, 5));

        // Different integers
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(5, 6, opts));
        assertNotNull(opts.get(DeepEquals.DIFF));

        // String equality
        assertTrue(DeepEquals.deepEquals("hello", "hello"));
        assertFalse(DeepEquals.deepEquals("hello", "world", opts));

        // Boolean equality
        assertTrue(DeepEquals.deepEquals(Boolean.TRUE, true));
        assertFalse(DeepEquals.deepEquals(Boolean.TRUE, Boolean.FALSE, opts));
    }

    @Test
    public void testFloatingPointPrecision() {
        // Values that differ only beyond the epsilon should be considered equal
        double a = 1.000000000000001;
        double b = 1.000000000000002;
        assertTrue(DeepEquals.deepEquals(a, b));

        // Values that differ more than epsilon must be reported as different
        double c = 1.0;
        double d = 1.0000001;
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(c, d, opts));
        assertNotNull(opts.get(DeepEquals.DIFF));
    }

    @Test
    public void testStringNumberMatchingOption() {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);

        // "10" vs Integer 10
        assertTrue(DeepEquals.deepEquals("10", 10, opts));

        // "10.5" vs Double 10.5
        assertTrue(DeepEquals.deepEquals("10.5", 10.5, opts));

        // Mismatch when option disabled
        Map<String, Object> optsDisabled = new HashMap<>();
        assertFalse(DeepEquals.deepEquals("10", 10, optsDisabled));
    }

    /* ---------------------------------------------------------
     *  Custom equals / hashCode handling
     * ------------------------------------------------------- */
    @Test
    public void testHasCustomEqualsDetection() {
        assertTrue(DeepEquals.hasCustomEquals(CustomEquals.class));
        assertFalse(DeepEquals.hasCustomEquals(SimplePojo.class));
    }

    @Test
    public void testHasCustomHashCodeDetection() {
        assertTrue(DeepEquals.hasCustomHashCode(CustomHash.class));
        assertFalse(DeepEquals.hasCustomHashCode(SimplePojo.class));
    }

    @Test
    public void testIgnoreCustomEqualsOption() {
        CustomEquals o1 = new CustomEquals(1, "Alice");
        CustomEquals o2 = new CustomEquals(1, "Bob"); // same id, different name -> custom equals would say false

        // Without ignoring custom equals -> should be false
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(o1, o2, opts));

        // Ignore all custom equals (empty set) -> field‑by‑field comparison should detect the name mismatch
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());
        assertFalse(DeepEquals.deepEquals(o1, o2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("field value mismatch"));

        // Ignore only CustomEquals class -> deep compare fields, still mismatch on name
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(CustomEquals.class));
        assertFalse(DeepEquals.deepEquals(o1, o2, opts));
        diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("field value mismatch"));
    }

    @Test
    public void testDeepEqualsUsesCustomEqualsWhenNotIgnored() {
        CustomEquals o1 = new CustomEquals(2, "Carol");
        CustomEquals o2 = new CustomEquals(2, "Carol");
        // Same data, custom equals returns true, deepEquals should be true even if we ignore fields
        assertTrue(DeepEquals.deepEquals(o1, o2));
    }

    /* ---------------------------------------------------------
     *  Collection handling
     * ------------------------------------------------------- */
    @Test
    public void testOrderedListEqualityAndMismatch() {
        List<String> list1 = Arrays.asList("a", "b", "c");
        List<String> list2 = Arrays.asList("a", "b", "c");
        assertTrue(DeepEquals.deepEquals(list1, list2));

        List<String> list3 = Arrays.asList("a", "c", "b");
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(list1, list3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("collection element mismatch"));
    }

    @Test
    public void testUnorderedSetEqualityAndMissingElement() {
        Set<Integer> set1 = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> set2 = new HashSet<>(Arrays.asList(3, 2, 1));
        assertTrue(DeepEquals.deepEquals(set1, set2));

        Set<Integer> set3 = new HashSet<>(Arrays.asList(1, 2));
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(set1, set3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("collection size mismatch"));
    }

    /* ---------------------------------------------------------
     *  Map handling
     * ------------------------------------------------------- */
    @Test
    public void testMapEqualityAndValueMismatch() {
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);

        Map<String, Integer> m2 = new HashMap<>();
        m2.put("one", 1);
        m2.put("two", 2);
        assertTrue(DeepEquals.deepEquals(m1, m2));

        // Change a value
        Map<String, Integer> m3 = new HashMap<>(m2);
        m3.put("two", 22);
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("map value mismatch"));
    }

    @Test
    public void testMapMissingKey() {
        Map<String, String> m1 = new HashMap<>();
        m1.put("k1", "v1");
        m1.put("k2", "v2");

        Map<String, String> m2 = new HashMap<>();
        m2.put("k1", "v1"); // missing k2

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("missing map key"));
    }

    /* ---------------------------------------------------------
     *  Array handling
     * ------------------------------------------------------- */
    @Test
    public void testArrayEqualityAndElementMismatch() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        assertTrue(DeepEquals.deepEquals(a1, a2));

        int[] a3 = {1, 2, 4};
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a1, a3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("array element mismatch"));
    }

    @Test
    public void testArrayDimensionAndComponentTypeMismatch() {
        int[][] a2d = {{1, 2}, {3, 4}};
        int[] a1d = {1, 2, 3, 4};

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a2d, a1d, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("array dimensionality mismatch") || diff.contains("type mismatch"));
    }

    @Test
    public void testArrayLengthMismatch() {
        String[] s1 = {"a", "b"};
        String[] s2 = {"a", "b", "c"};
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(s1, s2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("array length mismatch"));
    }

    /* ---------------------------------------------------------
     *  Circular reference handling
     * ------------------------------------------------------- */
    @Test
    public void testCircularReferenceEquality() {
        Node n1 = new Node("first");
        Node n2 = new Node("second");
        n1.next = n2;
        n2.next = n1; // create cycle

        Node m1 = new Node("first");
        Node m2 = new Node("second");
        m1.next = m2;
        m2.next = m1; // same shape

        assertTrue(DeepEquals.deepEquals(n1, m1));
    }

    @Test
    public void testCircularReferenceMismatch() {
        Node n1 = new Node("first");
        Node n2 = new Node("second");
        n1.next = n2;
        n2.next = n1; // cycle

        Node m1 = new Node("first");
        Node m2 = new Node("different");
        m1.next = m2;
        m2.next = m1; // same cycle shape, but different field value

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(n1, m1, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertTrue(diff.contains("field value mismatch"));
    }

    /* ---------------------------------------------------------
     *  deepHashCode consistency
     * ------------------------------------------------------- */
    @Test
    public void testDeepHashCodeMatchesForEqualObjects() {
        SimplePojo p1 = new SimplePojo(10, "test");
        SimplePojo p2 = new SimplePojo(10, "test");
        assertTrue(DeepEquals.deepEquals(p1, p2));

        int h1 = DeepEquals.deepHashCode(p1);
        int h2 = DeepEquals.deepHashCode(p2);
        assertEquals(h1, h2);
    }

    @Test
    public void testDeepHashCodeDiffersForDifferentObjects() {
        SimplePojo p1 = new SimplePojo(10, "test");
        SimplePojo p2 = new SimplePojo(11, "test");
        assertFalse(DeepEquals.deepEquals(p1, p2));

        int h1 = DeepEquals.deepHashCode(p1);
        int h2 = DeepEquals.deepHashCode(p2);
        // Not guaranteed to be different, but highly likely – we just ensure they are not trivially equal for this simple case
        assertNotEquals(h1, h2);
    }

    /* ---------------------------------------------------------
     *  Diff description sanity checks
     * ------------------------------------------------------- */
    @Test
    public void testDiffContainsRootAndPathInformation() {
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = Arrays.asList(1, 9, 3);
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(list1, list2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        // Should contain root collection notation and the index where mismatch occurs
        assertTrue(diff.contains("ArrayList"));
        assertTrue(diff.contains("[1]"));
        assertTrue(diff.contains("Expected"));
        assertTrue(diff.contains("Found"));
    }
}
