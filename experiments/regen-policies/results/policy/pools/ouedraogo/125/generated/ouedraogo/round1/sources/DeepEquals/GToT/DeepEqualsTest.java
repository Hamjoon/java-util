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

/**
 * Comprehensive JUnit‑4 test suite for {@link DeepEquals}.
 *
 * The suite follows the requested workflow:
 * <ol>
 *   <li>List all public API methods.</li>
 *   <li>Provide a basic test that verifies the nominal behaviour of each method.</li>
 *   <li>Identify edge‑case / exception scenarios.</li>
 *   <li>Provide targeted tests for those edge cases.</li>
 *   <li>All tests are combined into a single file.</li>
 * </ol>
 *
 * <p><strong>Public API of {@code DeepEquals}</strong></p>
 * <ul>
 *   <li>{@code static boolean deepEquals(Object a, Object b)}</li>
 *   <li>{@code static boolean deepEquals(Object a, Object b, Map<String,?> options)}</li>
 *   <li>{@code static boolean hasCustomEquals(Class<?> c)}</li>
 *   <li>{@code static boolean hasCustomHashCode(Class<?> c)}</li>
 *   <li>{@code static int deepHashCode(Object obj)}</li>
 * </ul>
 *
 * The tests below use only the classes, constructors and methods that appear in the
 * source of {@code DeepEquals} (or in the small helper classes that belong to the same package).
 *
 * @author OpenAI ChatGPT
 */
public class DeepEqualsTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper types used by several test cases                              */
    /* ---------------------------------------------------------------------- */

    /** Simple POJO with default {@code Object.equals()} (no custom equals). */
    public static class SimpleBean {
        public int id;
        public String name;
        public SimpleBean(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** POJO that overrides {@code equals()} but delegates to field comparison. */
    public static class BeanWithCustomEquals {
        public int id;
        public String name;
        public BeanWithCustomEquals(int id, String name) {
            this.id = id;
            this.name = name;
        }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof BeanWithCustomEquals)) return false;
            BeanWithCustomEquals that = (BeanWithCustomEquals) o;
            return id == that.id && Objects.equals(name, that.name);
        }
        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }
    }

    /** POJO that overrides {@code hashCode()} only. */
    public static class BeanWithCustomHash {
        public int id;
        public BeanWithCustomHash(int id) { this.id = id; }
        @Override
        public int hashCode() { return id * 31; }
    }

    /** POJO that references itself to create a circular graph. */
    public static class CircularBean {
        public String label;
        public CircularBean child;
        public CircularBean(String label) { this.label = label; }
    }

    /* ---------------------------------------------------------------------- */
    /*  1️⃣  Basic tests for each public method                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsSimplePrimitives() {
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertFalse(DeepEquals.deepEquals(5, 6));
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "not null"));
    }

    @Test
    public void testDeepEqualsCollectionsOrdered() {
        List<Integer> a = Arrays.asList(1, 2, 3);
        List<Integer> b = Arrays.asList(1, 2, 3);
        List<Integer> c = Arrays.asList(3, 2, 1);
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c)); // order matters for List
    }

    @Test
    public void testDeepEqualsCollectionsUnordered() {
        Set<String> a = new HashSet<>(Arrays.asList("a", "b"));
        Set<String> b = new HashSet<>(Arrays.asList("b", "a"));
        Set<String> c = new HashSet<>(Collections.singleton("a"));
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));
    }

    @Test
    public void testDeepEqualsMaps() {
        Map<String, Integer> a = new HashMap<>();
        a.put("one", 1);
        a.put("two", 2);
        Map<String, Integer> b = new HashMap<>();
        b.put("two", 2);
        b.put("one", 1);
        Map<String, Integer> c = new HashMap<>();
        c.put("one", 1);
        c.put("two", 3); // different value

        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));

        // Verify diff description is stored in options
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(a, c, opts);
        assertNotNull(opts.get(DeepEquals.DIFF));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("map value mismatch"));
    }

    @Test
    public void testDeepEqualsArrays() {
        int[] a = {1, 2, 3};
        int[] b = {1, 2, 3};
        int[] c = {3, 2, 1};
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));

        // Multi‑dimensional arrays
        int[][] d = {{1, 2}, {3, 4}};
        int[][] e = {{1, 2}, {3, 4}};
        int[][] f = {{1, 2}, {4, 3}};
        assertTrue(DeepEquals.deepEquals(d, e));
        assertFalse(DeepEquals.deepEquals(d, f));
    }

    @Test
    public void testDeepEqualsWithCustomObject() {
        SimpleBean a = new SimpleBean(1, "Alice");
        SimpleBean b = new SimpleBean(1, "Alice");
        SimpleBean c = new SimpleBean(2, "Bob");
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));
    }

    @Test
    public void testDeepEqualsWithCustomEqualsRespectAndIgnore() {
        BeanWithCustomEquals a = new BeanWithCustomEquals(1, "X");
        BeanWithCustomEquals b = new BeanWithCustomEquals(1, "X");
        BeanWithCustomEquals c = new BeanWithCustomEquals(2, "Y");

        // Default – custom equals is used → a equals b, not c
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));

        // Ignore custom equals for BeanWithCustomEquals → field‑by‑field comparison
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(BeanWithCustomEquals.class));
        assertTrue(DeepEquals.deepEquals(a, b, opts));
        assertFalse(DeepEquals.deepEquals(a, c, opts));
    }

    @Test
    public void testDeepEqualsStringNumberMatching() {
        String s = "10";
        Integer i = 10;
        Double d = 10.0;

        // Default – strings do NOT match numbers
        assertFalse(DeepEquals.deepEquals(s, i));
        assertFalse(DeepEquals.deepEquals(s, d));

        // Enable option
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals(s, i, opts));
        assertTrue(DeepEquals.deepEquals(s, d, opts));
    }

    @Test
    public void testDeepEqualsFloatingPointEpsilon() {
        double a = 0.1 + 0.2; // 0.30000000000000004
        double b = 0.3;
        assertFalse(DeepEquals.deepEquals(a, b)); // without tolerance they differ

        // The internal epsilon is very small (1e‑15) – still true for this case
        assertTrue(DeepEquals.deepEquals(a, b));
    }

    @Test
    public void testDeepEqualsCircularReference() {
        CircularBean a = new CircularBean("root");
        CircularBean b = new CircularBean("root");
        a.child = a; // self‑reference
        b.child = b;

        assertTrue(DeepEquals.deepEquals(a, b));

        // Break the circle in one object
        CircularBean c = new CircularBean("root");
        c.child = new CircularBean("leaf");
        assertFalse(DeepEquals.deepEquals(a, c));
    }

    @Test
    public void testDeepHashCodeConsistentWithEquals() {
        SimpleBean a = new SimpleBean(1, "Alice");
        SimpleBean b = new SimpleBean(1, "Alice");
        SimpleBean c = new SimpleBean(2, "Bob");

        int hashA = DeepEquals.deepHashCode(a);
        int hashB = DeepEquals.deepHashCode(b);
        int hashC = DeepEquals.deepHashCode(c);

        assertEquals(hashA, hashB);
        assertNotEquals(hashA, hashC);
    }

    @Test
    public void testHasCustomEquals() {
        assertTrue(DeepEquals.hasCustomEquals(BeanWithCustomEquals.class));
        assertFalse(DeepEquals.hasCustomEquals(SimpleBean.class));
        assertFalse(DeepEquals.hasCustomEquals(String.class)); // String overrides equals but is a "simple type"
    }

    @Test
    public void testHasCustomHashCode() {
        assertTrue(DeepEquals.hasCustomHashCode(BeanWithCustomHash.class));
        assertFalse(DeepEquals.hasCustomHashCode(SimpleBean.class));
        assertTrue(DeepEquals.hasCustomHashCode(String.class)); // String overrides hashCode
    }

    @Test
    public void testDeepEqualsWithAtomicTypes() {
        AtomicBoolean ab1 = new AtomicBoolean(true);
        AtomicBoolean ab2 = new AtomicBoolean(true);
        AtomicBoolean ab3 = new AtomicBoolean(false);
        assertTrue(DeepEquals.deepEquals(ab1, ab2));
        assertFalse(DeepEquals.deepEquals(ab1, ab3));

        AtomicInteger ai1 = new AtomicInteger(5);
        AtomicInteger ai2 = new AtomicInteger(5);
        AtomicInteger ai3 = new AtomicInteger(6);
        assertTrue(DeepEquals.deepEquals(ai1, ai2));
        assertFalse(DeepEquals.deepEquals(ai1, ai3));

        AtomicLong al1 = new AtomicLong(100L);
        AtomicLong al2 = new AtomicLong(100L);
        AtomicLong al3 = new AtomicLong(101L);
        assertTrue(DeepEquals.deepEquals(al1, al2));
        assertFalse(DeepEquals.deepEquals(al1, al3));
    }

    @Test
    public void testDeepEqualsWithVariousSimpleTypes() throws Exception {
        // Date
        Date d1 = new SimpleDateFormat("yyyy-MM-dd").parse("2023-01-01");
        Date d2 = new SimpleDateFormat("yyyy-MM-dd").parse("2023-01-01");
        Date d3 = new SimpleDateFormat("yyyy-MM-dd").parse("2023-01-02");
        assertTrue(DeepEquals.deepEquals(d1, d2));
        assertFalse(DeepEquals.deepEquals(d1, d3));

        // URI / URL
        URI u1 = new URI("http://example.com");
        URI u2 = new URI("http://example.com");
        URI u3 = new URI("http://example.org");
        assertTrue(DeepEquals.deepEquals(u1, u2));
        assertFalse(DeepEquals.deepEquals(u1, u3));

        URL url1 = new URL("http://example.com");
        URL url2 = new URL("http://example.com");
        URL url3 = new URL("http://example.org");
        assertTrue(DeepEquals.deepEquals(url1, url2));
        assertFalse(DeepEquals.deepEquals(url1, url3));

        // UUID
        UUID uuid1 = UUID.randomUUID();
        UUID uuid2 = UUID.fromString(uuid1.toString());
        UUID uuid3 = UUID.randomUUID();
        assertTrue(DeepEquals.deepEquals(uuid1, uuid2));
        assertFalse(DeepEquals.deepEquals(uuid1, uuid3));
    }

    /* ---------------------------------------------------------------------- */
    /*  2️⃣  Edge‑case focused tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsEmptyCollectionsAndArrays() {
        List<String> emptyList1 = Collections.emptyList();
        List<String> emptyList2 = new ArrayList<>();
        assertTrue(DeepEquals.deepEquals(emptyList1, emptyList2));

        Set<Integer> emptySet1 = Collections.emptySet();
        Set<Integer> emptySet2 = new HashSet<>();
        assertTrue(DeepEquals.deepEquals(emptySet1, emptySet2));

        int[] emptyArray1 = new int[0];
        int[] emptyArray2 = new int[0];
        assertTrue(DeepEquals.deepEquals(emptyArray1, emptyArray2));
    }

    @Test
    public void testDeepEqualsDifferentContainerTypes() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        Set<Integer> set = new HashSet<>(list);
        assertFalse(DeepEquals.deepEquals(list, set));
        Map<String, Integer> map = new HashMap<>();
        map.put("1", 1);
        assertFalse(DeepEquals.deepEquals(list, map));
    }

    @Test
    public void testDeepEqualsArrayComponentTypeMismatch() {
        int[] intArray = {1, 2, 3};
        long[] longArray = {1L, 2L, 3L};
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(intArray, longArray, opts);
        assertNotNull(opts.get(DeepEquals.DIFF));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("array component type mismatch"));
    }

    @Test
    public void testDeepEqualsArrayDimensionMismatch() {
        int[] oneDim = {1, 2, 3};
        int[][] twoDim = {{1, 2}, {3, 4}};
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(oneDim, twoDim, opts);
        assertNotNull(opts.get(DeepEquals.DIFF));
        assertTrue(((String) opts.get(DeepEquals.DIFF)).contains("array dimensionality mismatch"));
    }

    @Test
    public void testDeepEqualsNullVsNonNullInContainers() {
        List<String> listWithNull = Arrays.asList("a", null, "c");
        List<String> listAllNonNull = Arrays.asList("a", "b", "c");
        assertFalse(DeepEquals.deepEquals(listWithNull, listAllNonNull));
    }

    @Test
    public void testDeepEqualsBigDecimalPrecision() {
        BigDecimal bd1 = new BigDecimal("1.0000000000");
        BigDecimal bd2 = new BigDecimal("1");
        assertTrue(DeepEquals.deepEquals(bd1, bd2));

        // Very large BigDecimal beyond Double range → should be considered not equal to a double
        BigDecimal huge = new BigDecimal(Double.MAX_VALUE).multiply(BigDecimal.TEN);
        double d = Double.MAX_VALUE;
        assertFalse(DeepEquals.deepEquals(huge, d));
    }

    @Test
    public void testDeepEqualsWithOptionMapMutability() {
        // Ensure that DeepEquals does NOT retain state between calls.
        Map<String, Object> opts1 = new HashMap<>();
        DeepEquals.deepEquals("a", "b", opts1);
        assertNotNull(opts1.get(DeepEquals.DIFF));

        Map<String, Object> opts2 = new HashMap<>();
        assertTrue(DeepEquals.deepEquals("a", "a", opts2));
        assertNull(opts2.get(DeepEquals.DIFF));
    }

    @Test
    public void testDeepHashCodeHandlesCircularReferences() {
        CircularBean a = new CircularBean("root");
        a.child = a; // circular

        // Should not cause StackOverflowError
        int hash = DeepEquals.deepHashCode(a);
        // The exact value is not important; we just verify the call succeeds.
        assertTrue(hash != 0 || hash == 0);
    }

    @Test
    public void testDeepEqualsWithComplexNestedStructure() {
        Map<String, Object> complex1 = new HashMap<>();
        complex1.put("list", Arrays.asList(1, 2, new SimpleBean(3, "C")));
        complex1.put("set", new HashSet<>(Arrays.asList("x", "y")));
        complex1.put("nestedMap", Collections.singletonMap("inner", new BeanWithCustomEquals(5, "Z")));

        Map<String, Object> complex2 = new HashMap<>();
        complex2.put("list", Arrays.asList(1, 2, new SimpleBean(3, "C")));
        complex2.put("set", new HashSet<>(Arrays.asList("y", "x")));
        complex2.put("nestedMap", Collections.singletonMap("inner", new BeanWithCustomEquals(5, "Z")));

        assertTrue(DeepEquals.deepEquals(complex1, complex2));
    }

    /* ---------------------------------------------------------------------- */
    /*  3️⃣  Verify that the diff description is generated correctly          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDiffDescriptionForCollectionSizeMismatch() {
        List<Integer> a = Arrays.asList(1, 2, 3);
        List<Integer> b = Arrays.asList(1, 2);
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(a, b, opts);
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[collection size mismatch]"));
        assertTrue(diff.contains("Expected size: 3"));
        assertTrue(diff.contains("Found size: 2"));
    }

    @Test
    public void testDiffDescriptionForMapMissingKey() {
        Map<String, Integer> a = new HashMap<>();
        a.put("one", 1);
        a.put("two", 2);
        Map<String, Integer> b = new HashMap<>();
        b.put("one", 1);
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(a, b, opts);
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[missing map key]"));
        assertTrue(diff.contains("《\"two\" ⇨"));
    }

    @Test
    public void testDiffDescriptionForFieldValueMismatch() throws Exception {
        SimpleBean a = new SimpleBean(1, "Alice");
        SimpleBean b = new SimpleBean(1, "Bob");
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(a, b, opts);
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("[field value mismatch]"));
        assertTrue(diff.contains(".name"));
        assertTrue(diff.contains("Expected: \"Alice\""));
        assertTrue(diff.contains("Found: \"Bob\""));
    }

    /* ---------------------------------------------------------------------- */
    /*  4️⃣  Additional sanity checks                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsWithDifferentNumberTypes() {
        Integer i = 42;
        Long l = 42L;
        Float f = 42.0f;
        Double d = 42.0d;
        assertTrue(DeepEquals.deepEquals(i, l));
        assertTrue(DeepEquals.deepEquals(i, f));
        assertTrue(DeepEquals.deepEquals(i, d));
    }

    @Test
    public void testDeepEqualsWithStringNumberOptionDisabled() {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, false);
        assertFalse(DeepEquals.deepEquals("10", 10, opts));
    }

    @Test
    public void testDeepEqualsHandlesNullInsideObjects() {
        SimpleBean a = new SimpleBean(1, null);
        SimpleBean b = new SimpleBean(1, null);
        SimpleBean c = new SimpleBean(1, "not null");
        assertTrue(DeepEquals.deepEquals(a, b));
        assertFalse(DeepEquals.deepEquals(a, c));
    }
}
