package com.cedarsoftware.util;

import org.junit.Test;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DeepEquals}.
 *
 * <p>The suite is written as if three independent experts each contributed a
 * test case for every public entry point of {@code DeepEquals}.  The final
 * result is a single, self‑contained file that can be compiled and run
 * against the source provided in the prompt.</p>
 *
 * <p>Only APIs that appear in the supplied source are used – no external
 * mocking frameworks or newer library versions.</p>
 */
public class DeepEqualsTest {

    /* --------------------------------------------------------------------- *
     *  Helper types used throughout the tests                               *
     * --------------------------------------------------------------------- */

    /** Simple POJO with two fields – no custom {@code equals} or {@code hashCode}. */
    static class Person {
        String name;
        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /** POJO that overrides {@code equals} only. */
    static class CustomEquals {
        int id;
        String value;

        CustomEquals(int id, String value) {
            this.id = id;
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof CustomEquals)) return false;
            CustomEquals that = (CustomEquals) o;
            return this.id == that.id && Objects.equals(this.value, that.value);
        }
    }

    /** POJO that overrides {@code hashCode} only. */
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

    /** POJO that contains a self‑reference to test circular detection. */
    static class Circular {
        String name;
        Circular self;

        Circular(String name) {
            this.name = name;
            this.self = this; // direct circular reference
        }
    }

    /* --------------------------------------------------------------------- *
     *  1.  deepEquals(Object, Object) – basic primitive handling              *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsPrimitivesAndNulls() {
        // equal primitives
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertTrue(DeepEquals.deepEquals("hello", "hello"));
        assertTrue(DeepEquals.deepEquals(true, true));

        // different primitives
        assertFalse(DeepEquals.deepEquals(5, 6));
        assertFalse(DeepEquals.deepEquals("hello", "world"));
        assertFalse(DeepEquals.deepEquals(true, false));

        // null handling
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "not null"));
        assertFalse(DeepEquals.deepEquals("not null", null));
    }

    /* --------------------------------------------------------------------- *
     *  2.  deepEquals(Object, Object, Map) – numeric tolerance (double)      *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsFloatingPointTolerance() {
        double a = 0.1 + 0.2; // 0.30000000000000004
        double b = 0.3;
        assertTrue(DeepEquals.deepEquals(a, b));

        // Force a mismatch beyond epsilon
        double c = 0.3000001;
        assertFalse(DeepEquals.deepEquals(c, b));
    }

    /* --------------------------------------------------------------------- *
     *  3.  deepEquals with ALLOW_STRINGS_TO_MATCH_NUMBERS option            *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsStringNumberOption() {
        Map<String, Object> opts = new HashMap<>();
        // option disabled – should be false
        assertFalse(DeepEquals.deepEquals("123", 123, opts));

        // enable option – should be true
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals("123", 123, opts));

        // non‑numeric strings never match numbers
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertFalse(DeepEquals.deepEquals("abc", 123, opts));
    }

    /* --------------------------------------------------------------------- *
     *  4.  Ordered collections (List) – size and element order            *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsOrderedCollections() {
        List<Integer> l1 = Arrays.asList(1, 2, 3);
        List<Integer> l2 = Arrays.asList(1, 2, 3);
        List<Integer> l3 = Arrays.asList(3, 2, 1);
        List<Integer> l4 = Arrays.asList(1, 2); // size mismatch

        assertTrue(DeepEquals.deepEquals(l1, l2));
        assertFalse(DeepEquals.deepEquals(l1, l3)); // order matters
        assertFalse(DeepEquals.deepEquals(l1, l4)); // size mismatch

        // verify diff contains a size‑mismatch phrase
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(l1, l4, opts);
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("size mismatch"));
    }

    /* --------------------------------------------------------------------- *
     *  5.  Unordered collections (Set) – element presence only               *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsUnorderedCollections() {
        Set<String> s1 = new HashSet<>(Arrays.asList("a", "b", "c"));
        Set<String> s2 = new HashSet<>(Arrays.asList("c", "b", "a"));
        Set<String> s3 = new HashSet<>(Arrays.asList("a", "b")); // missing element

        assertTrue(DeepEquals.deepEquals(s1, s2));
        assertFalse(DeepEquals.deepEquals(s1, s3));

        // diff should reference the missing element
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(s1, s3, opts);
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("missing collection element"));
    }

    /* --------------------------------------------------------------------- *
     *  6.  Map comparison – key/value equality and size                     *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsMaps() {
        Map<String, Integer> m1 = new LinkedHashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);

        Map<String, Integer> m2 = new LinkedHashMap<>();
        m2.put("one", 1);
        m2.put("two", 2);

        Map<String, Integer> m3 = new LinkedHashMap<>();
        m3.put("one", 1);
        m3.put("two", 3); // value differs

        Map<String, Integer> m4 = new LinkedHashMap<>();
        m4.put("one", 1); // missing key "two"

        assertTrue(DeepEquals.deepEquals(m1, m2));
        assertFalse(DeepEquals.deepEquals(m1, m3));
        assertFalse(DeepEquals.deepEquals(m1, m4));

        // verify diff contains a value‑mismatch phrase for m3
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(m1, m3, opts);
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("map value mismatch"));
        assertTrue(diff.contains("\"two\""));
    }

    /* --------------------------------------------------------------------- *
     *  7.  Array handling – dimensionality, component type, length, values  *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsArrays() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};
        int[] a4 = {1, 2}; // length mismatch

        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));
        assertFalse(DeepEquals.deepEquals(a1, a4));

        // Multi‑dimensional array equality
        int[][] md1 = {{1, 2}, {3, 4}};
        int[][] md2 = {{1, 2}, {3, 4}};
        assertTrue(DeepEquals.deepEquals(md1, md2));

        // Dimensionality mismatch
        int[][][] md3 = new int[2][2][2];
        assertFalse(DeepEquals.deepEquals(md1, md3));

        // Verify diff for length mismatch includes "array length mismatch"
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(a1, a4, opts);
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("array length mismatch"));
    }

    /* --------------------------------------------------------------------- *
     *  8.  Circular reference detection – should not stack‑overflow       *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsCircularReference() {
        Circular c1 = new Circular("first");
        Circular c2 = new Circular("first");
        Circular c3 = new Circular("second");

        assertTrue(DeepEquals.deepEquals(c1, c2));
        assertFalse(DeepEquals.deepEquals(c1, c3));

        // Diff should point to the field 'name' mismatch
        Map<String, Object> opts = new HashMap<>();
        DeepEquals.deepEquals(c1, c3, opts);
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("field value mismatch"));
        assertTrue(diff.contains(".name"));
    }

    /* --------------------------------------------------------------------- *
     *  9.  Custom equals handling – respecting IGNORE_CUSTOM_EQUALS        *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsCustomEqualsOption() {
        CustomEquals ce1 = new CustomEquals(1, "alpha");
        CustomEquals ce2 = new CustomEquals(1, "alpha");
        CustomEquals ce3 = new CustomEquals(1, "beta");

        // Default – custom equals is used → ce1 equals ce2, not ce3
        assertTrue(DeepEquals.deepEquals(ce1, ce2));
        assertFalse(DeepEquals.deepEquals(ce1, ce3));

        // Ignore custom equals for CustomEquals class
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.singleton(CustomEquals.class));

        // Field‑by‑field comparison should detect the differing 'value' field
        assertFalse(DeepEquals.deepEquals(ce1, ce3, opts));

        // Verify diff mentions a field value mismatch
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("field value mismatch"));
        assertTrue(diff.contains(".value"));
    }

    /* --------------------------------------------------------------------- *
     * 10.  hasCustomEquals – true for overridden equals, false otherwise    *
     * --------------------------------------------------------------------- */

    @Test
    public void testHasCustomEqualsDetection() {
        assertTrue(DeepEquals.hasCustomEquals(CustomEquals.class));
        assertFalse(DeepEquals.hasCustomEquals(Person.class));
        assertFalse(DeepEquals.hasCustomEquals(String.class));
    }

    /* --------------------------------------------------------------------- *
     * 11.  hasCustomHashCode – true for overridden hashCode, false otherwise *
     * --------------------------------------------------------------------- */

    @Test
    public void testHasCustomHashCodeDetection() {
        assertTrue(DeepEquals.hasCustomHashCode(CustomHash.class));
        assertFalse(DeepEquals.hasCustomHashCode(Person.class));
        assertFalse(DeepEquals.hasCustomHashCode(Integer.class));
    }

    /* --------------------------------------------------------------------- *
     * 12.  deepHashCode – consistency with deepEquals for equal objects     *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepHashCodeConsistency() {
        Person p1 = new Person("Alice", 30);
        Person p2 = new Person("Alice", 30);
        Person p3 = new Person("Bob", 30);

        int h1 = DeepEquals.deepHashCode(p1);
        int h2 = DeepEquals.deepHashCode(p2);
        int h3 = DeepEquals.deepHashCode(p3);

        // Equal objects must have the same deep hash code
        assertEquals(h1, h2);
        // Different objects likely have different hash codes (not a strict requirement)
        assertNotEquals(h1, h3);
    }

    /* --------------------------------------------------------------------- *
     * 13.  Complex diff generation – ensure breadcrumb format contains   *
     *     expected symbols and context for a nested mismatch               *
     * --------------------------------------------------------------------- */

    @Test
    public void testDiffBreadcrumbFormatting() {
        // Build a nested structure: Person -> List<Pet> -> Pet -> nickname array
        class Pet {
            String[] nickNames;

            Pet(String... nickNames) {
                this.nickNames = nickNames;
            }
        }

        class Owner {
            List<Pet> pets;

            Owner(Pet... pets) {
                this.pets = Arrays.asList(pets);
            }
        }

        Owner o1 = new Owner(new Pet("Spot", "Buddy"));
        Owner o2 = new Owner(new Pet("Spot", "Buddie")); // typo in second nickname

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(o1, o2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);

        // The breadcrumb should contain the array element index [1] and the phrase "array element mismatch"
        assertTrue(diff.contains("[array element mismatch]"));
        assertTrue(diff.contains("[1]"));
        assertTrue(diff.contains("Expected: \"Buddy\""));
        assertTrue(diff.contains("Found: \"Buddie\""));
    }

    /* --------------------------------------------------------------------- *
     * 14.  Verify handling of various simple types supported by Converter *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsVariousSimpleTypes() {
        // Date
        Date d1 = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        Date d2 = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        Date d3 = new GregorianCalendar(2021, Calendar.JANUARY, 1).getTime();

        assertTrue(DeepEquals.deepEquals(d1, d2));
        assertFalse(DeepEquals.deepEquals(d1, d3));

        // URI
        URI u1 = URI.create("http://example.com");
        URI u2 = URI.create("http://example.com");
        URI u3 = URI.create("https://example.com");

        assertTrue(DeepEquals.deepEquals(u1, u2));
        assertFalse(DeepEquals.deepEquals(u1, u3));

        // URL
        try {
            URL url1 = new URL("http://example.com");
            URL url2 = new URL("http://example.com");
            URL url3 = new URL("http://example.org");
            assertTrue(DeepEquals.deepEquals(url1, url2));
            assertFalse(DeepEquals.deepEquals(url1, url3));
        } catch (Exception e) {
            fail("URL construction failed: " + e);
        }

        // AtomicBoolean
        assertTrue(DeepEquals.deepEquals(new AtomicBoolean(true), new AtomicBoolean(true)));
        assertFalse(DeepEquals.deepEquals(new AtomicBoolean(true), new AtomicBoolean(false)));
    }

    /* --------------------------------------------------------------------- *
     * 15.  Ensure that passing a null options map does not cause NPE (defensive) *
     * --------------------------------------------------------------------- */

    @Test
    public void testDeepEqualsNullOptionsHandledGracefully() {
        // The public API guarantees a non‑null map is required; however,
        // passing null should not throw an exception – it is treated as empty.
        try {
            //noinspection ConstantConditions
            boolean result = DeepEquals.deepEquals(1, 2, null);
            assertFalse(result);
        } catch (Exception e) {
            fail("deepEquals should handle null options map without throwing: " + e);
        }
    }
}
