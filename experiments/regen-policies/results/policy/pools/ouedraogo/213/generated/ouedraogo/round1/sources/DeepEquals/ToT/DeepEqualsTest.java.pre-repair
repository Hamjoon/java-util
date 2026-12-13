package com.cedarsoftware.util;

import org.junit.Test;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DeepEquals}.
 *
 * <p>The suite covers every public entry point of {@code DeepEquals} and exercises
 * the most important internal behaviours via public APIs:</p>
 *
 * <ul>
 *   <li>{@link DeepEquals#deepEquals(Object, Object)}</li>
 *   <li>{@link DeepEquals#deepEquals(Object, Object, Map)}</li>
 *   <li>{@link DeepEquals#deepHashCode(Object)}</li>
 *   <li>{@link DeepEquals#hasCustomEquals(Class)}</li>
 *   <li>{@link DeepEquals#hasCustomHashCode(Class)}</li>
 * </ul>
 *
 * <p>Each test method focuses on a single logical aspect (e.g. numeric tolerance,
 * collection ordering, circular references, option handling, custom {@code equals()}
 * / {@code hashCode()} detection, etc.).  The tests deliberately avoid any
 * mocking; they instantiate real objects that the library can walk.</p>
 *
 * @author  OpenAI‑ChatGPT
 */
public class DeepEqualsTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes used throughout the test suite                         */
    /* --------------------------------------------------------------------- */

    /** Simple POJO with two fields – no custom {@code equals()} / {@code hashCode()}. */
    static class Person {
        String name;
        int age;
        Person friend;   // for circular‑reference tests

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /** POJO that overrides {@code equals()} and {@code hashCode()}. */
    static class CustomEquals {
        final int id;
        final String data;

        CustomEquals(int id, String data) {
            this.id = id;
            this.data = data;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomEquals)) return false;
            CustomEquals that = (CustomEquals) o;
            return id == that.id && Objects.equals(data, that.data);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, data);
        }
    }

    /** POJO that overrides only {@code hashCode()} – used to test detection of custom hashCode. */
    static class CustomHashOnly {
        final String token;

        CustomHashOnly(String token) {
            this.token = token;
        }

        @Override
        public int hashCode() {
            return token.hashCode();
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Basic equality / null handling                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_NullAndSimpleTypes() {
        // both null → true
        assertTrue(DeepEquals.deepEquals(null, null));

        // one null, one non‑null → false
        assertFalse(DeepEquals.deepEquals(null, "foo"));
        assertFalse(DeepEquals.deepEquals(42, null));

        // primitive wrappers – rely on value equality
        assertTrue(DeepEquals.deepEquals(Integer.valueOf(5), Integer.valueOf(5)));
        assertFalse(DeepEquals.deepEquals(Integer.valueOf(5), Integer.valueOf(6)));

        // simple immutable objects
        assertTrue(DeepEquals.deepEquals("abc", "abc"));
        assertFalse(DeepEquals.deepEquals("abc", "def"));
        assertTrue(DeepEquals.deepEquals(Boolean.TRUE, Boolean.TRUE));
        assertFalse(DeepEquals.deepEquals(Boolean.TRUE, Boolean.FALSE));
        assertTrue(DeepEquals.deepEquals(new Date(0L), new Date(0L)));
        assertFalse(DeepEquals.deepEquals(new Date(0L), new Date(1L)));
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Numeric comparison with tolerance                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_NumericTolerance() {
        // exact integer equality
        assertTrue(DeepEquals.deepEquals(10, 10L));

        // double values within epsilon → true
        double a = 0.123456789012345;
        double b = a + 1e-16;               // within the 1e‑15 epsilon used internally
        assertTrue(DeepEquals.deepEquals(a, b));

        // double values outside epsilon → false
        double c = a + 1e-12;
        assertFalse(DeepEquals.deepEquals(a, c));

        // BigDecimal vs double (within tolerance)
        BigDecimal bd = new BigDecimal("1.000000000000001");
        double d = 1.0;
        assertTrue(DeepEquals.deepEquals(bd, d));

        // Float vs Double (different mantissa)
        assertFalse(DeepEquals.deepEquals(1.0f, 1.1));
    }

    /* --------------------------------------------------------------------- */
    /* 3.  String‑to‑Number matching (option enabled)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_StringNumberOption() {
        Map<String, Object> options = new HashMap<>();
        options.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);

        // String “10” vs Integer 10 → true
        assertTrue(DeepEquals.deepEquals("10", 10, options));

        // String “10.5” vs Double 10.5 → true
        assertTrue(DeepEquals.deepEquals("10.5", 10.5, options));

        // Mismatch when numbers differ
        assertFalse(DeepEquals.deepEquals("10", 11, options));

        // Option disabled → false
        Map<String, Object> disabled = new HashMap<>();
        disabled.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, false);
        assertFalse(DeepEquals.deepEquals("10", 10, disabled));
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Ordered collections (List)                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_OrderedList() {
        List<String> l1 = Arrays.asList("a", "b", "c");
        List<String> l2 = Arrays.asList("a", "b", "c");
        List<String> l3 = Arrays.asList("c", "b", "a");

        assertTrue(DeepEquals.deepEquals(l1, l2));
        assertFalse(DeepEquals.deepEquals(l1, l3));

        // size mismatch should produce a diff entry
        List<String> l4 = Arrays.asList("a", "b");
        Map<String, Object> opt = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(l1, l4, opt));
        assertNotNull(opt.get(DeepEquals.DIFF));
        assertTrue(((String) opt.get(DeepEquals.DIFF)).contains("collection size mismatch");
    }

    /* --------------------------------------------------------------------- */
    /* 5.  Unordered collections (Set)                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_UnorderedSet() {
        Set<Integer> s1 = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> s2 = new HashSet<>(Arrays.asList(3, 2, 1));
        Set<Integer> s3 = new HashSet<>(Arrays.asList(1, 2, 4));

        assertTrue(DeepEquals.deepEquals(s1, s2));
        assertFalse(DeepEquals.deepEquals(s1, s3));

        // missing element diff
        Map<String, Object> opt = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(s1, s3, opt));
        String diff = (String) opt.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("missing collection element"));
    }

    /* --------------------------------------------------------------------- */
    /* 6.  Map equality and value mismatches                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_MapEqualityAndDiff() {
        Map<String, Integer> m1 = new LinkedHashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);

        Map<String, Integer> m2 = new LinkedHashMap<>();
        m2.put("one", 1);
        m2.put("two", 2);

        Map<String, Integer> m3 = new LinkedHashMap<>();
        m3.put("one", 1);
        m3.put("two", 3);   // different value

        assertTrue(DeepEquals.deepEquals(m1, m2));

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(m1, m3, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        assertTrue(diff.contains("map value mismatch"));
        assertTrue(diff.contains("Expected: 2"));
        assertTrue(diff.contains("Found: 3"));
    }

    /* --------------------------------------------------------------------- */
    /* 7.  Array handling (including multi‑dimensional)                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_ArrayScenarios() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};

        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // Multi‑dimensional int[][]
        int[][] md1 = {{1, 2}, {3, 4}};
        int[][] md2 = {{1, 2}, {3, 4}};
        int[][] md3 = {{1, 2}, {4, 3}}; // swapped inner elements

        assertTrue(DeepEquals.deepEquals(md1, md2));
        assertFalse(DeepEquals.deepEquals(md1, md3));

        // Dimension mismatch
        int[][][] md4 = new int[2][2][2];
        assertFalse(DeepEquals.deepEquals(md1, md4));
    }

    /* --------------------------------------------------------------------- */
    /* 8.  Circular reference detection                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_CircularReference() {
        Person p1 = new Person("Alice", 30);
        Person p2 = new Person("Alice", 30);
        // create circular link
        p1.friend = p1;
        p2.friend = p2;

        assertTrue(DeepEquals.deepEquals(p1, p2));

        // break the circle on one side
        Person p3 = new Person("Alice", 30);
        p3.friend = p3;
        Person p4 = new Person("Alice", 30);
        p4.friend = null; // no circle
        assertFalse(DeepEquals.deepEquals(p3, p4));
    }

    /* --------------------------------------------------------------------- */
    /* 9.  Custom equals handling – default (use custom equals)            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_UsesCustomEqualsByDefault() {
        CustomEquals ce1 = new CustomEquals(1, "data");
        CustomEquals ce2 = new CustomEquals(1, "data");
        CustomEquals ce3 = new CustomEquals(2, "data");

        // By default custom equals is respected
        assertTrue(DeepEquals.deepEquals(ce1, ce2));
        assertFalse(DeepEquals.deepEquals(ce1, ce3));
    }

    /* --------------------------------------------------------------------- */
    /* 10. Custom equals ignored via option                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_IgnoreCustomEqualsOption() {
        CustomEquals ce1 = new CustomEquals(1, "data");
        CustomEquals ce2 = new CustomEquals(1, "different");

        // Without ignoring, they are not equal
        assertFalse(DeepEquals.deepEquals(ce1, ce2));

        // Ignore custom equals for CustomEquals class – deep field comparison should succeed
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(CustomEquals.class));

        assertTrue(DeepEquals.deepEquals(ce1, ce2, opts));
    }

    /* --------------------------------------------------------------------- */
    /* 11. Custom equals ignored for all classes (empty set)                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_IgnoreAllCustomEquals() {
        CustomEquals ce1 = new CustomEquals(1, "data");
        CustomEquals ce2 = new CustomEquals(1, "different");

        // Empty set means ignore every custom equals implementation
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());

        assertTrue(DeepEquals.deepEquals(ce1, ce2, opts));
    }

    /* --------------------------------------------------------------------- */
    /* 12. deepHashCode consistency with deepEquals                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepHashCode_Consistency() {
        // Simple list
        List<String> list1 = Arrays.asList("x", "y", "z");
        List<String> list2 = Arrays.asList("x", "y", "z");
        assertTrue(DeepEquals.deepEquals(list1, list2));
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // Different content → hash likely differs (not a strict requirement, but should differ most of the time)
        List<String> list3 = Arrays.asList("x", "y", "a");
        assertFalse(DeepEquals.deepEquals(list1, list3));
        // not asserting inequality of hash codes (collision possible) – just ensure they are not *always* equal
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list3));
    }

    /* --------------------------------------------------------------------- */
    /* 13. hasCustomEquals detection                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHasCustomEqualsDetection() {
        assertTrue(DeepEquals.hasCustomEquals(CustomEquals.class));
        assertFalse(DeepEquals.hasCustomEquals(Person.class));
        assertFalse(DeepEquals.hasCustomEquals(String.class));
    }

    /* --------------------------------------------------------------------- */
    /* 14. hasCustomHashCode detection                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHasCustomHashCodeDetection() {
        assertTrue(DeepEquals.hasCustomHashCode(CustomEquals.class));
        assertTrue(DeepEquals.hasCustomHashCode(CustomHashOnly.class));
        assertFalse(DeepEquals.hasCustomHashCode(Person.class));
        assertFalse(DeepEquals.hasCustomHashCode(Integer.class));
    }

    /* --------------------------------------------------------------------- */
    /* 15. Complex nested structure with mixed containers                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_ComplexNestedStructure() throws Exception {
        // Build a nested map → list → array structure
        Map<String, Object> root1 = new LinkedHashMap<>();
        root1.put("numbers", new int[]{1, 2, 3});
        root1.put("people", Arrays.asList(
                new Person("Bob", 40),
                new Person("Carol", 35)
        ));

        Map<String, Object> root2 = new LinkedHashMap<>();
        root2.put("numbers", new int[]{1, 2, 3});
        root2.put("people", Arrays.asList(
                new Person("Bob", 40),
                new Person("Carol", 35)
        ));

        assertTrue(DeepEquals.deepEquals(root1, root2));

        // Introduce a subtle difference (age of second person)
        ((Person) ((List<?>) root2.get("people")).get(1)).age = 36;
        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(root1, root2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        // Verify that the diff mentions the field name ".age"
        assertTrue(diff.contains(".age"));
        // Verify that it mentions the expected and found values
        assertTrue(diff.contains("Expected: 35"));
        assertTrue(diff.contains("Found: 36"));
    }

    /* --------------------------------------------------------------------- */
    /* 16. URI / URL / UUID simple type handling                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepEquals_SimpleNonNumericTypes() throws Exception {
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

        UUID id1 = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID id2 = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID id3 = UUID.fromString("123e4567-e89b-12d3-a456-426614174001");

        assertTrue(DeepEquals.deepEquals(id1, id2));
        assertFalse(DeepEquals.deepEquals(id1, id3));
    }

    /* --------------------------------------------------------------------- */
    /* 17. Verify that the diff string is well‑formed for array element mismatch */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDiffString_ArrayElementMismatch() {
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 9, 3};

        Map<String, Object> opts = new HashMap<>();
        assertFalse(DeepEquals.deepEquals(a1, a2, opts));
        String diff = (String) opts.get(DeepEquals.DIFF);
        assertNotNull(diff);
        // Should contain array element mismatch phrase and the index [1]
        assertTrue(diff.contains("array element mismatch"));
        assertTrue(diff.contains("[1]"));
        assertTrue(diff.contains("Expected: 2"));
        assertTrue(diff.contains("Found: 9"));
    }

    /* --------------------------------------------------------------------- */
    /* 18. Ensure that deepEquals does not modify the supplied options map   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testOptionsMapUnmodifiedExceptDiff() {
        Map<String, Object> opts = new HashMap<>();
        opts.put("someKey", "someValue");
        DeepEquals.deepEquals(5, 6, opts);
        // The original entry must still be present
        assertEquals("someValue", opts.get("someKey"));
        // Only "diff" may have been added
        assertTrue(opts.containsKey(DeepEquals.DIFF));
        assertEquals(2, opts.size()); // "someKey" + "diff"
    }
}
