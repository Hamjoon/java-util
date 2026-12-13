package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class DeepEqualsTest {

    /* --------------------------------------------------------------------- */
    /* Helper POJOs used by several tests                                    */
    /* --------------------------------------------------------------------- */

    /** Simple POJO with default Object.equals() */
    static class SimpleBean {
        int id;
        String name;

        SimpleBean(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** POJO that overrides equals() to compare only the "code" field */
    static class CustomEqualsBean {
        int code;
        String description;

        CustomEqualsBean(int code, String description) {
            this.code = code;
            this.description = description;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof CustomEqualsBean)) return false;
            return this.code == ((CustomEqualsBean) o).code;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(code);
        }
    }

    /** POJO that overrides hashCode() only */
    static class CustomHashBean {
        int value;

        CustomHashBean(int value) {
            this.value = value;
        }

        @Override
        public int hashCode() {
            return value * 31;
        }
    }

    /** Node used to create circular references */
    static class Node {
        String label;
        Node next;

        Node(String label) {
            this.label = label;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Simple primitive/value equality and diff generation                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSimpleEqualityAndDiff() {
        // equal primitives
        assertTrue(DeepEquals.deepEquals(42, 42));

        // unequal primitives -> diff must be generated
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(42, 43, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[value mismatch]"));
        assertTrue(diff.contains("Expected: 42"));
        assertTrue(diff.contains("Found: 43"));
    }

    /* --------------------------------------------------------------------- */
    /* 2. Floating‑point tolerance (nearlyEqual)                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFloatingPointTolerance() {
        // 0.1 + 0.2 is not exactly 0.3, but should be considered equal
        double a = 0.1 + 0.2;
        double b = 0.3;
        assertTrue(DeepEquals.deepEquals(a, b));

        // Numbers that differ beyond epsilon should be unequal
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(1.000000000000001, 1.0, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[value mismatch]"));
    }

    /* --------------------------------------------------------------------- */
    /* 3. String‑to‑Number matching when option is enabled                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStringToNumberOption() {
        Map<String, Object> opts = new HashMap<>();
        // option disabled -> mismatch
        assertFalse(DeepEquals.deepEquals("10", 10, opts));

        // enable the option
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals("10", 10, opts));

        // mismatched numeric value even with option enabled
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertFalse(DeepEquals.deepEquals("11", 10, opts));
    }

    /* --------------------------------------------------------------------- */
    /* 4. Ordered collection (List) – order matters                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testOrderedCollectionMismatch() {
        List<String> list1 = Arrays.asList("a", "b", "c");
        List<String> list2 = Arrays.asList("a", "c", "b");

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(list1, list2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        // The mismatch should be reported as a collection element mismatch
        assertTrue(diff.contains("[collection element mismatch]"));
    }

    /* --------------------------------------------------------------------- */
    /* 5. Unordered collection (Set) – missing element detection            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testUnorderedCollectionMissingElement() {
        Set<Integer> set1 = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> set2 = new HashSet<>(Arrays.asList(1, 2));

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(set1, set2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[missing collection element]"));
    }

    /* --------------------------------------------------------------------- */
    /* 6. Map value mismatch – diff should point to the offending entry      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMapValueMismatchDiff() {
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);

        Map<String, Integer> m2 = new HashMap<>();
        m2.put("one", 1);
        m2.put("two", 22); // different value

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        // Should contain map value mismatch phrase and the key "two"
        assertTrue(diff.contains("[map value mismatch]"));
        assertTrue(diff.contains("《\"two\" ⇨"));
    }

    /* --------------------------------------------------------------------- */
    /* 7. Array mismatches (dimension, component type, length, element)      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testArrayDimensionMismatch() {
        int[][] a1 = new int[2][3];
        int[][][] a2 = new int[2][3][4]; // extra dimension

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a1, a2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[array dimensionality mismatch]"));
    }

    @Test
    public void testArrayComponentTypeMismatch() {
        int[] ints = new int[]{1, 2, 3};
        long[] longs = new long[]{1L, 2L, 3L};

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(ints, longs, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[array component type mismatch]"));
    }

    @Test
    public void testArrayLengthMismatch() {
        String[] a1 = new String[]{"a", "b"};
        String[] a2 = new String[]{"a", "b", "c"};

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a1, a2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[array length mismatch]"));
    }

    @Test
    public void testArrayElementMismatch() {
        Double[] a1 = new Double[]{1.0, 2.0, 3.0};
        Double[] a2 = new Double[]{1.0, 9.0, 3.0};

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a1, a2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[array element mismatch]"));
    }

    /* --------------------------------------------------------------------- */
    /* 8. Custom equals handling – ignored vs used                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCustomEqualsUsedByDefault() {
        CustomEqualsBean c1 = new CustomEqualsBean(100, "first");
        CustomEqualsBean c2 = new CustomEqualsBean(100, "second"); // different description

        // By default DeepEquals uses the custom equals (code field only) -> should be equal
        assertTrue(DeepEquals.deepEquals(c1, c2));
    }

    @Test
    public void testCustomEqualsIgnoredWhenOptionEmptySet() {
        CustomEqualsBean c1 = new CustomEqualsBean(100, "first");
        CustomEqualsBean c2 = new CustomEqualsBean(100, "second");

        // Empty set => ignore all custom equals -> field‑by‑field comparison finds mismatch
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());

        assertFalse(DeepEquals.deepEquals(c1, c2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[field value mismatch]"));
    }

    @Test
    public void testCustomEqualsIgnoredForSpecificClass() {
        CustomEqualsBean c1 = new CustomEqualsBean(100, "first");
        CustomEqualsBean c2 = new CustomEqualsBean(100, "second");

        // Ignore only CustomEqualsBean -> field comparison should be performed
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(CustomEqualsBean.class));

        assertFalse(DeepEquals.deepEquals(c1, c2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[field value mismatch]"));
    }

    /* --------------------------------------------------------------------- */
    /* 9. hasCustomEquals / hasCustomHashCode detection                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHasCustomEqualsDetection() {
        assertTrue(DeepEquals.hasCustomEquals(CustomEqualsBean.class));
        assertFalse(DeepEquals.hasCustomEquals(SimpleBean.class));
    }

    @Test
    public void testHasCustomHashCodeDetection() {
        assertTrue(DeepEquals.hasCustomHashCode(CustomHashBean.class));
        assertFalse(DeepEquals.hasCustomHashCode(SimpleBean.class));
    }

    /* --------------------------------------------------------------------- */
    /* 10. deepHashCode consistency with deepEquals                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepHashCodeConsistency() {
        SimpleBean b1 = new SimpleBean(1, "alpha");
        SimpleBean b2 = new SimpleBean(1, "alpha");
        SimpleBean b3 = new SimpleBean(2, "beta");

        assertTrue(DeepEquals.deepEquals(b1, b2));
        assertEquals(DeepEquals.deepHashCode(b1), DeepEquals.deepHashCode(b2));

        assertFalse(DeepEquals.deepEquals(b1, b3));
        // Different objects may have different deep hash codes (not guaranteed equal)
        assertNotEquals(DeepEquals.deepHashCode(b1), DeepEquals.deepHashCode(b3));
    }

    /* --------------------------------------------------------------------- */
    /* 11. Circular reference handling – should not stack‑overflow            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCircularReferenceEquality() {
        Node n1 = new Node("first");
        Node n2 = new Node("second");
        n1.next = n2;
        n2.next = n1; // creates a cycle

        Node m1 = new Node("first");
        Node m2 = new Node("second");
        m1.next = m2;
        m2.next = m1; // same shape, same data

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
        m2.next = m1; // cycle with different label in second node

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(n1, m1, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        // The mismatch should be reported as a field value mismatch inside the Node
        assertTrue(diff.contains("[field value mismatch]"));
        assertTrue(diff.contains(".label"));
    }

    /* --------------------------------------------------------------------- */
    /* 12. AtomicBoolean comparison                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAtomicBooleanComparison() {
        AtomicBoolean a1 = new AtomicBoolean(true);
        AtomicBoolean a2 = new AtomicBoolean(true);
        AtomicBoolean a3 = new AtomicBoolean(false);

        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));
    }

    /* --------------------------------------------------------------------- */
    /* 13. Number conversion handling (BigDecimal vs Double)                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNumberConversionEquality() {
        BigDecimal bd = new BigDecimal("123456789.123456789");
        Double d = bd.doubleValue();

        // Within epsilon the two values are considered equal
        assertTrue(DeepEquals.deepEquals(bd, d));
    }

    @Test
    public void testNumberConversionInequality() {
        BigDecimal bd = new BigDecimal("1E30"); // far outside double range
        Double d = 1.0e30;

        // Should be considered unequal because of overflow check in compareNumbers
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(bd, d, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[value mismatch]"));
    }

    /* --------------------------------------------------------------------- */
    /* 14. Verify formatRootObject for simple types (indirectly via diff)      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRootObjectFormattingInDiff() {
        URI uri1 = URI.create("http://example.com/a");
        URI uri2 = URI.create("http://example.com/b");

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(uri1, uri2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        // Root description should contain the simple type name "URI"
        assertTrue(diff.contains("URI"));
    }
}
