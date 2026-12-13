package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;
import java.math.BigDecimal;

/**
 * Unit tests for {@link DeepEquals}.  The tests exercise the public API
 * (deepEquals overloads, deepHashCode, hasCustomEquals, hasCustomHashCode)
 * and verify that the internal difference‑generation logic produces the
 * expected human‑readable messages.
 *
 * The tests use only the classes, constructors and methods that are
 * visible in the supplied source code (or in the standard JDK) and do
 * not rely on any external mocking framework.
 */
public class DeepEqualsTest {

    /* ---------------------------------------------------------------------- */
    /*  Simple primitive / wrapper equality                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSimpleEqualityPrimitives() {
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertTrue(DeepEquals.deepEquals("hello", "hello"));
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(5, null));

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(5, 6, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertThat(diff, containsString("[value mismatch]"));
        assertThat(diff, containsString("Expected: 5"));
        assertThat(diff, containsString("Found: 6"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Floating point tolerance                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFloatingPointTolerance() {
        double a = 0.123456789012345;
        double b = 0.123456789012346; // differ by 1e-15 (the epsilon)

        assertTrue(DeepEquals.deepEquals(a, b));
        assertTrue(DeepEquals.deepEquals(new Double(a), new Double(b)));

        // Force a larger difference
        double c = a + 1e-12;
        assertFalse(DeepEquals.deepEquals(a, c));
    }

    /* ---------------------------------------------------------------------- */
    /*  String ↔ Number matching (option)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStringNumberMatchingOption() {
        Map<String, Object> opts = new HashMap<>();
        // option disabled – should be false
        assertFalse(DeepEquals.deepEquals("10", 10, opts));

        // enable the option
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.TRUE);
        assertTrue(DeepEquals.deepEquals("10", 10, opts));

        // also test the reverse direction
        assertTrue(DeepEquals.deepEquals(10, "10", opts));
    }

    /* ---------------------------------------------------------------------- */
    /*  Ordered collection (List) equality and element mismatch                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testOrderedCollectionEquality() {
        List<String> list1 = Arrays.asList("a", "b", "c");
        List<String> list2 = Arrays.asList("a", "b", "c");
        assertTrue(DeepEquals.deepEquals(list1, list2));

        List<String> list3 = Arrays.asList("a", "c", "b"); // order changed
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(list1, list3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertThat(diff, containsString("[collection element mismatch]"));
        assertThat(diff, containsString(".[1]")); // second element index
    }

    /* ---------------------------------------------------------------------- */
    /*  Unordered collection (Set) equality and size mismatch                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testUnorderedCollectionEquality() {
        Set<Integer> set1 = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> set2 = new HashSet<>(Arrays.asList(3, 2, 1));
        assertTrue(DeepEquals.deepEquals(set1, set2));

        Set<Integer> set3 = new HashSet<>(Arrays.asList(1, 2));
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(set1, set3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertThat(diff, containsString("[collection size mismatch]"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Map equality – value mismatch detection                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMapEqualityAndValueMismatch() {
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);

        Map<String, Integer> m2 = new HashMap<>();
        m2.put("one", 1);
        m2.put("two", 2);
        assertTrue(DeepEquals.deepEquals(m1, m2));

        // change a value
        m2.put("two", 22);
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertThat(diff, containsString("[map value mismatch]"));
        assertThat(diff, containsString("《\"two\" ⇨"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Array equality – multidimensional and element mismatch                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testArrayEqualityAndElementMismatch() {
        int[][] a1 = {{1, 2}, {3, 4}};
        int[][] a2 = {{1, 2}, {3, 4}};
        assertTrue(DeepEquals.deepEquals(a1, a2));

        // introduce a mismatch in the second inner array
        int[][] a3 = {{1, 2}, {3, 5}};
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a1, a3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertThat(diff, containsString("[array element mismatch]"));
        // path should contain the index of the mismatching element
        assertThat(diff, containsString("[1]"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Custom equals handling – default (use custom) and ignored scenario   */
    /* ---------------------------------------------------------------------- */

    /** Simple POJO with a custom equals that only checks the {@code name} field. */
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
            // Custom equals ignores age!
            return Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    @Test
    public void testCustomEqualsUsedByDefault() {
        Person p1 = new Person("Alice", 30);
        Person p2 = new Person("Alice", 40); // same name, different age

        // Default behavior: custom equals is used → objects are equal
        assertTrue(DeepEquals.deepEquals(p1, p2));

        // Ignore all custom equals (empty set) → field‑by‑field comparison
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());
        assertFalse(DeepEquals.deepEquals(p1, p2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertThat(diff, containsString("[field value mismatch]"));
        assertThat(diff, containsString(".age"));
    }

    @Test
    public void testCustomEqualsSelectiveIgnore() {
        Person p1 = new Person("Bob", 25);
        Person p2 = new Person("Bob", 35);

        // Ignore only Person class → deep field comparison
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(Person.class));
        assertFalse(DeepEquals.deepEquals(p1, p2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertThat(diff, containsString(".age"));
    }

    /* ---------------------------------------------------------------------- */
    /*  deepHashCode consistency                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeepHashCodeConsistency() {
        List<String> list1 = Arrays.asList("x", "y", "z");
        List<String> list2 = Arrays.asList("x", "y", "z");
        List<String> list3 = Arrays.asList("x", "y", "different");

        int h1 = DeepEquals.deepHashCode(list1);
        int h2 = DeepEquals.deepHashCode(list2);
        int h3 = DeepEquals.deepHashCode(list3);

        assertEquals(h1, h2);
        assertNotEquals(h1, h3);
    }

    /* ---------------------------------------------------------------------- */
    /*  hasCustomEquals / hasCustomHashCode detection                         */
    /* ---------------------------------------------------------------------- */

    static class NoCustom { }

    static class WithCustomEquals {
        @Override
        public boolean equals(Object o) { return this == o; }
    }

    static class WithCustomHashCode {
        @Override
        public int hashCode() { return 42; }
    }

    @Test
    public void testHasCustomEqualsDetection() {
        assertFalse(DeepEquals.hasCustomEquals(NoCustom.class));
        assertTrue(DeepEquals.hasCustomEquals(WithCustomEquals.class));
    }

    @Test
    public void testHasCustomHashCodeDetection() {
        assertFalse(DeepEquals.hasCustomHashCode(NoCustom.class));
        assertTrue(DeepEquals.hasCustomHashCode(WithCustomHashCode.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  Verify that deepEquals returns false for type mismatches                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTypeMismatchDetected() {
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals("string", 123, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertThat(diff, containsString("[type mismatch]"));
    }
}
